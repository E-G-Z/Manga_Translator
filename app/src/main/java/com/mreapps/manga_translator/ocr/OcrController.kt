package com.mreapps.manga_translator.ocr

import android.graphics.Bitmap
import android.util.Log
import com.mreapps.manga_translator.network.models.OcrResponse
import com.mreapps.manga_translator.overlay.OverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OcrUIState {
    data object Inactive: OcrUIState
    data object Loading: OcrUIState

    data class Success (val res: OcrResponse): OcrUIState
    data class Error (val message: String): OcrUIState
}

class OcrController(
    private val repo: OcrRepo,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow<OcrUIState>(OcrUIState.Inactive)
    val state = _state.asStateFlow()
    fun recognize(img: Bitmap){

        scope.launch {
            _state.value = OcrUIState.Loading
            repo.recognize(img)
                .onSuccess { r ->
                    _state.value = OcrUIState.Success(r)
                }
                .onFailure {
                    _state.value = OcrUIState.Error("Could not process the image")
                }
        }
    }
    fun reset() {
        _state.value = OcrUIState.Inactive
    }

}