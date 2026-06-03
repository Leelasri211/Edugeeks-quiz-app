package com.edugeeks.quizapp.data.local

import com.edugeeks.quizapp.data.local.db.QuestionEntity

object QuizData {

    val questions = listOf(

        // ─── EASY (4 questions) ───────────────────────────────
        QuestionEntity(
            id = 1,
            questionText = "What does OOP stand for?",
            option1 = "Object Oriented Programming",
            option2 = "Open Oriented Processing",
            option3 = "Object Oriented Processing",
            option4 = "Open Oriented Programming",
            correctAnswerIndex = 0,
            difficulty = "EASY"
        ),
        QuestionEntity(
            id = 2,
            questionText = "Which keyword is used to define a class in Kotlin?",
            option1 = "class",
            option2 = "Class",
            option3 = "define",
            option4 = "struct",
            correctAnswerIndex = 0,
            difficulty = "EASY"
        ),
        QuestionEntity(
            id = 3,
            questionText = "What is the default visibility modifier in Kotlin?",
            option1 = "private",
            option2 = "protected",
            option3 = "public",
            option4 = "internal",
            correctAnswerIndex = 2,
            difficulty = "EASY"
        ),
        QuestionEntity(
            id = 4,
            questionText = "Which function is the entry point of a Jetpack Compose UI?",
            option1 = "onCreate()",
            option2 = "setContent()",
            option3 = "onStart()",
            option4 = "composeView()",
            correctAnswerIndex = 1,
            difficulty = "EASY"
        ),

        // ─── MEDIUM (3 questions) ─────────────────────────────
        QuestionEntity(
            id = 5,
            questionText = "What does MVVM stand for?",
            option1 = "Model View ViewModel",
            option2 = "Model Visual ViewModel",
            option3 = "Multiple View ViewModel",
            option4 = "Model View Virtual Machine",
            correctAnswerIndex = 0,
            difficulty = "MEDIUM"
        ),
        QuestionEntity(
            id = 6,
            questionText = "What is StateFlow in Kotlin?",
            option1 = "A coroutine builder",
            option2 = "A hot state-holder observable flow",
            option3 = "A cold stream of data",
            option4 = "A lifecycle observer",
            correctAnswerIndex = 1,
            difficulty = "MEDIUM"
        ),
        QuestionEntity(
            id = 7,
            questionText = "Which Jetpack component manages UI-related data lifecycle-consciously?",
            option1 = "LiveData",
            option2 = "ViewModel",
            option3 = "Repository",
            option4 = "StateFlow",
            correctAnswerIndex = 1,
            difficulty = "MEDIUM"
        ),

        // ─── HARD (3 questions) ───────────────────────────────
        QuestionEntity(
            id = 8,
            questionText = "Which annotation is used to inject dependencies with Hilt?",
            option1 = "@Provides",
            option2 = "@Inject",
            option3 = "@Module",
            option4 = "@Component",
            correctAnswerIndex = 1,
            difficulty = "HARD"
        ),
        QuestionEntity(
            id = 9,
            questionText = "In Clean Architecture, which layer should NOT know about the UI layer?",
            option1 = "Presentation",
            option2 = "Domain",
            option3 = "Data",
            option4 = "Both Domain and Data",
            correctAnswerIndex = 3,
            difficulty = "HARD"
        ),
        QuestionEntity(
            id = 10,
            questionText = "What is the purpose of the 'remember' function in Jetpack Compose?",
            option1 = "To store data in a database",
            option2 = "To cache network responses",
            option3 = "To survive recomposition by storing state",
            option4 = "To remember user preferences",
            correctAnswerIndex = 2,
            difficulty = "HARD"
        )
    )
}