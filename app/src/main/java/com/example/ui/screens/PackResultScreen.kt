package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ThumbnailStyle
import com.example.data.VideoFormat
import com.example.data.YouTubePack
import com.example.ui.ThumbnailUiState
import com.example.ui.components.CopyActionButton
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.ThumbnailShimmerLoadingCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackResultScreen(
    pack: YouTubePack,
    thumbnailState: ThumbnailUiState,
    selectedThumbnailStyle: ThumbnailStyle,
    onSelectThumbnailStyle: (ThumbnailStyle) -> Unit,
    onBack: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onShareFullPack: (YouTubePack) -> Unit,
    onOpenTeleprompter: () -> Unit,
    onGenerateThumbnail: (customPrompt: String) -> Unit,
    onSaveThumbnailGallery: (Bitmap) -> Unit,
    onShareThumbnail: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        "Script" to Icons.Rounded.Mic,
        "Titles & Desc" to Icons.Rounded.Description,
        "Tags & SEO" to Icons.Rounded.Tag,
        "Thumbnail" to Icons.Rounded.Image
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = pack.topic,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pack.categoryName} • ${pack.formatName} • ${pack.estimatedDuration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pack_result_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Studio"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenTeleprompter,
                        modifier = Modifier.testTag("top_teleprompter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Open Voice-Over Teleprompter",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { onShareFullPack(pack) },
                        modifier = Modifier.testTag("share_full_pack_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share complete YouTube pack"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, (label, icon) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.testTag("pack_tab_$index"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (selectedTab) {
                    0 -> ScriptTabContent(
                        pack = pack,
                        onCopyScript = { onCopyText("Hindi Script", pack.fullVoiceOverScript) },
                        onOpenTeleprompter = onOpenTeleprompter
                    )
                    1 -> TitlesAndDescTabContent(
                        pack = pack,
                        onCopy = onCopyText
                    )
                    2 -> TagsAndSeoTabContent(
                        pack = pack,
                        onCopy = onCopyText
                    )
                    3 -> PackThumbnailTabContent(
                        pack = pack,
                        thumbnailState = thumbnailState,
                        selectedStyle = selectedThumbnailStyle,
                        onSelectStyle = onSelectThumbnailStyle,
                        onCopyText = onCopyText,
                        onGenerateThumbnail = onGenerateThumbnail,
                        onSaveGallery = onSaveThumbnailGallery,
                        onShareThumbnail = onShareThumbnail
                    )
                }
            }
        }
    }
}

