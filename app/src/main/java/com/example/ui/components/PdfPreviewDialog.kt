package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.cloud.PdfFileUploader
import com.example.util.ExternalIntents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface PdfPreviewSource {
    data class LocalUri(val uri: Uri, val title: String) : PdfPreviewSource
    data class RemoteUrl(val url: String, val title: String) : PdfPreviewSource
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewDialog(
    source: PdfPreviewSource,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val title = when (source) {
        is PdfPreviewSource.LocalUri -> source.title
        is PdfPreviewSource.RemoteUrl -> source.title
    }
    val remoteUrl = (source as? PdfPreviewSource.RemoteUrl)?.url

    var isLoading by remember(source) { mutableStateOf(true) }
    var errorMessage by remember(source) { mutableStateOf<String?>(null) }
    var pageCount by remember(source) { mutableIntStateOf(0) }
    var currentPage by remember(source) { mutableIntStateOf(0) }
    var renderedBitmap by remember(source) { mutableStateOf<Bitmap?>(null) }

    var pfdHolder by remember(source) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var rendererHolder by remember(source) { mutableStateOf<PdfRenderer?>(null) }

    DisposableEffect(source) {
        onDispose {
            runCatching { rendererHolder?.close() }
            runCatching { pfdHolder?.close() }
            rendererHolder = null
            pfdHolder = null
        }
    }

    LaunchedEffect(source) {
        isLoading = true
        errorMessage = null
        renderedBitmap = null
        pageCount = 0
        currentPage = 0

        val openResult = withContext(Dispatchers.IO) {
            try {
                val pfd: ParcelFileDescriptor = when (source) {
                    is PdfPreviewSource.LocalUri -> {
                        context.contentResolver.openFileDescriptor(source.uri, "r")
                            ?: throw IllegalStateException("Unable to open local PDF file.")
                    }
                    is PdfPreviewSource.RemoteUrl -> {
                        val cachedFile = PdfFileUploader.downloadHttpsPdfToCache(context, source.url)
                            .getOrThrow()
                        ParcelFileDescriptor.open(cachedFile, ParcelFileDescriptor.MODE_READ_ONLY)
                    }
                }
                val renderer = PdfRenderer(pfd)
                Result.success(pfd to renderer)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        openResult.fold(
            onSuccess = { (pfd, renderer) ->
                pfdHolder = pfd
                rendererHolder = renderer
                pageCount = renderer.pageCount
                currentPage = 0
                isLoading = false
            },
            onFailure = { err ->
                errorMessage = err.localizedMessage ?: "Failed to render PDF preview."
                isLoading = false
            }
        )
    }

    LaunchedEffect(rendererHolder, currentPage) {
        val renderer = rendererHolder ?: return@LaunchedEffect
        if (pageCount <= 0 || currentPage !in 0 until pageCount) return@LaunchedEffect
        val bmp = withContext(Dispatchers.IO) {
            runCatching {
                renderer.openPage(currentPage).use { page ->
                    val targetWidth = 1080
                    val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
                    val targetHeight = (page.height * scale).toInt().coerceIn(300, 2400)
                    val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(android.graphics.Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }.getOrNull()
        }
        renderedBitmap = bmp
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pdf_preview_dialog"),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = title.ifBlank { "PDF Preview" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (pageCount > 0) {
                                Text(
                                    text = "Page ${currentPage + 1} of $pageCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("pdf_preview_close_btn")) {
                            Icon(Icons.Filled.Close, contentDescription = "Close PDF preview")
                        }
                    },
                    actions = {
                        if (!remoteUrl.isNullOrBlank()) {
                            IconButton(
                                onClick = { ExternalIntents.openWebUrl(context, remoteUrl) },
                                modifier = Modifier.testTag("pdf_preview_external_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open PDF externally")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (pageCount > 1) {
                    Surface(tonalElevation = 4.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = { if (currentPage > 0) currentPage -= 1 },
                                enabled = currentPage > 0,
                                modifier = Modifier.testTag("pdf_prev_page_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous page")
                            }
                            Text(
                                text = "Page ${currentPage + 1} / $pageCount",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            FilledTonalIconButton(
                                onClick = { if (currentPage < pageCount - 1) currentPage += 1 },
                                enabled = currentPage < pageCount - 1,
                                modifier = Modifier.testTag("pdf_next_page_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next page")
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Rendering PDF document…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    errorMessage != null -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ErrorOutline,
                                    contentDescription = "PDF preview error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "Unable to Preview PDF In-App",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (!remoteUrl.isNullOrBlank()) {
                                        Button(onClick = { ExternalIntents.openWebUrl(context, remoteUrl) }) {
                                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Open in Browser")
                                        }
                                    }
                                    OutlinedButton(onClick = onDismiss) {
                                        Text("Close")
                                    }
                                }
                            }
                        }
                    }
                    renderedBitmap != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    bitmap = renderedBitmap!!.asImageBitmap(),
                                    contentDescription = "Rendered PDF page ${currentPage + 1}",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No pages available in this PDF.")
                        }
                    }
                }
            }
        }
    }
}
