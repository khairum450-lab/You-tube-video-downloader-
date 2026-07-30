package com.example.model

import com.example.data.MediaType

data class QualityOption(
    val label: String,         // e.g. "1080p Full HD"
    val format: String,        // e.g. "MP4"
    val estimatedSize: String, // e.g. "145.2 MB"
    val sizeBytes: Long,
    val mediaType: MediaType,
    val downloadUrl: String
)

data class VideoMetadata(
    val videoId: String,
    val title: String,
    val channelName: String,
    val duration: String,
    val viewsCount: String,
    val thumbnailUrl: String,
    val originalUrl: String,
    val options: List<QualityOption>
)