@Composable
private fun ScriptTabContent(
    pack: YouTubePack,
    onCopyScript: () -> Unit,
    onOpenTeleprompter: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenTeleprompter,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("launch_teleprompter_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = "Teleprompter",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Teleprompter")
                }
                CopyActionButton(
                    label = "Copy Script",
                    testTag = "copy_full_script_button",
                    onClick = onCopyScript,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HINDI VOICE-OVER • ${pack.styleName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${pack.totalWordCount} words • ${pack.estimatedDuration}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        items(pack.scriptSections.size) { index ->
            val section = pack.scriptSections[index]
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (section.timestamp.isNotBlank()) {
                            Text(
                                text = section.timestamp,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (section.cue.isNotBlank()) {
                        Text(
                            text = "🎙 Delivery: ${section.cue}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    Text(
                        text = section.narration,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TitlesAndDescTabContent(
    pack: YouTubePack,
    onCopy: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StudioSectionHeader(
                title = "5 Viral CTR Titles",
                subtitle = "YouTube limit: 100 chars • Best CTR: 50–70 chars"
            )
        }

        items(pack.titles.size) { idx ->
            val title = pack.titles[idx]
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${title.length}/100 chars",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (title.length <= 75) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                }
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { onCopy("Title ${idx + 1}", title) },
                        modifier = Modifier.testTag("copy_title_$idx")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy title ${idx + 1}",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            StudioSectionHeader(
                title = "SEO Description",
                subtitle = "Ready to paste in YouTube Studio",
                trailing = {
                    CopyActionButton(
                        label = "Copy",
                        testTag = "copy_description_button",
                        onClick = { onCopy("Description", pack.description) }
                    )
                }
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = pack.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsAndSeoTabContent(
    pack: YouTubePack,
    onCopy: (String, String) -> Unit
) {
    val tagsJoined = pack.tagsCommaSeparated
    val charCount = tagsJoined.length
    val progress = (charCount / 500f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Tags Block
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StudioSectionHeader(
                    title = "YouTube Tags",
                    subtitle = "${pack.tags.size} tags • $charCount / 500 chars",
                    trailing = {
                        CopyActionButton(
                            label = "Copy All",
                            testTag = "copy_all_tags_button",
                            onClick = { onCopy("YouTube Tags", tagsJoined) }
                        )
                    }
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (charCount <= 500) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pack.tags.forEach { tag ->
                        Surface(
                            onClick = { onCopy("Tag", tag) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hashtags Block
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StudioSectionHeader(
                    title = "Trending Hashtags",
                    subtitle = "${pack.hashtags.size} hashtags for Description & Shorts",
                    trailing = {
                        CopyActionButton(
                            label = "Copy All",
                            testTag = "copy_all_hashtags_button",
                            onClick = { onCopy("Hashtags", pack.hashtagsFormatted) }
                        )
                    }
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pack.hashtags.forEach { rawTag ->
                        val formatted = "#${rawTag.trim().removePrefix("#").replace(" ", "")}"
                        Surface(
                            onClick = { onCopy("Hashtag", formatted) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = formatted,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Keywords Block
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StudioSectionHeader(
                    title = "High-Search SEO Keywords",
                    subtitle = "Use in title, first 2 lines of description & spoken script",
                    trailing = {
                        CopyActionButton(
                            label = "Copy All",
                            testTag = "copy_all_keywords_button",
                            onClick = { onCopy("Keywords", pack.keywords.joinToString(", ")) }
                        )
                    }
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pack.keywords.forEachIndexed { i, kw ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${i + 1}. $kw",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onCopy("Keyword", kw) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy keyword",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PackThumbnailTabContent(
    pack: YouTubePack,
    thumbnailState: ThumbnailUiState,
    selectedStyle: ThumbnailStyle,
    onSelectStyle: (ThumbnailStyle) -> Unit,
    onCopyText: (String, String) -> Unit,
    onGenerateThumbnail: (String) -> Unit,
    onSaveGallery: (Bitmap) -> Unit,
    onShareThumbnail: (Bitmap) -> Unit
) {
    var editablePrompt by remember(pack.id, pack.thumbnailPrompt) {
        mutableStateOf(pack.thumbnailPrompt)
    }
    val isVertical = pack.formatName.equals(VideoFormat.SHORTS.label, ignoreCase = true)
    val aspectLabel = if (isVertical) "9:16 Shorts" else "16:9 YouTube"
    val isLoading = thumbnailState is ThumbnailUiState.Loading

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Suggested Viral Thumbnail Overlay Text
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "THUMBNAIL TEXT SUGGESTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pack.thumbnailOverlayText,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { onCopyText("Thumbnail Text", pack.thumbnailOverlayText) },
                        modifier = Modifier.testTag("copy_thumbnail_overlay_text")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy thumbnail text"
                        )
                    }
                }
            }
        }

        // Thumbnail Preview / Generation Area
        item {
            when (thumbnailState) {
                is ThumbnailUiState.Idle -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Generate HD $aspectLabel Thumbnail",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Niche art style select karein aur AI se apna custom thumbnail banwayein.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is ThumbnailUiState.Loading -> {
                    ThumbnailShimmerLoadingCard(
                        aspectRatioLabel = aspectLabel,
                        modifier = Modifier.height(210.dp)
                    )
                }

                is ThumbnailUiState.Error -> {
                    ErrorBannerCard(
                        message = thumbnailState.message,
                        onRetry = { onGenerateThumbnail(editablePrompt) },
                        retryLabel = "Retry Thumbnail"
                    )
                }

                is ThumbnailUiState.Success -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            bitmap = thumbnailState.bitmap.asImageBitmap(),
                            contentDescription = "Generated YouTube video thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (isVertical) 9f / 16f else 16f / 9f)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onSaveGallery(thumbnailState.bitmap) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pack_save_gallery_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = "Save to gallery")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Gallery")
                            }
                            OutlinedButton(
                                onClick = { onShareThumbnail(thumbnailState.bitmap) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pack_share_thumbnail_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share thumbnail")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }

        // Art Style Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "THUMBNAIL STYLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThumbnailStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == selectedStyle,
                            onClick = { onSelectStyle(style) },
                            label = { Text(style.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Editable Visual Prompt + Generate CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = editablePrompt,
                    onValueChange = { editablePrompt = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pack_thumbnail_prompt_input"),
                    label = { Text("Visual Scene Prompt (Editable)") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp)
                )
                Button(
                    onClick = { onGenerateThumbnail(editablePrompt) },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("pack_generate_thumbnail_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (thumbnailState is ThumbnailUiState.Success) {
                            Icons.Rounded.Refresh
                        } else {
                            Icons.Rounded.AutoAwesome
                        },
                        contentDescription = "Generate Thumbnail",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (thumbnailState is ThumbnailUiState.Success) {
                            "Regenerate $aspectLabel Thumbnail"
                        } else {
                            "Generate AI $aspectLabel Thumbnail"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
