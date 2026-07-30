package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DownloadItem
import com.example.data.DownloadStatus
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
    val selectedTab: Int = 0, // 0 = Extract & Download, 1 = Library, 2 = Guide
    val currentPlayingMedia: DownloadItem? = null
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

    fun extractVideoInfo() {
        val input = _uiState.value.urlInput.trim()
        if (input.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "ইউটিউব লিংক লিখুন বা পেস্ট করুন (Paste YouTube link)") }
            return
        }

        val videoId = YouTubeExtractor.extractVideoId(input)
        if (videoId == null) {
            _uiState.update { it.copy(errorMessage = "সঠিক ইউটিউব লিংক দিন (Invalid YouTube Link format)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMetadata = true, errorMessage = null, metadata = null) }
            val meta = YouTubeExtractor.fetchMetadata(input)
            if (meta != null) {
                _uiState.update { it.copy(isLoadingMetadata = false, metadata = meta) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingMetadata = false,
                        errorMessage = "ভিডিওর তথ্য আনা ব্যর্থ হয়েছে। আবার চেষ্টা করুন।"
                    )
                }
            }
        }
    }

    fun startDownload(qualityOption: QualityOption) {
        val meta = _uiState.value.metadata ?: return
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
        _uiState.update { it.copy(selectedTab = 1) } // Switch to Library tab to view download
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
        extractVideoInfo()
    }

    fun clearInput() {
        _uiState.update { it.copy(urlInput = "", metadata = null, errorMessage = null) }
    }
}
