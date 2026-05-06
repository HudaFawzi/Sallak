package com.sallak.app.data.background

import com.sallak.app.domain.background.BackgroundUpload
import com.sallak.app.domain.background.BackgroundUploader
import com.sallak.app.domain.background.UploadMeta
import com.sallak.app.domain.background.UploadQueueItem
import com.sallak.app.domain.background.UploadQueueMonitor
import com.sallak.app.domain.background.UploadStatus
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.mimeType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.sink
import io.github.vinceglb.filekit.source
import io.github.vinceglb.filekit.withScopedAccess
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.readString
import kotlinx.io.writeString
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileProtectionCompleteUntilFirstUserAuthentication
import platform.Foundation.NSFileProtectionKey
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSURLSessionConfiguration
import platform.Foundation.NSURLSessionDataDelegateProtocol
import platform.Foundation.NSURLSessionDelegateProtocol
import platform.Foundation.NSURLSessionTask
import platform.Foundation.NSURLSessionTaskDelegateProtocol
import platform.Foundation.NSUserDomainMask
import platform.Foundation.setHTTPMethod
import platform.Foundation.setValue
import platform.Foundation.uploadTaskWithRequest
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import kotlin.random.Random

internal class IosBackgroundUploader : BackgroundUploader {

    override suspend fun enqueueUpload(
        files: List<PlatformFile>, metadata: UploadMeta
    ): List<BackgroundUpload> = files.map { file ->
        enqueueSingleFile(file, metadata)
    }

    private fun enqueueSingleFile(
        file: PlatformFile, metadata: UploadMeta
    ): BackgroundUpload {
        val uploadId = newUploadId()
        val fileName = file.name.toSafeFileName()
        val mimeType = file.mimeType()?.toString() ?: "application/octet-stream"
        val boundary = "SallakBoundary-$uploadId"
        val bodyPath = writeMultipartBodyFile(
            uploadId = uploadId,
            file = file,
            fileName = fileName,
            mimeType = mimeType,
            albumId = metadata.albumId,
            boundary = boundary
        )
        writeUploadMetadata(uploadId, fileName)
        IosUploadQueue.upsert(
            UploadQueueItem(
                id = uploadId,
                fileName = fileName,
                status = UploadStatus.QUEUED,
                progress = 0,
                uploadedBytes = 0L,
                totalBytes = 0L
            )
        )
        IosUploadNotifications.requestAuthorization()

        val request = NSMutableURLRequest.requestWithURL(
            URL = NSURL(string = metadata.uploadUrl)
        ).mutableCopy() as NSMutableURLRequest
        request.setHTTPMethod("POST")
        request.setValue("application/json", forHTTPHeaderField = "Accept")
        request.setValue(
            "multipart/form-data; boundary=$boundary", forHTTPHeaderField = "Content-Type"
        )
        if (!metadata.accessToken.isNullOrBlank()) {
            request.setValue("Bearer ${metadata.accessToken}", forHTTPHeaderField = "Authorization")
        }

        val task = IosBackgroundUploadSession.session.uploadTaskWithRequest(
            request = request, fromFile = NSURL.fileURLWithPath(bodyPath)
        )
        task.taskDescription = uploadId
        task.resume()
        IosUploadQueue.updateStatus(uploadId, UploadStatus.UPLOADING)

        return BackgroundUpload(uploadId, fileName)
    }

    private fun writeMultipartBodyFile(
        uploadId: String,
        file: PlatformFile,
        fileName: String,
        mimeType: String,
        albumId: String,
        boundary: String
    ): String {
        val uploadDir = uploadDirectory(uploadId)
        val bodyPath = "$uploadDir/body.multipart"
        val destination = PlatformFile(bodyPath)

        destination.sink().use { sink ->
            sink.writeUtf8("--$boundary\r\n")
            sink.writeUtf8("Content-Disposition: form-data; name=\"folder_id\"\r\n\r\n")
            sink.writeUtf8(albumId)
            sink.writeUtf8("\r\n")

            sink.writeUtf8("--$boundary\r\n")
            sink.writeUtf8(
                "Content-Disposition: form-data; name=\"files\"; filename=\"${fileName.toMultipartFileName()}\"\r\n"
            )
            sink.writeUtf8("Content-Type: $mimeType\r\n\r\n")
            file.withScopedAccess { scopedFile ->
                scopedFile.source().use { source ->
                    source.copyTo(sink)
                }
            }
            sink.writeUtf8("\r\n--$boundary--\r\n")
        }
        applyBackgroundUploadFileProtection(bodyPath)

        return bodyPath
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun uploadDirectory(uploadId: String): String {
        val root = backgroundUploadsDirectory()
        val path = "$root/$uploadId"
        NSFileManager.defaultManager.createDirectoryAtPath(
            path = path,
            withIntermediateDirectories = true,
            attributes = backgroundUploadFileAttributes(),
            error = null
        )
        return path
    }

    private fun String.toSafeFileName(): String =
        replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "upload.bin" }

