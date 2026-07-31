package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaType
import com.example.model.QualityOption
import com.example.model.VideoMetadata
import com.example.ui.MainViewModel
import com.example.ui.components.MediaPlayerDialog
import com.example.ui.components.QualitySelectorBottomSheet
import com.example.ui.theme.*

data class PlatformShortcut(
    val name: String,
    val url: String,
    val color: Color,
    val label: String
)

data class TrendingVideo(
    val id: String,
    val title: String,
    val channel: String,
    val duration: String,
    val views: String,
    val platform: String,
    val thumbnailUrl: String,
    val originalUrl: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val shortcuts = remember {
        listOf(
            PlatformShortcut("YouTube", "https://m.youtube.com", Color(0xFFFF0000), "ইউটিউব"),
            PlatformShortcut("Facebook", "https://m.facebook.com", Color(0xFF1877F2), "ফেসবুক"),
            PlatformShortcut("Instagram", "https://www.instagram.com", Color(0xFFE4405F), "ইনস্টাগ্রাম"),
            PlatformShortcut("TikTok", "https://www.tiktok.com", Color(0xFF000000), "টিকটক"),
            PlatformShortcut("Twitter", "https://x.com", Color(0xFF1DA1F2), "টুইটার/X"),
            PlatformShortcut("Dailymotion", "https://www.dailymotion.com", Color(0xFF0066DC), "ডেইলিমোশন"),
            PlatformShortcut("Vimeo", "https://vimeo.com", Color(0xFF1AB7EA), "ভিমিও"),
            PlatformShortcut("Pinterest", "https://www.pinterest.com", Color(0xFFBD081C), "পিনটারেস্ট")
        )
    }

    val trendingVideos = remember {
        listOf(
            TrendingVideo(
                id = "trending_1",
                title = "দুনিয়া টাকার গোলাম ২০ | Prank King | Shoeb Shanto | Natok 2026",
                channel = "Prank King Entertainment",
                duration = "24:15",
                views = "2.4M views",
                platform = "YouTube",
                thumbnailUrl = "https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
                originalUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
            ),
            TrendingVideo(
                id = "trending_2",
                title = "New Viral Comedy Short Video 2026 | Top Funny Clips",
                channel = "Fun Bangla Official",
                duration = "08:42",
                views = "1.8M views",
                platform = "Facebook",
                thumbnailUrl = "https://img.youtube.com/vi/L_LUpnjgPso/hqdefault.jpg",
                originalUrl = "https://www.youtube.com/watch?v=L_LUpnjgPso"
            ),
            TrendingVideo(
                id = "trending_3",
                title = "Nature 4K Relaxation Video with Calming Music",
                channel = "Scenic Relaxation",
                duration = "15:30",
                views = "5.1M views",
                platform = "YouTube",
                thumbnailUrl = "https://img.youtube.com/vi/l_0OAnM8XJ8/hqdefault.jpg",
                originalUrl = "https://www.youtube.com/watch?v=l_0OAnM8XJ8"
            ),
            TrendingVideo(
                id = "trending_4",
                title = "Quick & Easy Special Recipe | Delicious Street Food",
                channel = "Tasty Bites",
                duration = "05:10",
                views = "940K views",
                platform = "TikTok",
                thumbnailUrl = "https://img.youtube.com/vi/3i_b7X_oE6g/hqdefault.jpg",
                originalUrl = "https://www.youtube.com/shorts/3i_b7X_oE6g"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = RedPrimary,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "VidMate Downloader",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "অল-ইন-ওয়ান সোশ্যাল মিডিয়া ডাউনলোডার",
                                fontSize = 10.sp,
                                color = Color.LightGray
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.setTab(2) }
                    ) {
                        BadgedBox(
                            badge = {
                                Surface(
                                    shape = CircleShape,
                                    color = RedPrimary,
                                    modifier = Modifier.size(8.dp)
                                ) {}
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = "Downloads",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.setTab(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("হোম", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("tab_home")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.setTab(1) },
                    icon = { Icon(Icons.Default.Language, contentDescription = "Browser") },
                    label = { Text("ব্রাউজার", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("tab_browser")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.setTab(2) },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "Library") },
                    label = { Text("ডাউনলোড", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("tab_downloads")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 3,
                    onClick = { viewModel.setTab(3) },
                    icon = { Icon(Icons.Default.HelpOutline, contentDescription = "Guide") },
                    label = { Text("নির্দেশিকা", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("tab_guide")
                )
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState.selectedTab) {
                0 -> {
                    // Main Home Dashboard Content
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
                    ) {
                        // Top Search Bar (Search video name or paste URL)
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                shape = RoundedCornerShape(20.dp),
                                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkCardBorder, DarkCardBorder))),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "ভিডিও অনুসন্ধান বা লিংক পেস্ট করুন",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )

                                        TextButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clipData = clipboard.primaryClip
                                                if (clipData != null && clipData.itemCount > 0) {
                                                    val pastedText = clipData.getItemAt(0).text?.toString() ?: ""
                                                    if (pastedText.isNotEmpty()) {
                                                        viewModel.onUrlInputChanged(pastedText)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("paste_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentPaste,
                                                contentDescription = "Paste",
                                                tint = RedPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("পেস্ট", color = RedPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    OutlinedTextField(
                                        value = uiState.urlInput,
                                        onValueChange = { viewModel.onUrlInputChanged(it) },
                                        placeholder = {
                                            Text("ভিডিওর নাম বা URL সার্চ করুন...", color = Color.Gray, fontSize = 13.sp)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = RedPrimary
                                            )
                                        },
                                        trailingIcon = {
                                            if (uiState.urlInput.isNotEmpty()) {
                                                IconButton(onClick = { viewModel.clearInput() }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = RedPrimary,
                                            unfocusedBorderColor = DarkCardBorder,
                                            focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                            unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("search_input_field")
                                    )

                                    Button(
                                        onClick = { viewModel.extractVideoInfo() },
                                        enabled = !uiState.isLoadingMetadata && uiState.urlInput.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .testTag("search_button")
                                    ) {
                                        if (uiState.isLoadingMetadata) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("ভিডিও আনা হচ্ছে...", color = Color.White, fontSize = 14.sp)
                                        } else {
                                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("সার্চ বা প্লে করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // Social Platform Round Shortcut Logos (VidMate / SnapTube Style)
                        item {
                            Column {
                                Text(
                                    text = "জনপ্রিয় শর্টকাট (Platform Shortcuts)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    shortcuts.take(4).forEach { shortcut ->
                                        ShortcutLogoItem(shortcut = shortcut) {
                                            viewModel.openInBrowser(shortcut.url)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    shortcuts.drop(4).forEach { shortcut ->
                                        ShortcutLogoItem(shortcut = shortcut) {
                                            viewModel.openInBrowser(shortcut.url)
                                        }
                                    }
                                }
                            }
                        }

                        // Trending Videos Header
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Whatshot,
                                        contentDescription = null,
                                        tint = RedPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ট্রেন্ডিং ভিডিও (Trending Videos)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                }

                                TextButton(onClick = { viewModel.openInBrowser("https://m.youtube.com/feed/trending") }) {
                                    Text("সব দেখুন", color = RedPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Trending Videos List
                        items(trendingVideos) { video ->
                            TrendingVideoCard(
                                video = video,
                                onDownloadClicked = {
                                    viewModel.openInBrowser(video.originalUrl)
                                }
                            )
                        }
                    }
                }
                1 -> BrowserScreen(viewModel = viewModel)
                2 -> LibraryScreen(viewModel = viewModel)
                3 -> GuideScreen()
            }
        }

        // Quality Selector Bottom Sheet Popup
        if (uiState.showQualitySheet && uiState.detectedMetadata != null) {
            QualitySelectorBottomSheet(
                metadata = uiState.detectedMetadata!!,
                onDismiss = { viewModel.closeQualitySelector() },
                onDownloadSelected = { option ->
                    viewModel.startDownload(option)
                }
            )
        }

        // Media Player Dialog overlay when playing a video or audio file
        val playingMedia = uiState.currentPlayingMedia
        if (playingMedia != null) {
            MediaPlayerDialog(
                item = playingMedia,
                onDismiss = { viewModel.dismissMediaPlayer() }
            )
        }
    }
}

@Composable
fun ShortcutLogoItem(
    shortcut: PlatformShortcut,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
            .testTag("shortcut_${shortcut.name.lowercase()}")
    ) {
        Surface(
            shape = CircleShape,
            color = shortcut.color,
            modifier = Modifier.size(54.dp),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = shortcut.name.take(1),
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = shortcut.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.LightGray
        )
    }
}

@Composable
fun TrendingVideoCard(
    video: TrendingVideo,
    onDownloadClicked: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkCardBorder, DarkCardBorder))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Duration Tag
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.8f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = video.duration,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Platform Tag
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = RedPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = video.platform,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${video.channel} • ${video.views}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = onDownloadClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ডাউনলোড", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

