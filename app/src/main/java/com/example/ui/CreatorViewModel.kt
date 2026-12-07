package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.YouTubeAiService
import com.example.data.HindiStyle
import com.example.data.ScriptTone
import com.example.data.ThumbnailStyle
import com.example.data.VideoCategory
import com.example.data.VideoFormat
import com.example.data.VideoPackRepository
import com.example.data.YouTubePack
import com.google.firebase.ai.type.QuotaExceededException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CreatorViewModel"

sealed interface PackGenUiState {
    data object Idle : PackGenUiState
    data class Loading(val statusText: String) : PackGenUiState
    data class Success(val pack: YouTubePack) : PackGenUiState
    data class Error(val message: String) : PackGenUiState
}

sealed interface ThumbnailUiState {
    data object Idle : ThumbnailUiState
    data object Loading : ThumbnailUiState
    data class Success(val bitmap: Bitmap) : ThumbnailUiState
    data class Error(val message: String) : ThumbnailUiState
}

data class CreateFormState(
    val selectedCategory: VideoCategory = VideoCategory.TECH,
    val topic: String = "",
    val selectedFormat: VideoFormat = VideoFormat.MID,
    val selectedHindiStyle: HindiStyle = HindiStyle.HINGLISH,
    val selectedTone: ScriptTone = ScriptTone.ENERGETIC,
    val selectedThumbnailStyle: ThumbnailStyle = ThumbnailStyle.VIRAL_BOLD
)

data class StandaloneThumbnailForm(
    val prompt: String = "",
    val style: ThumbnailStyle = ThumbnailStyle.VIRAL_BOLD,
    val isVertical: Boolean = false
)

