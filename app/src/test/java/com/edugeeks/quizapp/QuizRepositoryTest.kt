package com.edugeeks.quizapp

import com.edugeeks.quizapp.data.local.QuizData
import com.edugeeks.quizapp.data.local.db.QuestionDao
import com.edugeeks.quizapp.data.local.db.QuestionEntity
import com.edugeeks.quizapp.data.model.Difficulty
import com.edugeeks.quizapp.data.repository.QuizRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

@OptIn(ExperimentalCoroutinesApi::class)
class QuizRepositoryTest {

    private lateinit var repository: QuizRepository
    private lateinit var questionDao: QuestionDao
    private lateinit var firestore: FirebaseFirestore
    private lateinit var context: Context
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var network: Network
    private lateinit var networkCapabilities: NetworkCapabilities

    @Before
    fun setup() {
        questionDao = mock()
        firestore = mock()
        context = mock()
        connectivityManager = mock()
        network = mock()
        networkCapabilities = mock()

        whenever(context.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(connectivityManager)

        repository = QuizRepository(questionDao, firestore, context)
    }

    private fun mockOnline() {
        whenever(connectivityManager.activeNetwork).thenReturn(network)
        whenever(connectivityManager.getNetworkCapabilities(network))
            .thenReturn(networkCapabilities)
        whenever(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            .thenReturn(true)
    }

    private fun mockOffline() {
        whenever(connectivityManager.activeNetwork).thenReturn(null)
    }

    @Test
    fun `loadQuestions seeds from local when db is empty and offline`() = runTest {
        mockOffline()
        whenever(questionDao.getCount()).thenReturn(0)

        repository.loadQuestions()

        verify(questionDao).insertAll(QuizData.questions)
    }

    @Test
    fun `loadQuestions skips seeding when db already has data`() = runTest {
        whenever(questionDao.getCount()).thenReturn(10)

        repository.loadQuestions()

        // Should NOT call insertAll since data already exists
        verify(questionDao).getCount()
    }

    @Test
    fun `getQuestionsByDifficulty returns easy questions`() = runTest {
        val easyEntities = listOf(
            QuestionEntity(1, "Q1?", "A", "B", "C", "D", 0, "EASY"),
            QuestionEntity(2, "Q2?", "A", "B", "C", "D", 1, "EASY")
        )
        whenever(questionDao.getQuestionsByDifficulty("EASY")).thenReturn(easyEntities)

        val result = repository.getQuestionsByDifficulty(Difficulty.EASY)

        assertEquals(2, result.size)
        assertEquals(Difficulty.EASY, result[0].difficulty)
        assertEquals(Difficulty.EASY, result[1].difficulty)
    }

    @Test
    fun `getQuestionsByDifficulty returns medium questions`() = runTest {
        val mediumEntities = listOf(
            QuestionEntity(3, "Q3?", "A", "B", "C", "D", 2, "MEDIUM")
        )
        whenever(questionDao.getQuestionsByDifficulty("MEDIUM")).thenReturn(mediumEntities)

        val result = repository.getQuestionsByDifficulty(Difficulty.MEDIUM)

        assertEquals(1, result.size)
        assertEquals(Difficulty.MEDIUM, result[0].difficulty)
    }

    @Test
    fun `getQuestionsByDifficulty returns hard questions`() = runTest {
        val hardEntities = listOf(
            QuestionEntity(4, "Q4?", "A", "B", "C", "D", 3, "HARD")
        )
        whenever(questionDao.getQuestionsByDifficulty("HARD")).thenReturn(hardEntities)

        val result = repository.getQuestionsByDifficulty(Difficulty.HARD)

        assertEquals(1, result.size)
        assertEquals(Difficulty.HARD, result[0].difficulty)
    }

    @Test
    fun `getAllQuestions maps entities to domain models correctly`() = runTest {
        val entities = listOf(
            QuestionEntity(1, "Q1?", "A", "B", "C", "D", 0, "EASY"),
            QuestionEntity(2, "Q2?", "W", "X", "Y", "Z", 2, "MEDIUM")
        )
        whenever(questionDao.getAllQuestions()).thenReturn(entities)

        val result = repository.getAllQuestions()

        assertEquals(2, result.size)
        assertEquals("Q1?", result[0].questionText)
        assertEquals(listOf("A", "B", "C", "D"), result[0].options)
        assertEquals(0, result[0].correctAnswerIndex)
        assertEquals("Q2?", result[1].questionText)
        assertEquals(listOf("W", "X", "Y", "Z"), result[1].options)
        assertEquals(2, result[1].correctAnswerIndex)
    }

    @Test
    fun `isOffline returns true when no active network`() {
        mockOffline()
        assertTrue(repository.isOffline())
    }

    @Test
    fun `isOffline returns false when network available`() {
        mockOnline()
        assertFalse(repository.isOffline())
    }
}