package com.edugeeks.quizapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.edugeeks.quizapp.data.local.QuizData
import com.edugeeks.quizapp.data.local.db.QuestionDao
import com.edugeeks.quizapp.data.local.db.QuestionEntity
import com.edugeeks.quizapp.data.model.Difficulty
import com.edugeeks.quizapp.data.model.Question
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepository @Inject constructor(
    private val questionDao: QuestionDao,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun loadQuestions() {
        val count = questionDao.getCount()
        if (count > 0) return // already seeded

        if (isOnline()) {
            try {
                val snapshot = firestore.collection("questions").get().await()
                if (!snapshot.isEmpty) {
                    val entities = snapshot.documents.mapNotNull { doc ->
                        QuestionEntity(
                            id = doc.getLong("id")?.toInt() ?: return@mapNotNull null,
                            questionText = doc.getString("questionText") ?: return@mapNotNull null,
                            option1 = doc.getString("option1") ?: return@mapNotNull null,
                            option2 = doc.getString("option2") ?: return@mapNotNull null,
                            option3 = doc.getString("option3") ?: return@mapNotNull null,
                            option4 = doc.getString("option4") ?: return@mapNotNull null,
                            correctAnswerIndex = doc.getLong("correctAnswerIndex")?.toInt() ?: return@mapNotNull null,
                            difficulty = doc.getString("difficulty") ?: "EASY"
                        )
                    }
                    questionDao.insertAll(entities)
                    return
                }
            } catch (e: Exception) {
                // fallback to local
            }
        }

        // Seed from local QuizData
        questionDao.insertAll(QuizData.questions)
    }

    suspend fun getQuestionsByDifficulty(difficulty: Difficulty): List<Question> {
        return questionDao.getQuestionsByDifficulty(difficulty.name).map { it.toQuestion() }
    }

    suspend fun getAllQuestions(): List<Question> {
        return questionDao.getAllQuestions().map { it.toQuestion() }
    }

    fun isOffline() = !isOnline()

    private fun QuestionEntity.toQuestion() = Question(
        id = id,
        questionText = questionText,
        options = listOf(option1, option2, option3, option4),
        correctAnswerIndex = correctAnswerIndex,
        difficulty = Difficulty.valueOf(difficulty)
    )
}