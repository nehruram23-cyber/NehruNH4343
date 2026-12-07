package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.YouTubeAiService
import com.example.ai.configureAppCheck
import com.example.data.VideoPackRepository
import com.example.data.local.AppDatabase
import com.example.ui.CreatorViewModel
import com.example.ui.PackGenUiState
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareImageUri
import com.example.ui.components.sharePlainText
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.PackResultScreen
import com.example.ui.screens.SavedPacksScreen
import com.example.ui.screens.TeleprompterScreen
import com.example.ui.screens.ThumbnailStudioScreen
import com.example.ui.theme.TubeSathiTheme

private enum class MainTab(
    val routeId: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    CREATE("create", "Create", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    THUMBNAIL("thumbnail", "Thumbnail", Icons.Rounded.Image, Icons.Outlined.Image),
    SAVED("saved", "Saved", Icons.Rounded.FolderSpecial, Icons.Outlined.FolderSpecial)
}

private enum class ActiveOverlay {
    NONE,
    PACK_RESULT,
    TELEPROMPTER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (REQUIRED): Configure App Check with launch intent before UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = VideoPackRepository(database.videoPackDao(), applicationContext)
        val aiService = YouTubeAiService()

        setContent {
            val viewModel: CreatorViewModel = viewModel(
                factory = CreatorViewModel.provideFactory(aiService, repository)
            )
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            TubeSathiTheme(darkTheme = isDarkTheme) {
                TubeSathiApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TubeSathiApp(viewModel: CreatorViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val packGenState by viewModel.packGenState.collectAsStateWithLifecycle()
    val packThumbnailState by viewModel.packThumbnailState.collectAsStateWithLifecycle()
    val standaloneForm by viewModel.standaloneForm.collectAsStateWithLifecycle()
    val standaloneThumbState by viewModel.standaloneThumbState.collectAsStateWithLifecycle()
    val savedPacks by viewModel.savedPacks.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.CREATE) }
    var activeOverlay by rememberSaveable { mutableStateOf(ActiveOverlay.NONE) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val activePack = (packGenState as? PackGenUiState.Success)?.pack

    if (activeOverlay == ActiveOverlay.TELEPROMPTER && activePack != null) {
        TeleprompterScreen(
            pack = activePack,
            onBack = { activeOverlay = ActiveOverlay.PACK_RESULT }
        )
        return
    }

    if (activeOverlay == ActiveOverlay.PACK_RESULT && activePack != null) {
        PackResultScreen(
            pack = activePack,
            thumbnailState = packThumbnailState,
            selectedThumbnailStyle = formState.selectedThumbnailStyle,
            onSelectThumbnailStyle = viewModel::selectPackThumbnailStyle,
            onBack = { activeOverlay = ActiveOverlay.NONE },
            onCopyText = { label, text ->
                copyTextToClipboard(context, label, text)
                viewModel.showToastMessage("$label copied!")
            },
            onShareFullPack = { pack ->
                sharePlainText(context, pack.topic, pack.formatCompleteExport())
            },
            onOpenTeleprompter = { activeOverlay = ActiveOverlay.TELEPROMPTER },
            onGenerateThumbnail = { prompt -> viewModel.generateThumbnailForActivePack(prompt) },
            onSaveThumbnailGallery = { bitmap -> viewModel.saveBitmapToGallery(bitmap, activePack.topic) },
            onShareThumbnail = { bitmap ->
                viewModel.prepareShareUri(bitmap) { uri ->
                    shareImageUri(context, uri, activePack.titles.firstOrNull() ?: activePack.topic)
                }
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag("nav_${tab.routeId}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    val badge = if (tab == MainTab.SAVED && savedPacks.isNotEmpty()) {
                                        "${tab.label} (${savedPacks.size})"
                                    } else {
                                        tab.label
                                    }
                                    Text(badge)
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag("nav_rail_${tab.routeId}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                when (currentTab) {
                    MainTab.CREATE -> CreateScreen(
                        formState = formState,
                        packGenState = packGenState,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = viewModel::toggleTheme,
                        onSelectCategory = viewModel::selectCategory,
                        onTopicChange = viewModel::updateTopic,
                        onSelectFormat = viewModel::selectFormat,
                        onSelectHindiStyle = viewModel::selectHindiStyle,
                        onSelectTone = viewModel::selectTone,
                        onGenerateClick = {
                            viewModel.generateCompletePack(
                                onPackReady = { activeOverlay = ActiveOverlay.PACK_RESULT }
                            )
                        },
                        onOpenLastPack = {
                            if (activePack != null) {
                                activeOverlay = ActiveOverlay.PACK_RESULT
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )

                    MainTab.THUMBNAIL -> ThumbnailStudioScreen(
                        form = standaloneForm,
                        thumbState = standaloneThumbState,
                        onPromptChange = viewModel::updateStandalonePrompt,
                        onSelectStyle = viewModel::selectStandaloneStyle,
                        onToggleVertical = viewModel::setStandaloneVertical,
                        onGenerate = viewModel::generateStandaloneThumbnail,
                        onSaveGallery = { bitmap ->
                            viewModel.saveBitmapToGallery(bitmap, standaloneForm.prompt)
                        },
                        onShareBitmap = { bitmap ->
                            viewModel.prepareShareUri(bitmap) { uri ->
                                shareImageUri(context, uri, standaloneForm.prompt)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )

                    MainTab.SAVED -> SavedPacksScreen(
                        packs = savedPacks,
                        onOpenPack = { pack ->
                            viewModel.openSavedPack(pack)
                            activeOverlay = ActiveOverlay.PACK_RESULT
                        },
                        onDeletePack = viewModel::deleteSavedPack,
                        onGoCreate = { currentTab = MainTab.CREATE },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
