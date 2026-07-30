package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    COMPLETED,
    PAUSED,
    FAILED
}

enum class MediaType {
    VIDEO,
    AUDIO
}

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey val id: String, // Video ID or unique UUID
    val title: String,
    val channel: String,
    val thumbnailUrl: String,
    val duration: String,
    val videoUrl: String,
    val formatQuality: String, // e.g. "1080p MP4", "720p MP4", "320kbps MP3"
    val mediaType: MediaType,
    val filePath: String,
    val totalSizeBytes: Long,
    val downloadedBytes: Long,
    val progress: Int, // 0 to 100
    val speedKbps: Long,
    val status: DownloadStatus,
    val timestamp: Long = System.currentTimeMillis()
)
