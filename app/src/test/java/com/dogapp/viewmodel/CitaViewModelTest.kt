package com.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dogapp.model.Cita
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.DogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @Mock
    lateinit var citaRepository: CitaRepository

    @Mock
    lateinit var dogRepository: DogRepository

    private lateinit var citaViewModel: CitaViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        citaViewModel = CitaViewModel(citaRepository, dogRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadCitas actualiza allCitas cuando el repositorio responde con exito`() = runTest {
        val mockCitas = listOf(
            Cita(id = "1", turno = 1, nombreMascota = "Cory", raza = "pitbull", sintoma = "Fractura extremidad")
        )
        `when`(citaRepository.getAllCitas()).thenReturn(Result.success(mockCitas))

        citaViewModel.loadCitas()

        assertEquals(mockCitas, citaViewModel.allCitas.value)
        verify(citaRepository).getAllCitas()
    }

    @Test
    fun `insertCita actualiza operationStatus a true cuando guarda correctamente`() = runTest {
        val cita = Cita(nombreMascota = "Zeus", raza = "rottweiler", propietario = "Walter", telefono = "3001234567", sintoma = "Solo duerme")
        `when`(citaRepository.insertCita(cita)).thenReturn(Result.success(cita.copy(id = "doc1", turno = 1)))

        citaViewModel.insertCita(cita)

        assertTrue(citaViewModel.operationStatus.value == true)
        verify(citaRepository).insertCita(cita)
    }
}
