package com.sallak.app.domain.background

import kotlinx.coroutines.flow.Flow

interface UploadQueueMonitor {
    val uploads: Flow<List<UploadQueueItem>>

    suspend fun refresh()

    fun cancelUpload(id: String)
}

data class UploadQueueItem(
    val id: String,
    val fileName: String,
    val status: UploadStatus,
    val progress: Int,
    val uploadedBytes: Long,
    val totalBytes: Long,
    val error: String? = null
) {
    val isActive: Boolean
        get() = status == UploadStatus.QUEUED ||
            status == UploadStatus.UPLOADING ||
            status == UploadStatus.RETRYING
}

enum class UploadStatus {
    QUEUED,
    UPLOADING,
    RETRYING,
    COMPLETED,
    FAILED,
    CANCELED
}