    private fun String.toMultipartFileName(): String = replace("\\", "\\\\").replace("\"", "\\\"")

    private fun newUploadId(): String =
        "${Random.nextLong().toString(16)}-${Random.nextLong().toString(16)}"
}

internal object IosUploadQueue : UploadQueueMonitor {
    private val _uploads = MutableStateFlow<List<UploadQueueItem>>(emptyList())

    override val uploads: StateFlow<List<UploadQueueItem>> = _uploads.asStateFlow()

    override suspend fun refresh() = Unit

    override fun cancelUpload(id: String) {
        IosBackgroundUploadSession.cancelUpload(id)
        updateStatus(id, UploadStatus.CANCELED)
        deleteUploadDirectory(id)
    }

    fun upsert(item: UploadQueueItem) {
        _uploads.update { current ->
            listOf(item) + current.filterNot { it.id == item.id }
        }
    }

    fun updateStatus(id: String, status: UploadStatus, error: String? = null) {
        _uploads.update { current ->
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        status = status,
                        progress = if (status == UploadStatus.COMPLETED) 100 else item.progress,
                        error = error
                    )
                } else {
                    item
                }
            }
        }
    }

    fun updateProgress(id: String, uploadedBytes: Long, totalBytes: Long) {
        val fileName = readUploadFileName(id) ?: "Upload"
        val progress = if (totalBytes > 0) {
            ((uploadedBytes * 100) / totalBytes).toInt()
        } else {
            0
        }

        upsert(
            UploadQueueItem(
                id = id,
                fileName = fileName,
                status = UploadStatus.UPLOADING,
                progress = progress.coerceIn(0, 100),
                uploadedBytes = uploadedBytes,
                totalBytes = totalBytes
            )
        )
    }
}

object IosBackgroundUploadBridge {
    fun handleEventsForBackgroundURLSession(
        identifier: String, completionHandler: () -> Unit
    ) {
        IosBackgroundUploadSession.handleEvents(identifier, completionHandler)
    }
}

private object IosBackgroundUploadSession {
    private const val IDENTIFIER = "com.sallak.app.background-upload"

    private val delegate = IosBackgroundUploadDelegate()

    val session: NSURLSession by lazy {
        val config = NSURLSessionConfiguration.backgroundSessionConfigurationWithIdentifier(
            identifier = IDENTIFIER
        )
        config.setDiscretionary(false)
        config.setSessionSendsLaunchEvents(true)

        NSURLSession.sessionWithConfiguration(
            configuration = config, delegate = delegate, delegateQueue = NSOperationQueue.mainQueue
        )
    }

    fun handleEvents(identifier: String, completionHandler: () -> Unit) {
        if (identifier == IDENTIFIER) {
            delegate.completionHandler = completionHandler
            session.configuration
        } else {
            completionHandler()
        }
    }

    fun cancelUpload(id: String) {
        session.getAllTasksWithCompletionHandler { tasks ->
            tasks
                .orEmpty()
                .filterIsInstance<NSURLSessionTask>()
                .filter { it.taskDescription == id }
                .forEach { it.cancel() }
        }
    }
}

