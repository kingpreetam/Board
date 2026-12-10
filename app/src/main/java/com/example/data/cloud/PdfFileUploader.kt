package com.example.data.cloud

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.firebase.Firebase
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object PdfFileUploader {
    const val MAX_PDF_BYTES: Long = 25L * 1024L * 1024L // 25 MB limit matching storage.rules

    /**
     * Validates that the picked Uri is a genuine, readable, non-corrupted PDF (%PDF- magic bytes)
     * within the 25 MB file size limit.
     */
    suspend fun validateLocalPdf(context: Context, uri: Uri): Result<ValidatedPdfMeta> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri).orEmpty()
                var fileName = "document.pdf"
                var fileSize = -1L

                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) fileSize = cursor.getLong(sizeIdx)
                        }
                    }

                val isPdfNameOrMime = mime.equals("application/pdf", ignoreCase = true) ||
                    fileName.endsWith(".pdf", ignoreCase = true)
                if (!isPdfNameOrMime) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Only PDF (.pdf) files are allowed. Selected: $fileName")
                    )
                }

                // Verify %PDF- header magic bytes and compute exact size if ContentResolver didn't report it
                val header = ByteArray(5)
                var measuredBytes = 0L
                resolver.openInputStream(uri)?.use { stream ->
                    val readHeader = stream.read(header)
                    if (readHeader < 5 || String(header, Charsets.US_ASCII) != "%PDF-") {
                        return@withContext Result.failure(
                            IllegalArgumentException("Invalid or corrupted PDF file (missing %PDF- signature).")
                        )
                    }
                    measuredBytes = readHeader.toLong()
                    if (fileSize <= 0L) {
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = stream.read(buffer)
                            if (count <= 0) break
                            measuredBytes += count
                            if (measuredBytes > MAX_PDF_BYTES) {
                                return@withContext Result.failure(
                                    IllegalArgumentException("PDF exceeds maximum allowed size of 25 MB.")
                                )
                            }
                        }
                        fileSize = measuredBytes
                    }
                } ?: return@withContext Result.failure(
                    IllegalArgumentException("Unable to read the selected PDF file.")
                )

                if (fileSize <= 0L) {
                    return@withContext Result.failure(IllegalArgumentException("Selected PDF file is empty."))
                }
                if (fileSize > MAX_PDF_BYTES) {
                    return@withContext Result.failure(
                        IllegalArgumentException("PDF file is ${formatFileSize(fileSize)}. Maximum allowed is 25 MB.")
                    )
                }

                val safeName = fileName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").take(200)
                Result.success(
                    ValidatedPdfMeta(
                        uriString = uri.toString(),
                        fileName = if (safeName.endsWith(".pdf", true)) safeName else "$safeName.pdf",
                        fileSizeBytes = fileSize
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(IllegalArgumentException("PDF validation failed: ${e.localizedMessage ?: "Unknown error"}"))
            }
        }

    /**
     * Uploads a validated PDF to Firebase Cloud Storage with real byte-level progress callbacks.
     * Never fakes upload success — returns failure if Firebase Storage is not enabled or upload fails.
     */
    suspend fun uploadPdfToFirebaseStorage(
        context: Context,
        uri: Uri,
        categoryFolder: String,
        subjectFolder: String,
        documentId: String,
        onProgress: (Float) -> Unit
    ): Result<UploadedPdfResult> {
        val validation = validateLocalPdf(context, uri)
        val meta = validation.getOrElse { return Result.failure(it) }

        val cleanDocId = documentId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        val storagePath = "sslc_2027/$categoryFolder/$subjectFolder/${cleanDocId}_${System.currentTimeMillis()}.pdf"

        return try {
            val storageRef = Firebase.storage.reference.child(storagePath)
            val metadata = StorageMetadata.Builder()
                .setContentType("application/pdf")
                .setCustomMetadata("originalFileName", meta.fileName)
                .build()

            val uploadTask = storageRef.putFile(uri, metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount.coerceAtLeast(1L)
                onProgress((snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 0.98f))
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            onProgress(1f)

            Result.success(
                UploadedPdfResult(
                    downloadUrl = downloadUrl,
                    fileName = meta.fileName,
                    fileSizeBytes = meta.fileSizeBytes,
                    storagePath = storagePath
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val rawMsg = e.localizedMessage ?: "Cloud Storage upload failed."
            val actionableMsg = if (rawMsg.contains("404", ignoreCase = true) ||
                rawMsg.contains("not found", ignoreCase = true) ||
                rawMsg.contains("bucket", ignoreCase = true)
            ) {
                "Firebase Storage is not yet enabled in your Firebase Console. Enable Storage & deploy storage.rules, or paste a verified HTTPS PDF URL below."
            } else {
                "PDF upload failed: $rawMsg"
            }
            Result.failure(IllegalStateException(actionableMsg, e))
        }
    }

    suspend fun deleteStorageObjectIfPresent(storagePath: String) {
        if (storagePath.isBlank()) return
        runCatching {
            Firebase.storage.reference.child(storagePath).delete().await()
        }
    }

    /**
     * Downloads a verified HTTPS PDF into app cache for native PdfRenderer preview.
     */
    suspend fun downloadHttpsPdfToCache(context: Context, pdfUrl: String): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val trimmed = pdfUrl.trim()
                if (!trimmed.startsWith("https://", ignoreCase = true)) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Only verified HTTPS PDF URLs can be previewed.")
                    )
                }
                val cacheDir = File(context.cacheDir, "pdf_previews").apply { mkdirs() }
                val targetFile = File(cacheDir, "preview_${trimmed.hashCode().toUInt()}.pdf")
                val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12_000
                    readTimeout = 20_000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        return@withContext Result.failure(
                            IllegalStateException("Server returned HTTP $code while loading PDF.")
                        )
                    }
                    conn.inputStream.use { input ->
                        targetFile.outputStream().use { output ->
                            val buffer = ByteArray(8192)
                            var total = 0L
                            var headerChecked = false
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                if (!headerChecked) {
                                    if (read < 5 || String(buffer, 0, 5, Charsets.US_ASCII) != "%PDF-") {
                                        return@withContext Result.failure(
                                            IllegalArgumentException("URL did not return a valid PDF document.")
                                        )
                                    }
                                    headerChecked = true
                                }
                                total += read
                                if (total > MAX_PDF_BYTES) {
                                    return@withContext Result.failure(
                                        IllegalArgumentException("Remote PDF exceeds 25 MB preview limit.")
                                    )
                                }
                                output.write(buffer, 0, read)
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
                Result.success(targetFile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(IllegalStateException("Could not load PDF preview: ${e.localizedMessage ?: "Network error"}"))
            }
        }

    fun isValidOptionalHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.isEmpty() || (trimmed.startsWith("https://") && trimmed.length <= 1024)
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) String.format("%.2f MB", mb) else String.format("%.1f KB", kb)
    }
}
