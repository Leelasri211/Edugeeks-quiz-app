package com.edugeeks.quizapp.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edugeeks.quizapp.data.model.Difficulty
import com.edugeeks.quizapp.data.model.Question
import com.edugeeks.quizapp.data.repository.QuizRepository
import com.edugeeks.quizapp.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val answeredQuestions: Map<Int, Int> = emptyMap(),
    val timeLeft: Long = Constants.QUIZ_TIME_SECONDS,
    val isQuizFinished: Boolean = false,
    val score: Int = 0,
    val currentDifficulty: Difficulty = Difficulty.EASY,
    val isOffline: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState

    private var timerJob: Job? = null
    private var easyQuestions: List<Question> = emptyList()
    private var mediumQuestions: List<Question> = emptyList()
    private var hardQuestions: List<Question> = emptyList()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                quizRepository.loadQuestions()
                easyQuestions = quizRepository.getQuestionsByDifficulty(Difficulty.EASY).shuffled()
                mediumQuestions = quizRepository.getQuestionsByDifficulty(Difficulty.MEDIUM).shuffled()
                hardQuestions = quizRepository.getQuestionsByDifficulty(Difficulty.HARD).shuffled()

                val isOffline = quizRepository.isOffline()
                _uiState.value = QuizUiState(
                    questions = easyQuestions,
                    currentDifficulty = Difficulty.EASY,
                    isOffline = isOffline,
                    isLoading = false
                )
                startTimer()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load questions: ${e.message}"
                )
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var timeLeft = Constants.QUIZ_TIME_SECONDS
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
                _uiState.value = _uiState.value.copy(timeLeft = timeLeft)
            }
            moveToNext()
        }
    }

    fun selectAnswer(index: Int) {
        val current = _uiState.value
        if (current.selectedAnswerIndex != null) return
        val answered = current.answeredQuestions.toMutableMap()
        answered[current.currentIndex] = index
        _uiState.value = current.copy(
            selectedAnswerIndex = index,
            answeredQuestions = answered
        )
        // Adaptive: evaluate after each answer
        evaluateAdaptiveDifficulty()
    }

    private fun evaluateAdaptiveDifficulty() {
        val current = _uiState.value
        val answeredCount = current.answeredQuestions.size
        if (answeredCount == 0) return

        val correctSoFar = current.answeredQuestions.entries.count { (qIndex, selectedIndex) ->
            current.questions[qIndex].correctAnswerIndex == selectedIndex
        }
        val accuracy = correctSoFar.toFloat() / answeredCount.toFloat()

        val newDifficulty = when {
            accuracy >= 0.7f -> Difficulty.HARD
            accuracy >= 0.4f -> Difficulty.MEDIUM
            else -> Difficulty.EASY
        }

        if (newDifficulty != current.currentDifficulty) {
            val newQuestions = when (newDifficulty) {
                Difficulty.EASY -> easyQuestions
                Difficulty.MEDIUM -> mediumQuestions
                Difficulty.HARD -> hardQuestions
            }
            if (newQuestions.isNotEmpty()) {
                _uiState.value = current.copy(
                    currentDifficulty = newDifficulty
                )
            }
        }
    }

    fun moveToNext() {
        timerJob?.cancel()
        val current = _uiState.value

        // Adaptive: pick next question based on current difficulty
        val nextQuestionPool = when (current.currentDifficulty) {
            Difficulty.EASY -> easyQuestions
            Difficulty.MEDIUM -> mediumQuestions
            Difficulty.HARD -> hardQuestions
        }

        val currentPoolIndex = nextQuestionPool.indexOfFirst {
            it.id == current.questions.getOrNull(current.currentIndex)?.id
        }

        val isLastInPool = currentPoolIndex >= nextQuestionPool.size - 1
        val isLastOverall = current.currentIndex >= current.questions.size - 1

        if (isLastOverall && isLastInPool) {
            finishQuiz()
            return
        }

        if (current.currentIndex >= current.questions.size - 1) {
            // Move to next difficulty pool
            val nextPool = when (current.currentDifficulty) {
                Difficulty.EASY -> mediumQuestions
                Difficulty.MEDIUM -> hardQuestions
                Difficulty.HARD -> {
                    finishQuiz()
                    return
                }
            }
            if (nextPool.isEmpty()) {
                finishQuiz()
                return
            }
            val allQuestions = current.questions + nextPool
            _uiState.value = current.copy(
                questions = allQuestions,
                currentIndex = current.currentIndex + 1,
                selectedAnswerIndex = null,
                timeLeft = Constants.QUIZ_TIME_SECONDS
            )
        } else {
            val nextIndex = current.currentIndex + 1
            val previousAnswer = current.answeredQuestions[nextIndex]
            _uiState.value = current.copy(
                currentIndex = nextIndex,
                selectedAnswerIndex = previousAnswer,
                timeLeft = Constants.QUIZ_TIME_SECONDS
            )
        }
        if (_uiState.value.selectedAnswerIndex == null) startTimer()
    }

    fun moveToPrevious() {
        timerJob?.cancel()
        val current = _uiState.value
        if (current.currentIndex <= 0) return
        val prevIndex = current.currentIndex - 1
        val previousAnswer = current.answeredQuestions[prevIndex]
        _uiState.value = current.copy(
            currentIndex = prevIndex,
            selectedAnswerIndex = previousAnswer,
            timeLeft = Constants.QUIZ_TIME_SECONDS
        )
        if (previousAnswer == null) startTimer()
    }

    private fun finishQuiz() {
        val current = _uiState.value
        var score = 0
        current.answeredQuestions.forEach { (questionIndex, selectedIndex) ->
            if (current.questions[questionIndex].correctAnswerIndex == selectedIndex) {
                score++
            }
        }
        _uiState.value = current.copy(
            isQuizFinished = true,
            score = score
        )
    }

    fun restartQuiz() {
        timerJob?.cancel()
        loadQuestions()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}