class CreatorViewModel(
    private val aiService: YouTubeAiService,
    private val repository: VideoPackRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(CreateFormState())
    val formState: StateFlow<CreateFormState> = _formState.asStateFlow()

    private val _packGenState = MutableStateFlow<PackGenUiState>(PackGenUiState.Idle)
    val packGenState: StateFlow<PackGenUiState> = _packGenState.asStateFlow()

    private val _packThumbnailState = MutableStateFlow<ThumbnailUiState>(ThumbnailUiState.Idle)
    val packThumbnailState: StateFlow<ThumbnailUiState> = _packThumbnailState.asStateFlow()

    private val _standaloneForm = MutableStateFlow(StandaloneThumbnailForm())
    val standaloneForm: StateFlow<StandaloneThumbnailForm> = _standaloneForm.asStateFlow()

    private val _standaloneThumbState = MutableStateFlow<ThumbnailUiState>(ThumbnailUiState.Idle)
    val standaloneThumbState: StateFlow<ThumbnailUiState> = _standaloneThumbState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    val savedPacks: StateFlow<List<YouTubePack>> = repository.savedPacks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleTheme() {
        _isDarkTheme.update { !it }
    }

    fun selectCategory(category: VideoCategory) {
        _formState.update { it.copy(selectedCategory = category) }
    }

    fun updateTopic(topic: String) {
        _formState.update { it.copy(topic = topic) }
    }

    fun selectFormat(format: VideoFormat) {
        _formState.update { it.copy(selectedFormat = format) }
    }

    fun selectHindiStyle(style: HindiStyle) {
        _formState.update { it.copy(selectedHindiStyle = style) }
    }

    fun selectTone(tone: ScriptTone) {
        _formState.update { it.copy(selectedTone = tone) }
    }

    fun selectPackThumbnailStyle(style: ThumbnailStyle) {
        _formState.update { it.copy(selectedThumbnailStyle = style) }
    }

    fun updateStandalonePrompt(prompt: String) {
        _standaloneForm.update { it.copy(prompt = prompt) }
    }

    fun selectStandaloneStyle(style: ThumbnailStyle) {
        _standaloneForm.update { it.copy(style = style) }
    }

    fun setStandaloneVertical(isVertical: Boolean) {
        _standaloneForm.update { it.copy(isVertical = isVertical) }
    }

    fun generateCompletePack(onPackReady: () -> Unit) {
        val current = _formState.value
        val trimmedTopic = current.topic.trim()
        if (trimmedTopic.isBlank()) {
            viewModelScope.launch {
                _snackbarEvents.emit("Kripya apna YouTube video topic likhein.")
            }
            return
        }

        viewModelScope.launch {
            _packGenState.value = PackGenUiState.Loading("AI Studio shuru ho raha hai...")
            _packThumbnailState.value = ThumbnailUiState.Idle
            try {
                val generated = aiService.generateYouTubePack(
                    topic = trimmedTopic,
                    category = current.selectedCategory,
                    format = current.selectedFormat,
                    style = current.selectedHindiStyle,
                    tone = current.selectedTone,
                    onProgressHint = { hint ->
                        _packGenState.value = PackGenUiState.Loading(hint)
                    }
                )
                val savedId = repository.savePack(generated)
                val persistedPack = generated.copy(id = savedId)
                _packGenState.value = PackGenUiState.Success(persistedPack)
                onPackReady()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "YouTube pack generation timed out", e)
                _packGenState.value = PackGenUiState.Error(
                    "Generation timed out. Please check internet connection and retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "YouTube pack quota exceeded", e)
                _packGenState.value = PackGenUiState.Error(
                    "AI quota limit reached right now. Please try again in a moment."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "YouTube pack generation failed", e)
                _packGenState.value = PackGenUiState.Error(
                    e.localizedMessage ?: "Failed to generate YouTube pack."
                )
            }
        }
    }

    fun openSavedPack(pack: YouTubePack) {
        _packGenState.value = PackGenUiState.Success(pack)
        _packThumbnailState.value = ThumbnailUiState.Idle
        if (!pack.thumbnailPath.isNullOrBlank()) {
            viewModelScope.launch {
                val bmp = repository.loadBitmapFromPath(pack.thumbnailPath)
                if (bmp != null) {
                    _packThumbnailState.value = ThumbnailUiState.Success(bmp)
                }
            }
        }
    }

    fun generateThumbnailForActivePack(customPrompt: String? = null) {
        val currentState = _packGenState.value
        val activePack = (currentState as? PackGenUiState.Success)?.pack ?: return
        val promptToUse = customPrompt?.trim().takeIf { !it.isNullOrBlank() }
            ?: activePack.thumbnailPrompt
        val style = _formState.value.selectedThumbnailStyle
        val isVertical = activePack.formatName.equals(VideoFormat.SHORTS.label, ignoreCase = true)

        viewModelScope.launch {
            _packThumbnailState.value = ThumbnailUiState.Loading
            try {
                val bitmap = aiService.generateThumbnailBitmap(
                    visualPrompt = promptToUse,
                    style = style,
                    isVertical = isVertical
                )
                _packThumbnailState.value = ThumbnailUiState.Success(bitmap)
                if (activePack.id > 0L) {
                    val savedPath = repository.saveThumbnailForPack(activePack.id, bitmap)
                    _packGenState.value = PackGenUiState.Success(
                        activePack.copy(thumbnailPath = savedPath)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Pack thumbnail generation timed out", e)
                _packThumbnailState.value = ThumbnailUiState.Error(
                    "Thumbnail generation timed out after 60 seconds. Please retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Pack thumbnail quota exceeded", e)
                _packThumbnailState.value = ThumbnailUiState.Error(
                    "Image generation quota exceeded. Please try again later."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Pack thumbnail generation failed", e)
                _packThumbnailState.value = ThumbnailUiState.Error(
                    e.localizedMessage ?: "Thumbnail generation failed."
                )
            }
        }
    }

    fun generateStandaloneThumbnail() {
        val form = _standaloneForm.value
        val promptText = form.prompt.trim()
        if (promptText.isBlank()) {
            viewModelScope.launch {
                _snackbarEvents.emit("Thumbnail ka idea ya scene likhein.")
            }
            return
        }

        viewModelScope.launch {
            _standaloneThumbState.value = ThumbnailUiState.Loading
            try {
                val bitmap = aiService.generateThumbnailBitmap(
                    visualPrompt = promptText,
                    style = form.style,
                    isVertical = form.isVertical
                )
                _standaloneThumbState.value = ThumbnailUiState.Success(bitmap)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Standalone thumbnail timed out", e)
                _standaloneThumbState.value = ThumbnailUiState.Error(
                    "Thumbnail generation timed out after 60 seconds. Please retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Standalone thumbnail quota exceeded", e)
                _standaloneThumbState.value = ThumbnailUiState.Error(
                    "Image generation quota exceeded. Please try again later."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Standalone thumbnail generation failed", e)
                _standaloneThumbState.value = ThumbnailUiState.Error(
                    e.localizedMessage ?: "Thumbnail generation failed."
                )
            }
        }
    }

    fun saveBitmapToGallery(bitmap: Bitmap, slug: String) {
        viewModelScope.launch {
            val ok = repository.exportThumbnailToGallery(bitmap, slug)
            _snackbarEvents.emit(
                if (ok) "Thumbnail Gallery me save ho gaya!" else "Gallery me save nahi ho paya."
            )
        }
    }

    fun prepareShareUri(bitmap: Bitmap, onReady: (Uri) -> Unit) {
        viewModelScope.launch {
            try {
                val uri = repository.createShareableThumbnailUri(bitmap)
                onReady(uri)
            } catch (e: Exception) {
                Log.e(TAG, "Failed preparing share URI", e)
                _snackbarEvents.emit("Thumbnail share prepare nahi ho paya.")
            }
        }
    }

    fun deleteSavedPack(pack: YouTubePack) {
        viewModelScope.launch {
            repository.deletePack(pack.id, pack.thumbnailPath)
            _snackbarEvents.emit("Pack delete ho gaya")
        }
    }

    fun dismissPackError() {
        if (_packGenState.value is PackGenUiState.Error) {
            _packGenState.value = PackGenUiState.Idle
        }
    }

    fun showToastMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(message)
        }
    }

    companion object {
        fun provideFactory(
            aiService: YouTubeAiService,
            repository: VideoPackRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { CreatorViewModel(aiService, repository) }
        }
    }
}
