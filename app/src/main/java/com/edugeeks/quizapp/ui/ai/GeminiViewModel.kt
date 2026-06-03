package com.edugeeks.quizapp.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edugeeks.quizapp.data.remote.GeminiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AiState {
    object Idle : AiState()
    object Loading : AiState()
    data class Success(val message: String) : AiState()
    data class Error(val message: String) : AiState()
}

@HiltViewModel
class GeminiViewModel @Inject constructor(
    private val geminiService: GeminiService
) : ViewModel() {

    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState

    fun getStudyTips(score: Int, total: Int, percentage: Int) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading
            val result = geminiService.getStudyTips(score, total, percentage)
            _aiState.value = if (result.isSuccess) {
                AiState.Success(result.getOrNull() ?: "No tips available")
            } else {
                AiState.Error("Failed to get AI tips. Check your internet connection.")
            }
        }
    }

    fun getHint(questionText: String, options: List<String>) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading

            val result = geminiService.getHint(questionText, options)

            if (result.isSuccess) {
                android.util.Log.d("GEMINI", result.getOrNull() ?: "")
                _aiState.value = AiState.Success(result.getOrNull() ?: "")
            } else {
                android.util.Log.e(
                    "GEMINI",
                    result.exceptionOrNull()?.message ?: "Unknown Error"
                )

                _aiState.value = AiState.Error(
                    result.exceptionOrNull()?.message ?: "Error"
                )
            }
        }
    }

    fun reset() {
        _aiState.value = AiState.Idle
    }
}