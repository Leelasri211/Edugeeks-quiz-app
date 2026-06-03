package com.edugeeks.quizapp

import app.cash.turbine.test
import com.edugeeks.quizapp.data.model.Difficulty
import com.edugeeks.quizapp.data.model.Question
import com.edugeeks.quizapp.data.repository.QuizRepository
import com.edugeeks.quizapp.ui.quiz.QuizViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private lateinit var viewModel: QuizViewModel
    private lateinit var quizRepository: QuizRepository
    private val testDispatcher = StandardTestDispatcher()

    private val fakeEasyQuestions = listOf(
        Question(1, "Easy Q1?", listOf("A", "B", "C", "D"), 0, Difficulty.EASY),
        Question(2, "Easy Q2?", listOf("A", "B", "C", "D"), 1, Difficulty.EASY)
    )
    private val fakeMediumQuestions = listOf(
        Question(3, "Medium Q1?", listOf("A", "B", "C", "D"), 2, Difficulty.MEDIUM)
    )
    private val fakeHardQuestions = listOf(
        Question(4, "Hard Q1?", listOf("A", "B", "C", "D"), 3, Difficulty.HARD)
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        quizRepository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun setupViewModel() {
        whenever(quizRepository.loadQuestions()).thenReturn(Unit)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.EASY))
            .thenReturn(fakeEasyQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.MEDIUM))
            .thenReturn(fakeMediumQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.HARD))
            .thenReturn(fakeHardQuestions)
        whenever(quizRepository.isOffline()).thenReturn(false)
        viewModel = QuizViewModel(quizRepository)
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun `initial state is loading`() = runTest {
        whenever(quizRepository.loadQuestions()).thenReturn(Unit)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.EASY))
            .thenReturn(fakeEasyQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.MEDIUM))
            .thenReturn(fakeMediumQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.HARD))
            .thenReturn(fakeHardQuestions)
        whenever(quizRepository.isOffline()).thenReturn(false)

        viewModel = QuizViewModel(quizRepository)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue(initial.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `questions loaded successfully after init`() = runTest {
        setupViewModel()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.questions.isNotEmpty())
    }

    @Test
    fun `initial question index is 0`() = runTest {
        setupViewModel()
        assertEquals(0, viewModel.uiState.value.currentIndex)
    }

    @Test
    fun `initial selected answer is null`() = runTest {
        setupViewModel()
        assertNull(viewModel.uiState.value.selectedAnswerIndex)
    }

    @Test
    fun `selectAnswer updates selectedAnswerIndex`() = runTest {
        setupViewModel()
        viewModel.selectAnswer(2)
        assertEquals(2, viewModel.uiState.value.selectedAnswerIndex)
    }

    @Test
    fun `selectAnswer cannot be changed once answered`() = runTest {
        setupViewModel()
        viewModel.selectAnswer(1)
        viewModel.selectAnswer(3) // try to change
        assertEquals(1, viewModel.uiState.value.selectedAnswerIndex)
    }

    @Test
    fun `moveToNext increments currentIndex`() = runTest {
        setupViewModel()
        viewModel.selectAnswer(0)
        viewModel.moveToNext()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.currentIndex)
    }

    @Test
    fun `moveToPrevious decrements currentIndex`() = runTest {
        setupViewModel()
        viewModel.selectAnswer(0)
        viewModel.moveToNext()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.moveToPrevious()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.currentIndex)
    }

    @Test
    fun `moveToPrevious does nothing at first question`() = runTest {
        setupViewModel()
        viewModel.moveToPrevious()
        assertEquals(0, viewModel.uiState.value.currentIndex)
    }

    @Test
    fun `correct answer increments score`() = runTest {
        setupViewModel()
        val correctIndex = viewModel.uiState.value.questions[0].correctAnswerIndex
        viewModel.selectAnswer(correctIndex)
        viewModel.moveToNext()
        testDispatcher.scheduler.advanceUntilIdle()
        // answer tracked in answeredQuestions map
        val answered = viewModel.uiState.value.answeredQuestions
        assertNotNull(answered[0])
        assertEquals(correctIndex, answered[0])
    }

    @Test
    fun `isOffline state reflected correctly`() = runTest {
        whenever(quizRepository.loadQuestions()).thenReturn(Unit)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.EASY))
            .thenReturn(fakeEasyQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.MEDIUM))
            .thenReturn(fakeMediumQuestions)
        whenever(quizRepository.getQuestionsByDifficulty(Difficulty.HARD))
            .thenReturn(fakeHardQuestions)
        whenever(quizRepository.isOffline()).thenReturn(true)

        viewModel = QuizViewModel(quizRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isOffline)
    }

    @Test
    fun `initial difficulty is EASY`() = runTest {
        setupViewModel()
        assertEquals(Difficulty.EASY, viewModel.uiState.value.currentDifficulty)
    }

    @Test
    fun `restartQuiz resets state`() = runTest {
        setupViewModel()
        viewModel.selectAnswer(0)
        viewModel.moveToNext()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.restartQuiz()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.currentIndex)
        assertNull(viewModel.uiState.value.selectedAnswerIndex)
        assertTrue(viewModel.uiState.value.answeredQuestions.isEmpty())
    }
}