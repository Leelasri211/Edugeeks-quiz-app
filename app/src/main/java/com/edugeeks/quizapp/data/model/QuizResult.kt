package com.edugeeks.quizapp.data.model

data class QuizResult(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val percentage: Float
)