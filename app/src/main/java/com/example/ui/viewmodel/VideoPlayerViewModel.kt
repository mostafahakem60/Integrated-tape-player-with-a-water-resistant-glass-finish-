package com.example.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val playbackSpeed: Float = 1.0f,
    val isLocked: Boolean = false,
    val isGesturesEnabled: Boolean = true,
    val subtitleFontSize: Float = 18f, // SP
    val subtitleColor: Color = Color.White,
    val subtitleBgColor: Color = Color(0x99000000), // Translucent black
    val volumeLevel: Float = 0.5f, // 0f to 1f
    val brightnessLevel: Float = 0.5f, // 0f to 1f
    val isPiPActive: Boolean = false,
    val audioTracks: List<String> = emptyList(),
    val currentAudioTrack: String = "Default",
    val isVideoFavorite: Boolean = false,
    val isAutoCaptionActive: Boolean = false,
    val liveCaptionText: String = ""
)

class VideoPlayerViewModel(
    private val repository: VideoRepository,
    val settingsManager: com.example.data.local.SettingsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    fun toggleAutoCaption() {
        _uiState.update { it.copy(isAutoCaptionActive = !it.isAutoCaptionActive) }
    }

    fun updateLiveCaption(text: String) {
        _uiState.update { it.copy(liveCaptionText = text) }
    }

    fun updatePlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun toggleScreenLock() {
        _uiState.update { it.copy(isLocked = !it.isLocked) }
    }

    fun toggleGesturesEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isGesturesEnabled = enabled) }
    }

    fun updateSubtitleStyle(fontSize: Float, textColor: Color, bgColor: Color) {
        _uiState.update {
            it.copy(
                subtitleFontSize = fontSize,
                subtitleColor = textColor,
                subtitleBgColor = bgColor
            )
        }
    }

    fun updateVolume(level: Float) {
        _uiState.update { it.copy(volumeLevel = level.coerceIn(0f, 1f)) }
    }

    fun updateBrightness(level: Float) {
        _uiState.update { it.copy(brightnessLevel = level.coerceIn(0f, 1f)) }
    }

    fun updatePiPState(active: Boolean) {
        _uiState.update { it.copy(isPiPActive = active) }
    }

    fun checkIsFavorite(path: String) {
        viewModelScope.launch {
            val fav = repository.isFavorite(path)
            _uiState.update { it.copy(isVideoFavorite = fav) }
        }
    }

    fun toggleFavorite(path: String, title: String) {
        viewModelScope.launch {
            val video = com.example.data.model.LocalVideo(
                id = 0,
                title = title,
                path = path,
                duration = 0,
                size = 0,
                folder = "Player",
                dateAdded = System.currentTimeMillis() / 1000
            )
            repository.toggleFavorite(video)
            _uiState.update { it.copy(isVideoFavorite = !it.isVideoFavorite) }
        }
    }

    fun saveProgress(path: String, position: Long, duration: Long) {
        viewModelScope.launch {
            repository.saveProgress(path, position, duration)
        }
    }

    suspend fun getProgressForVideo(path: String): Long {
        return repository.getProgressForVideo(path)
    }
}
