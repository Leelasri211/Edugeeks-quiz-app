package com.edugeeks.quizapp.data.model

data class Question(
    val id: Int,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val difficulty: Difficulty = Difficulty.EASY
)