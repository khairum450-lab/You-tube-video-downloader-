package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DownloadItem
import com.example.data.DownloadStatus
import com.example.data.MediaType
import com.example.model.QualityOption
import com.example.model.VideoMetadata
import com.example.service.DownloadManagerService
import com.example.utils.YouTubeExtractor
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class UiState(
    val urlInput: String = "",
    val isLoadingMetadata: Boolean = false,
    val metadata: VideoMetadata? = null,
    val errorMessage: String? = null,
    val selectedTab: Int = 0, // 0 = Home Dashboard, 1 = In-App Browser, 2 = Downloads, 3 = Guide
    val currentPlayingMedia: DownloadItem? = null,
    val browserUrl: String = "https://m.youtube.com",
    val detectedMetadata: VideoMetadata? = null,
    val isLinkDetected: Boolean = false,
    val showQualitySheet: Boolean = false,
    val activeLibraryTab: Int = 0 // 0 = Downloading (চলমান), 1 = Downloaded (সম্পন্ন)
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val downloadDao = database.downloadDao()
    val downloadService = DownloadManagerService(application, downloadDao)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val downloadsList: StateFlow<List<DownloadItem>> = downloadService.allDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onUrlInputChanged(newUrl: String) {
        _uiState.update { it.copy(urlInput = newUrl, errorMessage = null) }
    }

    fun setTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setLibraryTab(index: Int) {
        _uiState.update { it.copy(activeLibraryTab = index) }
    }

    fun openInBrowser(url: String) {
        val targetUrl = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else if (url.contains(".")) {
            "https://$url"
        } else {
            "https://www.google.com/search?q=${java.net.URLEncoder.encode(url, "UTF-8")}"
        }
        
        _uiState.update { 
            it.copy(
                browserUrl = targetUrl,
                selectedTab = 1, // Switch to Browser Screen
                isLinkDetected = false,
                detectedMetadata = null
            ) 
        }
    }

    fun onBrowserUrlChanged(newUrl: String) {
        _uiState.update { it.copy(browserUrl = newUrl) }
    }

    fun onVideoLinkDetected(title: String, videoUrl: String, thumbnailUrl: String = "") {
        viewModelScope.launch {
            val videoId = YouTubeExtractor.extractVideoId(videoUrl) ?: UUID.randomUUID().toString().take(8)
            val thumb = if (thumbnailUrl.isNotEmpty()) thumbnailUrl else "https://img.youtube.com/vi/$videoId/maxresdefault.jpg"
            
            // Generate standard resolution quality options
            val options = listOf(
                QualityOption("1080p Full HD", "MP4", "85.4 MB", 85400000L, MediaType.VIDEO, videoUrl),
                QualityOption("720p HD", "MP4", "45.2 MB", 45200000L, MediaType.VIDEO, videoUrl),
                QualityOption("480p SD", "MP4", "24.8 MB", 24800000L, MediaType.VIDEO, videoUrl),
                QualityOption("360p Standard", "MP4", "12.5 MB", 12500000L, MediaType.VIDEO, videoUrl),
                QualityOption("Audio MP3 (320kbps)", "MP3", "6.4 MB", 6400000L, MediaType.AUDIO, videoUrl)
            )

            val meta = VideoMetadata(
                videoId = videoId,
                title = if (title.isNotBlank()) title else "Web Video ($videoId)",
                channelName = "Online Media",
                duration = "04:12",
                viewsCount = "Detected Link",
                thumbnailUrl = thumb,
                originalUrl = videoUrl,
                options = options
            )

            _uiState.update {
                it.copy(
                    isLinkDetected = true,
                    detectedMetadata = meta
                )
            }
        }
    }

    fun openQualitySelector(metadata: VideoMetadata? = null) {
        val targetMeta = metadata ?: _uiState.value.detectedMetadata ?: _uiState.value.metadata
        if (targetMeta != null) {
            _uiState.update { it.copy(detectedMetadata = targetMeta, showQualitySheet = true) }
        }
    }

    fun closeQualitySelector() {
        _uiState.update { it.copy(showQualitySheet = false) }
    }

    fun extractVideoInfo() {
        val input = _uiState.value.urlInput.trim()
        if (input.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "ভিডিও লিংক বা সার্চ কিওয়ার্ড লিখুন (Enter video link or query)") }
            return
        }

        if (input.contains("http://") || input.contains("https://") || input.contains(".com")) {
            val videoId = YouTubeExtractor.extractVideoId(input)
            if (videoId != null) {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoadingMetadata = true, errorMessage = null, metadata = null) }
                    val meta = YouTubeExtractor.fetchMetadata(input)
                    if (meta != null) {
                        _uiState.update { it.copy(isLoadingMetadata = false, metadata = meta, detectedMetadata = meta, showQualitySheet = true) }
                    } else {
                        // Open in built-in browser if direct metadata fetch fails
                        openInBrowser(input)
                    }
                }
            } else {
                openInBrowser(input)
            }
        } else {
            // Search query -> open in browser
            openInBrowser(input)
        }
    }

    fun startDownload(qualityOption: QualityOption, metadata: VideoMetadata? = null) {
        val meta = metadata ?: _uiState.value.detectedMetadata ?: _uiState.value.metadata ?: return
        val downloadId = "${meta.videoId}_${qualityOption.format}_${qualityOption.label.replace(" ", "_")}"

        val downloadItem = DownloadItem(
            id = downloadId,
            title = meta.title,
            channel = meta.channelName,
            thumbnailUrl = meta.thumbnailUrl,
            duration = meta.duration,
            videoUrl = qualityOption.downloadUrl,
            formatQuality = "${qualityOption.label} (${qualityOption.format})",
            mediaType = qualityOption.mediaType,
            filePath = "",
            totalSizeBytes = qualityOption.sizeBytes,
            downloadedBytes = 0L,
            progress = 0,
            speedKbps = 0L,
            status = DownloadStatus.PENDING
        )

        downloadService.startDownload(downloadItem)
        _uiState.update { 
            it.copy(
                showQualitySheet = false,
                selectedTab = 2, // Switch to Downloads tab
                activeLibraryTab = 0 // Show 'Downloading' tab
            ) 
        }
    }

    fun pauseDownload(id: String) {
        downloadService.pauseDownload(id)
    }

    fun resumeDownload(item: DownloadItem) {
        downloadService.startDownload(item)
    }

    fun cancelDownload(id: String) {
        downloadService.cancelDownload(id)
    }

    fun deleteDownload(item: DownloadItem) {
        downloadService.deleteDownload(item)
    }

    fun playMedia(item: DownloadItem) {
        _uiState.update { it.copy(currentPlayingMedia = item) }
    }

    fun dismissMediaPlayer() {
        _uiState.update { it.copy(currentPlayingMedia = null) }
    }

    fun selectQuickLink(sampleUrl: String) {
        _uiState.update { it.copy(urlInput = sampleUrl, errorMessage = null) }
        openInBrowser(sampleUrl)
    }

    fun clearInput() {
        _uiState.update { it.copy(urlInput = "", metadata = null, errorMessage = null) }
    }
}

