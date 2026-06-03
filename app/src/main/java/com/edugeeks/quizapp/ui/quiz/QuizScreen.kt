package com.edugeeks.quizapp.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.edugeeks.quizapp.data.model.Difficulty
import com.edugeeks.quizapp.utils.Constants

import com.edugeeks.quizapp.ui.ai.AiState
import com.edugeeks.quizapp.ui.ai.GeminiViewModel

@Composable
fun QuizScreen(
    onQuizFinished: (score: Int, total: Int) -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
    geminiViewModel: GeminiViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isQuizFinished) {
        if (uiState.isQuizFinished) {
            onQuizFinished(uiState.score, uiState.questions.size)
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(if (isDarkMode) Color(0xFF121212) else Color(0xFF1A237E)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading Questions...", color = Color.White, fontSize = 16.sp)
            }
        }
        return
    }

    if (uiState.questions.isEmpty()) return

    val currentQuestion = uiState.questions[uiState.currentIndex]

    LaunchedEffect(uiState.currentIndex) {
        geminiViewModel.reset()
    }
    val timerProgress = uiState.timeLeft.toFloat() / Constants.QUIZ_TIME_SECONDS.toFloat()
    val timerColor by animateColorAsState(
        targetValue = when {
            timerProgress > 0.5f -> Color(0xFF2E7D32)
            timerProgress > 0.25f -> Color(0xFFE65100)
            else -> Color(0xFFC62828)
        },
        animationSpec = tween(500), label = "timerColor"
    )

    val bgGradient = if (isDarkMode) {
        Brush.verticalGradient(listOf(Color(0xFF0D0D0D), Color(0xFF1A1A2E), Color(0xFF16213E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF3949AB)))
    }

    val difficultyColor = when (uiState.currentDifficulty) {
        Difficulty.EASY -> Color(0xFF2E7D32)
        Difficulty.MEDIUM -> Color(0xFFE65100)
        Difficulty.HARD -> Color(0xFFC62828)
    }

    Box(
        modifier = Modifier.fillMaxSize().background(bgGradient)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Question ${uiState.currentIndex + 1}/${uiState.questions.size}",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp
                    )
                    // Difficulty badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = difficultyColor.copy(alpha = 0.2f),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = uiState.currentDifficulty.name,
                            color = difficultyColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Offline badge
                    if (uiState.isOffline) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE65100).copy(alpha = 0.2f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "📵 Offline",
                                color = Color(0xFFFFCC80),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Theme toggle
                    IconButton(onClick = onToggleTheme) {
                        Text(text = if (isDarkMode) "☀️" else "🌙", fontSize = 18.sp)
                    }

                    // Timer
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { timerProgress },
                            modifier = Modifier.size(52.dp),
                            color = timerColor,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeWidth = 5.dp
                        )
                        Text(
                            text = "${uiState.timeLeft}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = {
                    (uiState.currentIndex + 1).toFloat() / uiState.questions.size.toFloat()
                },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF64B5F6),
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Question card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E1E2E) else Color.White
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentQuestion.questionText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkMode) Color(0xFF90CAF9) else Color(0xFF1A237E),
                        lineHeight = 26.sp
                    )
                }
            }

            val aiState by geminiViewModel.aiState.collectAsState()

// AI Hint button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        geminiViewModel.getHint(
                            currentQuestion.questionText,
                            currentQuestion.options
                        )
                    },
                    enabled = aiState !is AiState.Loading
                ) {
                    if (aiState is AiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "🤖 AI Hint",
                            color = Color(0xFFBBDEFB),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

// Hint card - show when AI responds
            AnimatedVisibility(visible = aiState is AiState.Success) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0xFF2D1B4E) else Color(0xFFF3E5F5)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("🤖 ", fontSize = 16.sp)
                        Column {
                            Text(
                                text = "AI Hint",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF6A1B9A)
                            )
                            Text(
                                text = (aiState as? AiState.Success)?.message ?: "",
                                fontSize = 13.sp,
                                color = if (isDarkMode) Color(0xFFE0E0E0) else Color(0xFF424242),
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            currentQuestion.options.forEachIndexed { index, option ->
                OptionItem(
                    option = option,
                    index = index,
                    selectedIndex = uiState.selectedAnswerIndex,
                    correctIndex = currentQuestion.correctAnswerIndex,
                    isDarkMode = isDarkMode,
                    onSelect = { viewModel.selectAnswer(index) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.moveToPrevious() },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState.currentIndex > 0,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                ) {
                    Text("Previous", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.moveToNext() },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMode) Color(0xFF1565C0) else Color.White
                    )
                ) {
                    Text(
                        text = if (uiState.currentIndex == uiState.questions.size - 1) "Finish" else "Next",
                        color = if (isDarkMode) Color.White else Color(0xFF1A237E),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OptionItem(
    option: String,
    index: Int,
    selectedIndex: Int?,
    correctIndex: Int,
    isDarkMode: Boolean,
    onSelect: () -> Unit
) {
    val isSelected = selectedIndex == index
    val isAnswered = selectedIndex != null
    val isCorrect = index == correctIndex

    val backgroundColor by animateColorAsState(
        targetValue = when {
            !isAnswered -> if (isDarkMode) Color(0xFF1E1E2E) else Color.White
            isCorrect -> if (isDarkMode) Color(0xFF1B5E20) else Color(0xFFE8F5E9)
            isSelected && !isCorrect -> if (isDarkMode) Color(0xFF7F0000) else Color(0xFFFFEBEE)
            else -> if (isDarkMode) Color(0xFF1E1E2E) else Color.White
        },
        animationSpec = tween(300), label = "optionBg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            !isAnswered -> if (isDarkMode) Color(0xFF3D3D3D) else Color(0xFFE0E0E0)
            isCorrect -> Color(0xFF2E7D32)
            isSelected && !isCorrect -> Color(0xFFC62828)
            else -> if (isDarkMode) Color(0xFF3D3D3D) else Color(0xFFE0E0E0)
        },
        animationSpec = tween(300), label = "optionBorder"
    )

    val optionLabels = listOf("A", "B", "C", "D")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = !isAnswered) { onSelect() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        !isAnswered -> if (isDarkMode) Color(0xFF1565C0) else Color(0xFF1A237E)
                        isCorrect -> Color(0xFF2E7D32)
                        isSelected && !isCorrect -> Color(0xFFC62828)
                        else -> if (isDarkMode) Color(0xFF1565C0) else Color(0xFF1A237E)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = optionLabels[index],
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = option,
            fontSize = 15.sp,
            color = if (isDarkMode) Color(0xFFE0E0E0) else Color(0xFF212121),
            modifier = Modifier.weight(1f)
        )

        if (isAnswered && (isSelected || isCorrect)) {
            Text(
                text = if (isCorrect) "✓" else "✗",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
        }
    }
}