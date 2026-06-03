package com.edugeeks.quizapp.ui.result

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.hilt.navigation.compose.hiltViewModel
import com.edugeeks.quizapp.ui.ai.AiState
import com.edugeeks.quizapp.ui.ai.GeminiViewModel

@Composable
fun ResultScreen(
    score: Int,
    total: Int,
    onRetakeQuiz: () -> Unit,
    onLogout: () -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    geminiViewModel: GeminiViewModel = hiltViewModel()
) {
    val percentage = if (total > 0) (score.toFloat() / total.toFloat()) else 0f
    val incorrect = total - score

    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) percentage else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "progress"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    val (grade, gradeColor) = when {
        percentage >= 0.8f -> Pair("Excellent! 🎉", Color(0xFF2E7D32))
        percentage >= 0.6f -> Pair("Good Job! 👍", Color(0xFF1565C0))
        percentage >= 0.4f -> Pair("Keep Trying! 💪", Color(0xFFE65100))
        else -> Pair("Need More Practice 📚", Color(0xFFC62828))
    }

    val bgGradient = if (isDarkMode) {
        Brush.verticalGradient(listOf(Color(0xFF0D0D0D), Color(0xFF1A1A2E), Color(0xFF16213E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF3949AB)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgGradient)) {

        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Text(text = if (isDarkMode) "☀️" else "🌙", fontSize = 22.sp)
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Quiz Completed!", fontSize = 28.sp,
                fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                grade, fontSize = 20.sp, color = Color(0xFFBBDEFB),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = gradeColor,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeWidth = 12.dp,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(animatedProgress * 100).toInt()}%",
                        fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White
                    )
                    Text("$score / $total", fontSize = 16.sp, color = Color(0xFFBBDEFB))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E1E2E) else Color.White
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Your Results", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFF90CAF9) else Color(0xFF1A237E),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    ResultRow("Total Questions", total.toString(), Color(0xFF1A237E), isDarkMode)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ResultRow("Correct Answers", score.toString(), Color(0xFF2E7D32), isDarkMode)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ResultRow("Incorrect Answers", incorrect.toString(), Color(0xFFC62828), isDarkMode)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ResultRow("Percentage", "${(percentage * 100).toInt()}%", gradeColor, isDarkMode)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetakeQuiz,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDarkMode) Color(0xFF1565C0) else Color.White
                )
            ) {
                Text(
                    "Retake Quiz",
                    color = if (isDarkMode) Color.White else Color(0xFF1A237E),
                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
            }

            val aiState by geminiViewModel.aiState.collectAsState()

            Spacer(modifier = Modifier.height(12.dp))

// AI Study Tips Button
            Button(
                onClick = {
                    geminiViewModel.getStudyTips(score, total, (percentage * 100).toInt())
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6A1B9A)
                )
            ) {
                Text(
                    text = "🤖 Get AI Study Tips",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

           // AI Response Card
            AnimatedVisibility(visible = aiState !is AiState.Idle) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0xFF2D1B4E) else Color(0xFFF3E5F5)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🤖 AI Study Tips",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF6A1B9A),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        when (aiState) {
                            is AiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF6A1B9A),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Generating tips...",
                                        color = Color(0xFF6A1B9A),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            is AiState.Success -> {
                                Text(
                                    text = (aiState as AiState.Success).message,
                                    fontSize = 14.sp,
                                    color = if (isDarkMode) Color(0xFFE0E0E0) else Color(0xFF212121),
                                    lineHeight = 22.sp
                                )
                            }
                            is AiState.Error -> {
                                Text(
                                    text = (aiState as AiState.Error).message,
                                    fontSize = 14.sp,
                                    color = Color(0xFFC62828)
                                )
                            }
                            else -> {}
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
            ) {
                Text("Logout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        } //co/
    }
}

@Composable
private fun ResultRow(label: String, value: String, color: Color, isDarkMode: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = if (isDarkMode) Color(0xFFAAAAAA) else Color.Gray)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
    }
}