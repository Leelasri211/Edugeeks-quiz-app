package com.edugeeks.quizapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.edugeeks.quizapp.ui.auth.AuthViewModel
import com.edugeeks.quizapp.ui.auth.LoginScreen
import com.edugeeks.quizapp.ui.auth.SignupScreen
import com.edugeeks.quizapp.ui.quiz.QuizScreen
import com.edugeeks.quizapp.ui.result.ResultScreen
import com.edugeeks.quizapp.ui.theme.ThemeViewModel

@Composable
fun NavGraph(
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()

    val startDestination = if (authViewModel.isUserLoggedIn)
        Screen.Quiz.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                },
                isDarkMode = isDarkMode,
                onToggleTheme = { themeViewModel.toggleTheme() }
            )
        }

        composable(Screen.Signup.route) {
            SignupScreen(
                onSignupSuccess = {
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                isDarkMode = isDarkMode,
                onToggleTheme = { themeViewModel.toggleTheme() }
            )
        }

        composable(Screen.Quiz.route) {
            QuizScreen(
                onQuizFinished = { score, total ->
                    navController.navigate(Screen.Result.createRoute(score, total)) {
                        popUpTo(Screen.Quiz.route) { inclusive = true }
                    }
                },
                isDarkMode = isDarkMode,
                onToggleTheme = { themeViewModel.toggleTheme() }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            ResultScreen(
                score = score,
                total = total,
                onRetakeQuiz = {
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.Result.route) { inclusive = true }
                    }
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                isDarkMode = isDarkMode,
                onToggleTheme = { themeViewModel.toggleTheme() }
            )
        }
    }
}