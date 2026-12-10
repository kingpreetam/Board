package com.example

import android.app.Application
import com.example.data.cloud.CloudContentRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.StudyRepository
import com.example.util.NetworkMonitor
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SslcMasterApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var curriculumRepository: CurriculumRepository
        private set
    lateinit var studyRepository: StudyRepository
        private set
    lateinit var networkMonitor: NetworkMonitor
        private set

    val cloudContentRepository: CloudContentRepository? by lazy {
        runCatching {
            val dbId = getString(R.string.firestore_database_id)
            CloudContentRepository(FirebaseFirestore.getInstance(dbId))
        }.getOrNull()
    }

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        curriculumRepository = CurriculumRepository()
        studyRepository = StudyRepository(
            context = this,
            studyDao = database.studyDao(),
            preferencesRepository = preferencesRepository
        )
        networkMonitor = NetworkMonitor(this)

        applicationScope.launch {
            studyRepository.initializeRemindersIfNeeded()
        }
    }
}
