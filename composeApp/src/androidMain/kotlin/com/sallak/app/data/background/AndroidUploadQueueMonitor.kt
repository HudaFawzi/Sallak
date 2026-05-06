package com.sallak.app.data.background

import android.content.Context
import androidx.lifecycle.Observer
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.sallak.app.domain.background.UploadQueueItem
import com.sallak.app.domain.background.UploadQueueMonitor
import com.sallak.app.domain.background.UploadStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.channels.awaitClose
import java.util.UUID

internal class AndroidUploadQueueMonitor(
    context: Context
) : UploadQueueMonitor {

    private val workManager = WorkManager.getInstance(context)

    override val uploads: Flow<List<UploadQueueItem>> =
        callbackFlow {
            val liveData = workManager.getWorkInfosByTagLiveData(UploadWorker.TAG)
            val observer = Observer<List<WorkInfo>> { workInfos ->
                trySend(workInfos)
            }
            liveData.observeForever(observer)
            awaitClose {
                liveData.removeObserver(observer)
            }
        }
            .map { workInfos ->
                workInfos
                    .map { it.toUploadQueueItem() }
                    .sortedWith(
                        compareByDescending<UploadQueueItem> { it.isActive }
                            .thenByDescending { it.status == UploadStatus.COMPLETED }
                    )
            }

    override suspend fun refresh() = Unit

    override fun cancelUpload(id: String) {
        runCatching {
            workManager.cancelWorkById(UUID.fromString(id))
        }
    }

    private fun WorkInfo.toUploadQueueItem(): UploadQueueItem {
        val progressData = progress
        val progressPercent = progressData.getInt(
            UploadWorker.KEY_PROGRESS,
            if (state == WorkInfo.State.SUCCEEDED) 100 else 0
        )
        val uploadedBytes = progressData.getLong(UploadWorker.KEY_UPLOADED_BYTES, 0L)
        val totalBytes = progressData.getLong(
            UploadWorker.KEY_TOTAL_BYTES,
            tagValue(UploadWorker.TAG_TOTAL_BYTES_PREFIX)?.toLongOrNull() ?: 0L
        )

        return UploadQueueItem(
            id = id.toString(),
            fileName = progressData.getString(UploadWorker.KEY_FILE_NAME)
                ?: tagValue(UploadWorker.TAG_FILE_NAME_PREFIX)
                ?: "Upload",
            status = toUploadStatus(),
            progress = progressPercent.coerceIn(0, 100),
            uploadedBytes = uploadedBytes,
            totalBytes = totalBytes,
            error = outputData.getString(UploadWorker.KEY_ERROR)
        )
    }

    private fun WorkInfo.toUploadStatus(): UploadStatus =
        when (state) {
            WorkInfo.State.ENQUEUED -> {
                if (runAttemptCount > 0) UploadStatus.RETRYING else UploadStatus.QUEUED
            }

            WorkInfo.State.RUNNING -> UploadStatus.UPLOADING
            WorkInfo.State.SUCCEEDED -> UploadStatus.COMPLETED
            WorkInfo.State.FAILED -> UploadStatus.FAILED
            WorkInfo.State.CANCELLED -> UploadStatus.CANCELED
            WorkInfo.State.BLOCKED -> UploadStatus.QUEUED
        }

    private fun WorkInfo.tagValue(prefix: String): String? =
        tags.firstOrNull { it.startsWith(prefix) }?.removePrefix(prefix)
}