private class IosBackgroundUploadDelegate : NSObject(), NSURLSessionDelegateProtocol,
    NSURLSessionTaskDelegateProtocol, NSURLSessionDataDelegateProtocol {

    var completionHandler: (() -> Unit)? = null

    override fun URLSession(
        session: NSURLSession,
        task: NSURLSessionTask,
        didSendBodyData: Long,
        totalBytesSent: Long,
        totalBytesExpectedToSend: Long
    ) {
        task.taskDescription?.let { id ->
            IosUploadQueue.updateProgress(
                id = id,
                uploadedBytes = totalBytesSent,
                totalBytes = totalBytesExpectedToSend
            )
        }
    }

    override fun URLSession(
        session: NSURLSession, task: NSURLSessionTask, didCompleteWithError: NSError?
    ) {
        val response = task.response as? NSHTTPURLResponse
        val statusCode = response?.statusCode?.toInt()
        val succeeded = didCompleteWithError == null && statusCode in 200..299
        val uploadId = task.taskDescription
        val fileName = uploadId?.let(::readUploadFileName) ?: "Upload"

        if (succeeded) {
            uploadId?.let {
                IosUploadQueue.updateStatus(it, UploadStatus.COMPLETED)
                deleteUploadDirectory(it)
            }
            IosUploadNotifications.show(
                title = "Upload complete",
                body = fileName
            )
        } else {
            val message = didCompleteWithError?.localizedDescription
                ?: statusCode?.let { "Upload failed ($it)" }
                ?: "Upload failed"
            uploadId?.let {
                IosUploadQueue.updateStatus(it, UploadStatus.FAILED, message)
            }
            IosUploadNotifications.show(
                title = "Upload failed",
                body = fileName
            )
        }
    }

    override fun URLSessionDidFinishEventsForBackgroundURLSession(session: NSURLSession) {
        completionHandler?.invoke()
        completionHandler = null
    }
}

private fun RawSink.writeUtf8(value: String) {
    val buffer = Buffer()
    buffer.writeString(value)
    write(buffer, buffer.size)
}

private fun RawSource.copyTo(sink: RawSink) {
    val buffer = Buffer()
    while (true) {
        val read = readAtMostTo(buffer, COPY_BUFFER_SIZE_BYTES)
        if (read == -1L) break
        sink.write(buffer, read)
    }
}

private fun writeUploadMetadata(uploadId: String, fileName: String) {
    PlatformFile("${backgroundUploadsDirectory()}/$uploadId/metadata.txt")
        .sink()
        .use { sink -> sink.writeUtf8(fileName) }
}

private fun readUploadFileName(uploadId: String): String? =
    runCatching {
        val source = PlatformFile("${backgroundUploadsDirectory()}/$uploadId/metadata.txt").source()
        source.use {
            val buffer = Buffer()
            val read = it.readAtMostTo(buffer, 4_096)
            if (read == -1L) null else buffer.readString()
        }
    }.getOrNull()

@OptIn(ExperimentalForeignApi::class)
private fun deleteUploadDirectory(uploadId: String) {
    NSFileManager.defaultManager.removeItemAtPath(
        path = "${backgroundUploadsDirectory()}/$uploadId", error = null
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun applyBackgroundUploadFileProtection(path: String) {
    NSFileManager.defaultManager.setAttributes(
        attributes = backgroundUploadFileAttributes(), ofItemAtPath = path, error = null
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun backgroundUploadsDirectory(): String {
    val appSupport = NSFileManager.defaultManager.URLsForDirectory(
            NSApplicationSupportDirectory,
            NSUserDomainMask
        ).firstOrNull()?.let { it as? NSURL }?.path
        ?: error("Application Support directory is unavailable")

    val path = "$appSupport/background_uploads"
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = path,
        withIntermediateDirectories = true,
        attributes = backgroundUploadFileAttributes(),
        error = null
    )
    return path
}

private fun backgroundUploadFileAttributes(): Map<Any?, *> =
    mapOf(NSFileProtectionKey to NSFileProtectionCompleteUntilFirstUserAuthentication)

private object IosUploadNotifications {
    private var didRequestAuthorization = false

    fun requestAuthorization() {
        if (didRequestAuthorization) return
        didRequestAuthorization = true

        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(
                options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
                completionHandler = { _, _ -> }
            )
    }

    fun show(title: String, body: String) {
        val content = UNMutableNotificationContent().apply {
            setValue(title, forKey = "title")
            setValue(body, forKey = "body")
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            timeInterval = 1.0,
            repeats = false
        )
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = "upload-${Random.nextLong()}",
            content = content,
            trigger = trigger
        )

        UNUserNotificationCenter.currentNotificationCenter()
            .addNotificationRequest(request, withCompletionHandler = null)
    }
}

private const val COPY_BUFFER_SIZE_BYTES = 8_192L
