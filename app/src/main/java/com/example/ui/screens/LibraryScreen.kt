package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DownloadItem
import com.example.data.DownloadStatus
import com.example.data.MediaType
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val downloads by viewModel.downloadsList.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") } // All, Video, Audio, Active, Completed
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()

    val downloadingList = remember(downloads) {
        downloads.filter { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PENDING || it.status == DownloadStatus.PAUSED }
    }

    val completedList = remember(downloads) {
        downloads.filter { it.status == DownloadStatus.COMPLETED }
    }

    val displayList = if (uiState.activeLibraryTab == 0) downloadingList else completedList

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title and Storage Info Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ডাউনলোড ম্যানেজার (Download Manager)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "চলমান: ${downloadingList.size} • সম্পন্ন: ${completedList.size}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = RedPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Internal Storage",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2 Primary Tabs: 'চলমান' (Downloading) & 'সম্পন্ন' (Downloaded)
        TabRow(
            selectedTabIndex = uiState.activeLibraryTab,
            containerColor = DarkSurface,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.activeLibraryTab]),
                    color = RedPrimary,
                    height = 3.dp
                )
            },
            divider = { Divider(color = DarkCardBorder) }
        ) {
            Tab(
                selected = uiState.activeLibraryTab == 0,
                onClick = { viewModel.setLibraryTab(0) },
                text = {
                    Text(
                        text = "চলমান (${downloadingList.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (uiState.activeLibraryTab == 0) RedPrimary else Color.Gray
                    )
                },
                modifier = Modifier.testTag("tab_downloading")
            )
            Tab(
                selected = uiState.activeLibraryTab == 1,
                onClick = { viewModel.setLibraryTab(1) },
                text = {
                    Text(
                        text = "সম্পন্ন (${completedList.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (uiState.activeLibraryTab == 1) RedPrimary else Color.Gray
                    )
                },
                modifier = Modifier.testTag("tab_completed")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (displayList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (uiState.activeLibraryTab == 0) Icons.Default.CloudDownload else Icons.Default.DownloadDone,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (uiState.activeLibraryTab == 0) "কোনো ভিডিও ডাউনলোড হচ্ছে না" else "কোনো সম্পন্ন ভিডিও পাওয়া যায়নি",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "হোম বা ব্রাউজার ট্যাবে গিয়ে ভিডিও সার্চ ও ডাউনলোড করুন",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(displayList, key = { it.id }) { item ->
                    DownloadCard(
                        item = item,
                        onPlay = { viewModel.playMedia(item) },
                        onPause = { viewModel.pauseDownload(item.id) },
                        onResume = { viewModel.resumeDownload(item) },
                        onDelete = { viewModel.deleteDownload(item) },
                        onOpen = {
                            val file = File(item.filePath)
                            if (file.exists()) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        val mimeType = if (item.mediaType == MediaType.AUDIO) "audio/*" else "video/*"
                                        setDataAndType(Uri.fromFile(file), mimeType)
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadCard(
    item: DownloadItem,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("download_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(90.dp, 64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceVariant)
                ) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    if (item.status == DownloadStatus.COMPLETED) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${item.channel} • ${item.formatQuality}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Status Badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        when (item.status) {
                            DownloadStatus.DOWNLOADING -> {
                                Text(
                                    text = "ডাউনলোড হচ্ছে: ${item.progress}% (${item.speedKbps} KB/s)",
                                    fontSize = 11.sp,
                                    color = RedPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            DownloadStatus.COMPLETED -> {
                                Text(
                                    text = "সম্পন্ন হয়েছে • ${formatFileSize(item.downloadedBytes)}",
                                    fontSize = 11.sp,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            DownloadStatus.PAUSED -> {
                                Text(
                                    text = "স্থগিত (Paused)",
                                    fontSize = 11.sp,
                                    color = PendingOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            DownloadStatus.FAILED -> {
                                Text(
                                    text = "ব্যর্থ হয়েছে (Failed)",
                                    fontSize = 11.sp,
                                    color = RedPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            DownloadStatus.PENDING -> {
                                Text(
                                    text = "অপেক্ষা করছে...",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.PAUSED) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { item.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = RedPrimary,
                    trackColor = DarkSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.status == DownloadStatus.COMPLETED) {
                    FilledTonalButton(
                        onClick = onPlay,
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = RedPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("চালান", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onOpen,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("খুলুন", fontSize = 12.sp, color = Color.LightGray)
                    }
                } else if (item.status == DownloadStatus.DOWNLOADING) {
                    OutlinedButton(
                        onClick = onPause,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = PendingOrange
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("পজ", fontSize = 12.sp, color = PendingOrange)
                    }
                } else if (item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.FAILED) {
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("পুনরায় চালু", fontSize = 12.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

fun formatFileSize(sizeBytes: Long): String {
    if (sizeBytes <= 0) return "0 MB"
    val mb = sizeBytes / (1024.0 * 1024.0)
    return String.format("%.1f MB", mb)
}
