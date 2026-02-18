package com.hacaton.metroai.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hacaton.metroai.data.local.AppDatabase
import com.hacaton.metroai.data.remote.RetrofitModule
import com.hacaton.metroai.util.ConnectivityHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * WorkManager Worker для отправки черновиков при появлении сети.
 */
class UploadDefectWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val db = AppDatabase.getInstance(context)
    private val api = RetrofitModule.defectApi
    private val dao = db.defectDraftDao()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        if (!ConnectivityHelper.isConnected(applicationContext)) {
            return@withContext Result.retry()
        }

        val list = dao.getAllDraftsOnce()
        var hasFailure = false

        for (entity in list) {
            val request = entity.toDefectReport().toApiRequest()
            if (request.photoBase64.isNullOrBlank()) continue
            try {
                val response = api.submitDefect(request)
                if (response.isSuccessful) {
                    dao.deleteById(entity.id)
                } else {
                    hasFailure = true
                }
            } catch (e: Exception) {
                hasFailure = true
            }
        }

        if (hasFailure) Result.retry() else Result.success()
    }
}
