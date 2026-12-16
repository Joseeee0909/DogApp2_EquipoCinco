package com.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dogapp.model.Cita
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.DogRepository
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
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

    // ---------- HU 2.0 Home ----------

    @Test
    fun `loadCitas publica el error y conserva la lista cuando el repositorio falla`() = runTest {
        `when`(citaRepository.getAllCitas()).thenReturn(Result.failure(Exception("Sin conexión")))

        citaViewModel.loadCitas()

        assertEquals("Sin conexión", citaViewModel.errorMessage.value)
        assertEquals(emptyList<Cita>(), citaViewModel.allCitas.value)
        assertFalse(citaViewModel.isLoading.value!!)
    }

    @Test
    fun `loadCitas muestra el loading solo mientras responde el repositorio`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        `when`(citaRepository.getAllCitas()).thenReturn(Result.success(emptyList()))

        citaViewModel.loadCitas()
        assertTrue(citaViewModel.isLoading.value!!)

        advanceUntilIdle()
        assertFalse(citaViewModel.isLoading.value!!)
    }

    // ---------- HU 3.0 Nueva Cita ----------

    @Test
    fun `insertCita publica operationStatus false cuando el repositorio falla`() = runTest {
        `when`(citaRepository.insertCita(CITA)).thenReturn(Result.failure(Exception("Permiso denegado")))

        citaViewModel.insertCita(CITA)

        assertEquals(false, citaViewModel.operationStatus.value)
        assertEquals("Permiso denegado", citaViewModel.errorMessage.value)
    }

    @Test
    fun `insertCitaWithDynamicImage guarda la cita con la imagen de su raza`() = runTest {
        val citaEsperada = CITA.copy(id = "", turno = 0)
        `when`(dogRepository.getRandomImageByBreed(CITA.raza)).thenReturn(Result.success(CITA.imagenUrl))
        `when`(citaRepository.insertCita(citaEsperada)).thenReturn(Result.success(CITA))

        insertarCitaDePrueba()

        verify(citaRepository).insertCita(citaEsperada)
        assertEquals(true, citaViewModel.operationStatus.value)
        assertFalse(citaViewModel.isLoading.value!!)
    }

    @Test
    fun `insertCitaWithDynamicImage usa una imagen aleatoria si la raza no tiene imagen`() = runTest {
        val citaEsperada = CITA.copy(id = "", turno = 0, imagenUrl = OTRA_IMAGEN)
        `when`(dogRepository.getRandomImageByBreed(CITA.raza)).thenReturn(Result.failure(Exception("404")))
        `when`(dogRepository.getRandomDogImage()).thenReturn(Result.success(OTRA_IMAGEN))
        `when`(citaRepository.insertCita(citaEsperada)).thenReturn(Result.success(CITA))

        insertarCitaDePrueba()

        verify(citaRepository).insertCita(citaEsperada)
        assertEquals(true, citaViewModel.operationStatus.value)
    }

    // ---------- HU 4.0 Detalle ----------

    @Test
    fun `getCitaById publica la cita encontrada`() = runTest {
        `when`(citaRepository.getCitaById(CITA.id)).thenReturn(Result.success(CITA))

        citaViewModel.getCitaById(CITA.id)

        assertEquals(CITA, citaViewModel.selectedCita.value)
        assertNull(citaViewModel.errorMessage.value)
        assertFalse(citaViewModel.isLoading.value!!)
    }

    @Test
    fun `getCitaById publica null cuando la cita ya no existe`() = runTest {
        var citaRecibida: Cita? = CITA
        citaViewModel.selectedCita.observeForever { citaRecibida = it }
        `when`(citaRepository.getCitaById(CITA.id)).thenReturn(Result.success(null))

        citaViewModel.getCitaById(CITA.id)

        assertNull(citaRecibida)
        assertNull(citaViewModel.errorMessage.value)
    }

    @Test
    fun `getCitaById publica el error cuando la consulta falla`() = runTest {
        `when`(citaRepository.getCitaById(CITA.id)).thenReturn(Result.failure(Exception("Sin conexión")))

        citaViewModel.getCitaById(CITA.id)

        assertEquals("Sin conexión", citaViewModel.errorMessage.value)
        assertFalse(citaViewModel.isLoading.value!!)
    }

    @Test
    fun `deleteCita elimina por el ID de la cita y avisa el exito`() = runTest {
        `when`(citaRepository.deleteCitaById(CITA.id)).thenReturn(Result.success(Unit))

        citaViewModel.deleteCita(CITA)

        verify(citaRepository).deleteCitaById(CITA.id)
        assertEquals(true, citaViewModel.operationStatus.value)
        assertFalse(citaViewModel.isLoading.value!!)
    }

    @Test
    fun `deleteCitaById publica operationStatus false cuando el repositorio falla`() = runTest {
        `when`(citaRepository.deleteCitaById(CITA.id)).thenReturn(Result.failure(Exception("Permiso denegado")))

        citaViewModel.deleteCitaById(CITA.id)

        assertEquals(false, citaViewModel.operationStatus.value)
        assertEquals("Permiso denegado", citaViewModel.errorMessage.value)
    }

    // ---------- HU 5.0 Editar ----------

    @Test
    fun `updateCita avisa el exito cuando el repositorio actualiza`() = runTest {
        `when`(citaRepository.updateCita(CITA)).thenReturn(Result.success(Unit))

        citaViewModel.updateCita(CITA)

        verify(citaRepository).updateCita(CITA)
        assertEquals(true, citaViewModel.operationStatus.value)
    }

    @Test
    fun `updateCitaWithDynamicImage cambia la imagen cuando cambia la raza`() = runTest {
        val citaEsperada = CITA.copy(imagenUrl = OTRA_IMAGEN)
        `when`(dogRepository.getRandomImageByBreed(CITA.raza)).thenReturn(Result.success(OTRA_IMAGEN))
        `when`(citaRepository.updateCita(citaEsperada)).thenReturn(Result.success(Unit))

        citaViewModel.updateCitaWithDynamicImage(CITA, razaAnterior = "beagle")

        verify(citaRepository).updateCita(citaEsperada)
        assertEquals(true, citaViewModel.operationStatus.value)
    }

    @Test
    fun `updateCitaWithDynamicImage conserva la imagen cuando la raza es la misma`() = runTest {
        `when`(citaRepository.updateCita(CITA)).thenReturn(Result.success(Unit))

        citaViewModel.updateCitaWithDynamicImage(CITA, razaAnterior = "AKITA")

        verify(citaRepository).updateCita(CITA)
        verifyNoInteractions(dogRepository)
    }

    @Test
    fun `updateCitaWithDynamicImage publica operationStatus false cuando el repositorio falla`() = runTest {
        `when`(citaRepository.updateCita(CITA)).thenReturn(Result.failure(Exception("Permiso denegado")))

        citaViewModel.updateCitaWithDynamicImage(CITA, razaAnterior = CITA.raza)

        assertEquals(false, citaViewModel.operationStatus.value)
        assertEquals("Permiso denegado", citaViewModel.errorMessage.value)
    }

    @Test
    fun `resetOperationStatus limpia el resultado ya atendido`() = runTest {
        `when`(citaRepository.deleteCitaById(CITA.id)).thenReturn(Result.success(Unit))
        citaViewModel.deleteCita(CITA)
        assertNotNull(citaViewModel.operationStatus.value)

        citaViewModel.resetOperationStatus()

        assertNull(citaViewModel.operationStatus.value)
    }

    private fun insertarCitaDePrueba() = citaViewModel.insertCitaWithDynamicImage(
        nombreMascota = CITA.nombreMascota,
        raza = CITA.raza,
        nombrePropietario = CITA.propietario,
        telefono = CITA.telefono,
        sintoma = CITA.sintoma
    )

    private companion object {
        const val OTRA_IMAGEN = "https://images.dog.ceo/breeds/pug/otra.jpg"

        val CITA = Cita(
            id = "doc1",
            turno = 1,
            nombreMascota = "Luna",
            raza = "akita",
            propietario = "Ana",
            telefono = "3001234567",
            sintoma = "No come",
            imagenUrl = "https://images.dog.ceo/breeds/akita/foto.jpg"
        )
    }
}
