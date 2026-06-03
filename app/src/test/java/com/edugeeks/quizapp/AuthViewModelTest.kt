package com.edugeeks.quizapp

import app.cash.turbine.test
import com.edugeeks.quizapp.data.repository.AuthRepository
import com.edugeeks.quizapp.ui.auth.AuthState
import com.edugeeks.quizapp.ui.auth.AuthViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var viewModel: AuthViewModel
    private lateinit var authRepository: AuthRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock()
        viewModel = AuthViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty email shows error`() = runTest {
        viewModel.authState.test {
            awaitItem() // initial idle state

            viewModel.login("", "password123")
            val errorState = awaitItem()

            assertTrue(errorState is AuthState.Error)
            assertEquals(
                "Email and password cannot be empty",
                (errorState as AuthState.Error).message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login with empty password shows error`() = runTest {
        viewModel.authState.test {
            awaitItem()

            viewModel.login("test@test.com", "")
            val errorState = awaitItem()

            assertTrue(errorState is AuthState.Error)
            assertEquals(
                "Email and password cannot be empty",
                (errorState as AuthState.Error).message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login success transitions to Success state`() = runTest {
        val mockUser: FirebaseUser = mock()
        whenever(authRepository.login("test@test.com", "password123"))
            .thenReturn(Result.success(mockUser))

        viewModel.authState.test {
            awaitItem() // idle

            viewModel.login("test@test.com", "password123")
            awaitItem() // loading
            val result = awaitItem() // success or error

            assertTrue(result is AuthState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login failure transitions to Error state`() = runTest {
        whenever(authRepository.login("test@test.com", "wrongpass"))
            .thenReturn(Result.failure(Exception("Invalid credentials")))

        viewModel.authState.test {
            awaitItem() // idle

            viewModel.login("test@test.com", "wrongpass")
            awaitItem() // loading
            val result = awaitItem()

            assertTrue(result is AuthState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signup with mismatched passwords shows error`() = runTest {
        viewModel.authState.test {
            awaitItem()

            viewModel.signup("test@test.com", "password123", "password456")
            val errorState = awaitItem()

            assertTrue(errorState is AuthState.Error)
            assertEquals(
                "Passwords do not match",
                (errorState as AuthState.Error).message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signup with short password shows error`() = runTest {
        viewModel.authState.test {
            awaitItem()

            viewModel.signup("test@test.com", "123", "123")
            val errorState = awaitItem()

            assertTrue(errorState is AuthState.Error)
            assertEquals(
                "Password must be at least 6 characters",
                (errorState as AuthState.Error).message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetState sets state to Idle`() = runTest {
        viewModel.authState.test {
            awaitItem() // idle

            viewModel.login("", "")
            awaitItem() // error

            viewModel.resetState()
            val resetState = awaitItem()

            assertTrue(resetState is AuthState.Idle)
            cancelAndIgnoreRemainingEvents()
        }
    }
}