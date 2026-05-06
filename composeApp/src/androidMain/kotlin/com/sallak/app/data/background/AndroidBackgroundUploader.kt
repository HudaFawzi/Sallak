package com.sallak.app.data.background

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sallak.app.domain.background.BackgroundUpload
import com.sallak.app.domain.background.BackgroundUploader
import com.sallak.app.domain.background.UploadMeta
import io.github.vinceglb.filekit.AndroidFile
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.mimeType
import io.github.vinceglb.filekit.name
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

internal class AndroidBackgroundUploader(
    private val context: Context
) : BackgroundUploader {

    override suspend fun enqueueUpload(
        files: List<PlatformFile>, metadata: UploadMeta
    ): List<BackgroundUpload> {
        val stagedFiles = files.map { file ->
            stageFile(file)
        }

        val requests = stagedFiles.map { stagedFile ->
            createUploadRequest(stagedFile, metadata)
        }

        WorkManager.getInstance(context).enqueue(requests)

        return requests.zip(stagedFiles) { request, stagedFile ->
            BackgroundUpload(
                id = request.id.toString(), fileName = stagedFile.fileName
            )
        }
    }

    private suspend fun stageFile(file: PlatformFile): StagedUploadFile =
        withContext(Dispatchers.IO) {
            val uploadId = UUID.randomUUID().toString()
            val safeName = file.name.toSafeFileName()
            val uploadDir = File(context.filesDir, "background_uploads/$uploadId")
            uploadDir.mkdirs()

            val destination = File(uploadDir, safeName)
            destination.outputStream().use { output ->
                when (val androidFile = file.androidFile) {
                    is AndroidFile.FileWrapper -> {
                        FileInputStream(androidFile.file).use { input ->
                            input.copyTo(output)
                        }
                    }

                    is AndroidFile.UriWrapper -> {
                        val input = context.contentResolver.openInputStream(androidFile.uri)
                            ?: error("Cannot open selected file: ${file.name}")
                        input.use { it.copyTo(output) }
                    }
                }
            }

            StagedUploadFile(
                path = destination.absolutePath,
                fileName = safeName,
                mimeType = file.mimeType()?.toString() ?: "application/octet-stream",
                totalBytes = destination.length()
            )
        }

    private fun createUploadRequest(
        stagedFile: StagedUploadFile, metadata: UploadMeta
    ): OneTimeWorkRequest =
        OneTimeWorkRequestBuilder<UploadWorker>().setInputData(stagedFile.toWorkData(metadata))
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            ).setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS
            )
            .addTag(UploadWorker.TAG)
            .addTag(UploadWorker.TAG_FILE_NAME_PREFIX + stagedFile.fileName.take(80))
            .addTag(UploadWorker.TAG_TOTAL_BYTES_PREFIX + stagedFile.totalBytes)
            .build()

    private fun StagedUploadFile.toWorkData(metadata: UploadMeta): Data =
        Data.Builder().putString(UploadWorker.KEY_FILE_PATH, path)
            .putString(UploadWorker.KEY_FILE_NAME, fileName)
            .putString(UploadWorker.KEY_MIME_TYPE, mimeType)
            .putString(UploadWorker.KEY_ALBUM_ID, metadata.albumId)
            .putString(UploadWorker.KEY_UPLOAD_URL, metadata.uploadUrl)
            .putLong(UploadWorker.KEY_TOTAL_BYTES, totalBytes)
            .apply {
                if (!metadata.accessToken.isNullOrBlank()) {
                    putString(UploadWorker.KEY_ACCESS_TOKEN, metadata.accessToken)
                }
            }.build()

    private fun String.toSafeFileName(): String =
        replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "upload.bin" }

    private data class StagedUploadFile(
        val path: String,
        val fileName: String,
        val mimeType: String,
        val totalBytes: Long
    )
}
