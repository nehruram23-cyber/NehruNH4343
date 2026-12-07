package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ThumbnailStyle
import com.example.ui.StandaloneThumbnailForm
import com.example.ui.ThumbnailUiState
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.ThumbnailShimmerLoadingCard

private val QuickThumbnailPrompts = listOf(
    "Shocked Indian tech creator holding a glowing futuristic smartphone in a neon dark studio, dramatic lighting",
    "Ancient mysterious Indian temple glowing in golden mist at night with hidden secret doorway, epic documentary look",
    "Stack of Indian rupee notes transforming into rising golden stock chart rocket, clean finance studio",
    "Mouth-watering sizzling paneer tikka masala in copper bowl with dramatic steam and warm restaurant bokeh"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailStudioScreen(
    form: StandaloneThumbnailForm,
    thumbState: ThumbnailUiState,
    onPromptChange: (String) -> Unit,
    onSelectStyle: (ThumbnailStyle) -> Unit,
    onToggleVertical: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onSaveGallery: (Bitmap) -> Unit,
    onShareBitmap: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLoading = thumbState is ThumbnailUiState.Loading
    val aspectLabel = if (form.isVertical) "9:16 Shorts" else "16:9 YouTube"

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                StudioSectionHeader(
                    title = "AI Thumbnail Studio",
                    subtitle = "16:9 YouTube & 9:16 Shorts HD thumbnails generate karein"
                )
            }

            // Aspect Ratio Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !form.isVertical,
                        onClick = { onToggleVertical(false) },
                        label = { Text("16:9 YouTube Video") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("aspect_16_9_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    FilterChip(
                        selected = form.isVertical,
                        onClick = { onToggleVertical(true) },
                        label = { Text("9:16 Shorts Cover") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("aspect_9_16_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Prompt Input
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = form.prompt,
                        onValueChange = onPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("standalone_thumbnail_prompt_input"),
                        label = { Text("Thumbnail Scene / Topic") },
                        placeholder = {
                            Text("Describe what you want to see in your YouTube thumbnail...")
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    )

                    Text(
                        text = "THUMBNAIL ART STYLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThumbnailStyle.entries.forEach { style ->
                            FilterChip(
                                selected = style == form.style,
                                onClick = { onSelectStyle(style) },
                                label = { Text(style.label) },
                                modifier = Modifier.testTag("thumb_style_${style.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Generate Button
            item {
                Button(
                    onClick = onGenerate,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_standalone_thumbnail_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Generate AI Thumbnail",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLoading) "Rendering $aspectLabel..." else "Generate $aspectLabel Thumbnail",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Result Preview Area
            item {
                when (thumbState) {
                    is ThumbnailUiState.Idle -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = "Thumbnail preview placeholder",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "Ready to create your HD Thumbnail",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Apna scene likhein ya neeche diye gaye starter prompts me se koi choose karein.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is ThumbnailUiState.Loading -> {
                        ThumbnailShimmerLoadingCard(
                            aspectRatioLabel = aspectLabel,
                            modifier = Modifier.height(220.dp)
                        )
                    }

                    is ThumbnailUiState.Error -> {
                        ErrorBannerCard(
                            message = thumbState.message,
                            onRetry = onGenerate,
                            retryLabel = "Retry Thumbnail"
                        )
                    }

                    is ThumbnailUiState.Success -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(
                                bitmap = thumbState.bitmap.asImageBitmap(),
                                contentDescription = "Generated YouTube thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(if (form.isVertical) 9f / 16f else 16f / 9f)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { onSaveGallery(thumbState.bitmap) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("standalone_save_gallery_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Save to gallery")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Gallery")
                                }
                                OutlinedButton(
                                    onClick = { onShareBitmap(thumbState.bitmap) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("standalone_share_thumbnail_button"),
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

            // Starter Prompts
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "QUICK THUMBNAIL IDEAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    QuickThumbnailPrompts.forEachIndexed { idx, promptText ->
                        Surface(
                            onClick = { onPromptChange(promptText) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_thumb_prompt_$idx"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = promptText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
