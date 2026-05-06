package com.sallak.app.data.background

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.config.NetworkConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import org.koin.core.context.GlobalContext
import java.io.File
import java.util.concurrent.TimeUnit

internal class UploadWorker(
    context: Context, params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val filePath = inputData.getString(KEY_FILE_PATH) ?: return Result.failure(
            failureData("Missing upload file path")
        )
        val fileName = inputData.getString(KEY_FILE_NAME) ?: return Result.failure(
            failureData("Missing upload file name")
        )
        val mimeType = inputData.getString(KEY_MIME_TYPE) ?: "application/octet-stream"
        val albumId = inputData.getString(KEY_ALBUM_ID).orEmpty()
        val uploadUrl = inputData.getString(KEY_UPLOAD_URL) ?: return Result.failure(
            failureData("Missing upload URL")
        )
        val accessToken = currentAccessToken() ?: inputData.getString(KEY_ACCESS_TOKEN)

        val file = File(filePath)
        if (!file.exists() || !file.isFile) {
            return failUpload(fileName, "Staged upload file no longer exists")
        }

        return try {
            Log.i(
                LOG_TAG,
                "Starting background upload workId=$id file=$fileName size=${file.length()} attempt=$runAttemptCount"
            )
            publishProgress(fileName, 0, 0L, file.length())
            setForeground(createForegroundInfo(fileName, 0))

            val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("folder_id", albumId).addFormDataPart(
                    name = "files", filename = fileName, body = ProgressFileRequestBody(
                        file = file,
                        contentType = mimeType,
                        onProgress = { percent, uploadedBytes, totalBytes ->
                            publishProgress(fileName, percent, uploadedBytes, totalBytes)
                        }
                    )
                ).build()

            val requestBuilder = Request.Builder().url(uploadUrl).post(requestBody)
                .header("Accept", "application/json")

            if (!accessToken.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $accessToken")
            }

            var response = CLIENT.newCall(requestBuilder.build()).execute()
            try {
                if (response.code == HTTP_UNAUTHORIZED) {
                    val refreshedToken = refreshAccessToken()
                    if (!refreshedToken.isNullOrBlank()) {
                        Log.i(LOG_TAG, "Access token refreshed; retrying upload workId=$id")
                        response.close()
                        response = CLIENT.newCall(
                            requestBuilder
                                .header("Authorization", "Bearer $refreshedToken")
                                .build()
                        ).execute()
                    }
                }

                handleResponse(response, fileName, file)
            } finally {
                response.close()
            }
        } catch (exception: Exception) {
            Log.w(LOG_TAG, "Upload exception for workId=$id file=$fileName", exception)
            Result.retry()
        }
    }

    private fun handleResponse(
        response: okhttp3.Response,
        fileName: String,
        file: File
    ): Result =
        when {
            response.isSuccessful -> {
                Log.i(LOG_TAG, "Upload complete workId=$id file=$fileName code=${response.code}")
                publishProgress(fileName, 100, file.length(), file.length())
                file.parentFile?.deleteRecursively()
                showFinishedNotification(fileName, succeeded = true)
                Result.success()
            }

            response.code in RETRYABLE_STATUS_CODES || response.code >= 500 -> {
                Log.w(LOG_TAG, "Retryable upload failure workId=$id file=$fileName code=${response.code}")
                Result.retry()
            }

            else -> {
                failUpload(
                    fileName = fileName,
                    message = buildHttpFailureMessage(response.code, response.body.string())
                )
            }
        }

    private fun failUpload(fileName: String, message: String): Result {
        Log.e(LOG_TAG, "Non-retryable upload failure workId=$id file=$fileName: $message")
        showFinishedNotification(fileName, succeeded = false, detail = message)
        return Result.failure(failureData(message))
    }

    private suspend fun currentAccessToken(): String? =
        GlobalContext.getOrNull()
            ?.getOrNull<AppPreferencesDataSource>()
            ?.getAccessToken()

    private suspend fun refreshAccessToken(): String? {
        val preferences = GlobalContext.getOrNull()
            ?.getOrNull<AppPreferencesDataSource>()
            ?: return null
        val refreshToken = preferences.getRefreshToken() ?: return null

        return runCatching {
            val body = JSONObject()
                .put("refresh_token", refreshToken)
                .toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(NetworkConfig.BASE_URL.trimEnd('/') + "/api/auth/refresh")
                .post(body)
                .header("Accept", "application/json")
                .build()

            CLIENT.newCall(request).execute().use { response ->
                val responseBody = response.body.string()
                if (!response.isSuccessful) {
                    Log.w(
                        LOG_TAG,
                        "Token refresh failed while uploading workId=$id code=${response.code} body=${responseBody.take(MAX_ERROR_BODY_CHARS)}"
                    )
                    return@runCatching null
                }

                val newAccessToken = JSONObject(responseBody)
                    .optJSONObject("data")
                    ?.optString("access_token")
                    ?.takeIf { it.isNotBlank() }
                    ?: JSONObject(responseBody).optString("access_token").takeIf { it.isNotBlank() }

                if (!newAccessToken.isNullOrBlank()) {
                    preferences.saveTokens(newAccessToken, refreshToken)
                }

                newAccessToken
            }
        }.onFailure { exception ->
            Log.w(LOG_TAG, "Token refresh exception while uploading workId=$id", exception)
        }.getOrNull()
    }

    private fun buildHttpFailureMessage(code: Int, body: String?): String {
        val bodySnippet = body
            ?.lineSequence()
            ?.joinToString(" ")
            ?.take(MAX_ERROR_BODY_CHARS)
            ?.takeIf { it.isNotBlank() }

        return if (bodySnippet == null) {
            "Upload failed ($code)"
        } else {
            "Upload failed ($code): $bodySnippet"
        }
    }

    private fun publishProgress(
        fileName: String,
        percent: Int,
        uploadedBytes: Long,
        totalBytes: Long
    ) {
        setProgressAsync(
            Data.Builder()
                .putString(KEY_FILE_NAME, fileName)
                .putInt(KEY_PROGRESS, percent)
                .putLong(KEY_UPLOADED_BYTES, uploadedBytes)
                .putLong(KEY_TOTAL_BYTES, totalBytes)
                .build()
        )
        setForegroundAsync(createForegroundInfo(fileName, percent))
    }

    private fun createForegroundInfo(fileName: String, percent: Int): ForegroundInfo {
        ensureNotificationChannel()

        val cancelIntent = WorkManager
            .getInstance(applicationContext)
            .createCancelPendingIntent(id)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("Uploading $fileName")
            .setContentText("$percent% uploaded")
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, percent.coerceIn(0, 100), false)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Cancel",
                cancelIntent
            )
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notificationId(),
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(notificationId(), notification)
        }
    }

    private fun showFinishedNotification(fileName: String, succeeded: Boolean, detail: String? = null) {
        ensureNotificationChannel()
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(
                if (succeeded) android.R.drawable.stat_sys_upload_done
                else android.R.drawable.stat_notify_error
            )
            .setContentTitle(if (succeeded) "Upload complete" else "Upload failed")
            .setContentText(detail ?: fileName)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail ?: fileName))
            .setAutoCancel(true)
            .build()

        runCatching {
            notificationManager().notify(notificationId() + FINISHED_NOTIFICATION_OFFSET, notification)
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Uploads",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background upload progress"
        }
        notificationManager().createNotificationChannel(channel)
    }

    private fun notificationManager(): NotificationManager =
        applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun notificationId(): Int =
        (id.hashCode() and Int.MAX_VALUE).coerceAtLeast(1)

    private fun failureData(message: String): Data =
        Data.Builder()
            .putString(KEY_ERROR, message)
            .build()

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
        const val KEY_ERROR = "error"

        const val TAG_FILE_NAME_PREFIX = "background_upload_file:"
        const val TAG_TOTAL_BYTES_PREFIX = "background_upload_total:"

        private const val SEGMENT_SIZE = 8_192L
        private const val CHANNEL_ID = "uploads"
        private const val FINISHED_NOTIFICATION_OFFSET = 1_000_000
        private const val HTTP_UNAUTHORIZED = 401
        private const val MAX_ERROR_BODY_CHARS = 300
        private const val LOG_TAG = "UploadWorker"
        private val RETRYABLE_STATUS_CODES = setOf(408, 425, 429)
        private val CLIENT = OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.MINUTES).writeTimeout(5, TimeUnit.MINUTES)
            .callTimeout(0, TimeUnit.SECONDS).build()
    }
}
