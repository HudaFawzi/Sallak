package com.sallak.app.data.background

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import java.io.File
import java.util.concurrent.TimeUnit

internal class UploadWorker(
    context: Context, params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val filePath = inputData.getString(KEY_FILE_PATH) ?: return Result.failure()
        val fileName = inputData.getString(KEY_FILE_NAME) ?: return Result.failure()
        val mimeType = inputData.getString(KEY_MIME_TYPE) ?: "application/octet-stream"
        val albumId = inputData.getString(KEY_ALBUM_ID).orEmpty()
        val uploadUrl = inputData.getString(KEY_UPLOAD_URL) ?: return Result.failure()
        val accessToken = inputData.getString(KEY_ACCESS_TOKEN)

        val file = File(filePath)
        if (!file.exists() || !file.isFile) return Result.failure()

        return try {
            val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("folder_id", albumId).addFormDataPart(
                    name = "files", filename = fileName, body = ProgressFileRequestBody(
                        file = file, contentType = mimeType, onProgress = ::publishProgress
                    )
                ).build()

            val requestBuilder = Request.Builder().url(uploadUrl).post(requestBody)
                .header("Accept", "application/json")

            if (!accessToken.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $accessToken")
            }

            CLIENT.newCall(requestBuilder.build()).execute().use { response ->
                when {
                    response.isSuccessful -> {
                        file.parentFile?.deleteRecursively()
                        Result.success()
                    }

                    response.code in RETRYABLE_STATUS_CODES -> Result.retry()
                    response.code >= 500 -> Result.retry()
                    else -> Result.failure()
                }
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun publishProgress(percent: Int, uploadedBytes: Long, totalBytes: Long) {
        setProgressAsync(
            Data.Builder().putInt(KEY_PROGRESS, percent).putLong(KEY_UPLOADED_BYTES, uploadedBytes)
                .putLong(KEY_TOTAL_BYTES, totalBytes).build()
        )
    }

    private class ProgressFileRequestBody(
        private val file: File,
        private val contentType: String,
        private val onProgress: (percent: Int, uploadedBytes: Long, totalBytes: Long) -> Unit
    ) : RequestBody() {

        override fun contentType() = contentType.toMediaTypeOrNull()

        override fun contentLength(): Long = file.length()

        override fun writeTo(sink: BufferedSink) {
            val totalBytes = contentLength()
            var uploadedBytes = 0L
            var lastPercent = -1

            file.source().use { source ->
                val buffer = Buffer()
                while (true) {
                    val read = source.read(buffer, SEGMENT_SIZE)
                    if (read == -1L) break

                    sink.write(buffer, read)
                    uploadedBytes += read
                    val percent = if (totalBytes > 0) {
                        ((uploadedBytes * 100) / totalBytes).toInt()
                    } else {
                        0
                    }

                    if (percent != lastPercent) {
                        lastPercent = percent
                        onProgress(percent, uploadedBytes, totalBytes)
                    }
                }
            }
        }
    }

    companion object {
        const val TAG = "background_upload"

        const val KEY_FILE_PATH = "file_path"
        const val KEY_FILE_NAME = "file_name"
        const val KEY_MIME_TYPE = "mime_type"
        const val KEY_ALBUM_ID = "album_id"
        const val KEY_UPLOAD_URL = "upload_url"
        const val KEY_ACCESS_TOKEN = "access_token"

        const val KEY_PROGRESS = "progress"
        const val KEY_UPLOADED_BYTES = "uploaded_bytes"
        const val KEY_TOTAL_BYTES = "total_bytes"

        private const val SEGMENT_SIZE = 8_192L
        private val RETRYABLE_STATUS_CODES = setOf(408, 425, 429)
        private val CLIENT = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.MINUTES).writeTimeout(5, TimeUnit.MINUTES)
            .callTimeout(0, TimeUnit.SECONDS).build()
    }
}
