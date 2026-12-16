package com.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dogapp.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @Mock
    lateinit var repository: AuthRepository

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LoginViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onFieldsChanged habilita el formulario solo con ambos campos llenos`() {
        viewModel.onFieldsChanged("", "")
        assertFalse(viewModel.isFormComplete.value!!)

        viewModel.onFieldsChanged(EMAIL, "")
        assertFalse(viewModel.isFormComplete.value!!)

        viewModel.onFieldsChanged("   ", PASSWORD)
        assertFalse(viewModel.isFormComplete.value!!)

        viewModel.onFieldsChanged(EMAIL, PASSWORD)
        assertTrue(viewModel.isFormComplete.value!!)
    }

    @Test
    fun `login publica SUCCESS y quita los espacios del email`() = runTest {
        `when`(repository.login(EMAIL, PASSWORD)).thenReturn(Result.success(Unit))

        viewModel.login("  $EMAIL ", PASSWORD)

        verify(repository).login(EMAIL, PASSWORD)
        assertEquals(AuthStatus.SUCCESS, viewModel.authStatus.value)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `login publica LOGIN_ERROR cuando las credenciales no son validas`() = runTest {
        `when`(repository.login(EMAIL, PASSWORD)).thenReturn(Result.failure(Exception("Credenciales inválidas")))

        viewModel.login(EMAIL, PASSWORD)

        assertEquals(AuthStatus.LOGIN_ERROR, viewModel.authStatus.value)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `login ignora un segundo toque mientras Firebase responde`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        `when`(repository.login(EMAIL, PASSWORD)).thenReturn(Result.success(Unit))

        viewModel.login(EMAIL, PASSWORD)
        viewModel.login(EMAIL, PASSWORD)
        assertTrue(viewModel.isLoading.value!!)

        advanceUntilIdle()
        verify(repository, times(1)).login(EMAIL, PASSWORD)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `register publica SUCCESS cuando se crea el usuario`() = runTest {
        `when`(repository.register(EMAIL, PASSWORD)).thenReturn(Result.success(Unit))

        viewModel.register(EMAIL, PASSWORD)

        verify(repository).register(EMAIL, PASSWORD)
        assertEquals(AuthStatus.SUCCESS, viewModel.authStatus.value)
    }

    @Test
    fun `register publica REGISTER_ERROR cuando el email ya existe`() = runTest {
        `when`(repository.register(EMAIL, PASSWORD)).thenReturn(Result.failure(Exception("Email en uso")))

        viewModel.register(EMAIL, PASSWORD)

        assertEquals(AuthStatus.REGISTER_ERROR, viewModel.authStatus.value)
    }

    @Test
    fun `resetAuthStatus limpia el resultado ya atendido`() = runTest {
        `when`(repository.login(EMAIL, PASSWORD)).thenReturn(Result.failure(Exception("Credenciales inválidas")))
        viewModel.login(EMAIL, PASSWORD)
        assertEquals(AuthStatus.LOGIN_ERROR, viewModel.authStatus.value)

        viewModel.resetAuthStatus()

        assertNull(viewModel.authStatus.value)
    }

    private companion object {
        const val EMAIL = "ana@correo.com"
        const val PASSWORD = "123456"
    }
}
