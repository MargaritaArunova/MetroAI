package com.hacaton.metroai.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.hacaton.metroai.data.local.DefectDraftEntity
import com.hacaton.metroai.data.local.AppDatabase
import com.hacaton.metroai.data.model.DefectReport
import com.hacaton.metroai.data.remote.RetrofitModule
import com.hacaton.metroai.util.ConnectivityHelper
import com.hacaton.metroai.worker.UploadDefectWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class DefectRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).defectDraftDao()
    private val api = RetrofitModule.defectApi
    private val workManager = WorkManager.getInstance(context)

    val drafts: Flow<List<DefectReport>> = dao.getAllDrafts().map { list ->
        list.map { it.toDefectReport() }
    }

    suspend fun submitReport(report: DefectReport): Result<Unit> = withContext(Dispatchers.IO) {
        if (!ConnectivityHelper.isConnected(context)) {
            saveDraft(report)
            scheduleUploadWork()
            return@withContext Result.success(Unit) // сохранено как черновик
        }

        val request = report.toApiRequest()
        if (request.photoBase64.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Нет фото"))
        }

        return@withContext try {
            val response = api.submitDefect(request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                saveDraft(report)
                scheduleUploadWork()
                Result.success(Unit)
            }
        } catch (e: Exception) {
            saveDraft(report)
            scheduleUploadWork()
            Result.success(Unit)
        }
    }

    private suspend fun saveDraft(report: DefectReport) {
        dao.insert(DefectDraftEntity.from(report))
    }

    private fun scheduleUploadWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val work = OneTimeWorkRequestBuilder<UploadDefectWorker>()
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniqueWork(
            UPLOAD_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            work
        )
    }

    fun schedulePeriodicUpload() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val work = OneTimeWorkRequestBuilder<UploadDefectWorker>()
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniqueWork(
            UPLOAD_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            work
        )
    }

    companion object {
        private const val UPLOAD_WORK_NAME = "upload_defect_drafts"
    }
}
