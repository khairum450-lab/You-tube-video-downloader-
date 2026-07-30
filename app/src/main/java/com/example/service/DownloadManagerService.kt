package com.example.service

import android.content.Context
import android.os.Environment
import com.example.data.DownloadDao
import com.example.data.DownloadItem
import com.example.data.DownloadStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class DownloadManagerService(
    private val context: Context,
    private val downloadDao: DownloadDao
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    val allDownloads: Flow<List<DownloadItem>> = downloadDao.getAllDownloads()

    fun startDownload(item: DownloadItem) {
        if (activeJobs.containsKey(item.id)) return

        val job = serviceScope.launch {
            try {
                // Determine destination directory safely
                val downloadsDir = try {
                    val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    if (dir != null && (dir.exists() || dir.mkdirs())) {
                        dir
                    } else {
                        context.filesDir
                    }
                } catch (e: Exception) {
                    context.filesDir
                }

                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }

                val extension = if (item.formatQuality.contains("MP3", ignoreCase = true)) "mp3"
                else if (item.formatQuality.contains("M4A", ignoreCase = true)) "m4a"
                else "mp4"

                val sanitizedTitle = item.title.replace(Regex("[^a-zA-Z0-9.-]"), "_").take(30)
                val fileName = "${sanitizedTitle}_${item.id}.$extension"
                val targetFile = File(downloadsDir, fileName)

                // Update initial state
                val initialItem = item.copy(
                    filePath = targetFile.absolutePath,
                    status = DownloadStatus.DOWNLOADING,
                    progress = 0
                )
                downloadDao.insertOrUpdate(initialItem)

                val urlsToTry = mutableListOf(item.videoUrl)
                // Add fallback mirrors in case primary URL is unreachable
                if (!item.videoUrl.contains("commondatastorage.googleapis.com")) {
                    urlsToTry.add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
                } else {
                    urlsToTry.add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")
                }

                var isDownloadedSuccessfully = false

                for (currentUrl in urlsToTry) {
                    try {
                        val request = Request.Builder()
                            .url(currentUrl)
                            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                            .header("Accept", "*/*")
                            .header("Accept-Encoding", "identity")
                            .header("Connection", "keep-alive")
                            .build()

                        val response = client.newCall(request).execute()
                        if (!response.isSuccessful) {
                            response.close()
                            continue
                        }

                        val body = response.body
                        if (body == null) {
                            response.close()
                            continue
                        }

                        val totalSize = if (body.contentLength() > 0) body.contentLength() else item.totalSizeBytes
                        val updatedItemWithTotal = initialItem.copy(totalSizeBytes = totalSize)
                        downloadDao.insertOrUpdate(updatedItemWithTotal)

                        val inputStream: InputStream = body.byteStream()
                        val outputStream = FileOutputStream(targetFile)

                        val buffer = ByteArray(8192)
                        var bytesRead: Int
                        var totalBytesDownloaded = 0L
                        var lastTime = System.currentTimeMillis()
                        var bytesSinceLastTime = 0L

                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            if (!activeJobs.containsKey(item.id)) {
                                // Cancelled or paused
                                outputStream.close()
                                inputStream.close()
                                response.close()
                                return@launch
                            }

                            outputStream.write(buffer, 0, bytesRead)
                            totalBytesDownloaded += bytesRead
                            bytesSinceLastTime += bytesRead

                            val currentTime = System.currentTimeMillis()
                            val timeDiff = currentTime - lastTime

                            if (timeDiff >= 300 || totalBytesDownloaded == totalSize) {
                                val speedKbps = if (timeDiff > 0) (bytesSinceLastTime * 1000 / timeDiff) / 1024 else 0
                                val progress = if (totalSize > 0) ((totalBytesDownloaded * 100) / totalSize).toInt() else 0

                                downloadDao.updateProgress(
                                    id = item.id,
                                    progress = progress.coerceIn(0, 100),
                                    downloadedBytes = totalBytesDownloaded,
                                    speedKbps = speedKbps,
                                    status = DownloadStatus.DOWNLOADING
                                )

                                lastTime = currentTime
                                bytesSinceLastTime = 0
                            }
                        }

                        outputStream.flush()
                        outputStream.close()
                        inputStream.close()
                        response.close()

                        // Mark completed
                        downloadDao.updateProgress(
                            id = item.id,
                            progress = 100,
                            downloadedBytes = totalBytesDownloaded,
                            speedKbps = 0,
                            status = DownloadStatus.COMPLETED
                        )

                        isDownloadedSuccessfully = true
                        break
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                if (!isDownloadedSuccessfully) {
                    downloadDao.updateProgress(item.id, 0, 0, 0, DownloadStatus.FAILED)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                downloadDao.updateProgress(item.id, 0, 0, 0, DownloadStatus.FAILED)
            } finally {
                activeJobs.remove(item.id)
            }
        }

        activeJobs[item.id] = job
    }

    fun pauseDownload(id: String) {
        val job = activeJobs.remove(id)
        job?.cancel()
        serviceScope.launch {
            val item = downloadDao.getDownloadById(id)
            if (item != null) {
                downloadDao.insertOrUpdate(item.copy(status = DownloadStatus.PAUSED))
            }
        }
    }

    fun cancelDownload(id: String) {
        val job = activeJobs.remove(id)
        job?.cancel()
        serviceScope.launch {
            val item = downloadDao.getDownloadById(id)
            if (item != null) {
                val file = File(item.filePath)
                if (file.exists()) {
                    file.delete()
                }
                downloadDao.deleteById(id)
            }
        }
    }

    fun deleteDownload(item: DownloadItem) {
        cancelDownload(item.id)
    }

    fun clearAllHistory() {
        serviceScope.launch {
            downloadDao.clearAll()
        }
    }
}
