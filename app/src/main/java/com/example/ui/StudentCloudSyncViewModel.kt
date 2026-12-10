package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudContentRepository
import com.example.data.cloud.GoogleAuthManager
import com.example.data.cloud.StudentCloudBundle
import com.example.data.cloud.unwrapFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/**
 * Auth-gated real-time Student synchronization ViewModel.
 * Attaches read-only Firestore PUBLISHED snapshot listeners ONLY when Firebase.auth.currentUser != null.
 * Never attempts unauthenticated Firestore queries on cold start.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StudentCloudSyncViewModel(
    private val cloudRepository: CloudContentRepository?
) : ViewModel() {

    val cloudBundle: StateFlow<StudentCloudBundle> = run {
        val repo = cloudRepository
        val authFlow = runCatching { GoogleAuthManager.authStateFlow(Firebase.auth) }
            .getOrElse { flowOf(null) }

        if (repo == null) {
            flowOf(StudentCloudBundle())
        } else {
            authFlow.flatMapLatest { user ->
                if (user == null) {
                    flowOf(StudentCloudBundle(isSignedIn = false))
                } else {
                    combine(
                        repo.observePublishedModelPapers().catch { err ->
                            val root = err.unwrapFirestoreError()
                            Log.w(TAG, "Student sync model_papers error", root)
                            emit(emptyList())
                        },
                        repo.observePublishedLbaMaterials().catch { err ->
                            val root = err.unwrapFirestoreError()
                            Log.w(TAG, "Student sync lba_materials error", root)
                            emit(emptyList())
                        },
                        repo.observePublishedPyqPapers().catch { err ->
                            val root = err.unwrapFirestoreError()
                            Log.w(TAG, "Student sync pyq_papers error", root)
                            emit(emptyList())
                        },
                        repo.observePublishedChapters().catch { err ->
                            val root = err.unwrapFirestoreError()
                            Log.w(TAG, "Student sync chapters error", root)
                            emit(emptyList())
                        }
                    ) { models, lbas, pyqs, chapters ->
                        StudentCloudBundle(
                            isSignedIn = true,
                            userEmail = user.email,
                            isAdminAccount = GoogleAuthManager.isSuperAdminUser(user),
                            isSyncing = false,
                            publishedModelPapers = models,
                            publishedLbaMaterials = lbas,
                            publishedPyqPapers = pyqs,
                            publishedChapters = chapters
                        )
                    }.catch { err ->
                        val root = err.unwrapFirestoreError()
                        Log.w(TAG, "Student cloud sync error", root)
                        emit(
                            StudentCloudBundle(
                                isSignedIn = true,
                                userEmail = user.email,
                                isAdminAccount = GoogleAuthManager.isSuperAdminUser(user),
                                syncError = root.localizedMessage ?: "Cloud sync temporarily unavailable."
                            )
                        )
                    }
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StudentCloudBundle()
    )

    companion object {
        private const val TAG = "StudentCloudSyncVM"
    }
}
