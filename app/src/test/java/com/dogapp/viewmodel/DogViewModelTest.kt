package com.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class DogViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @Mock
    lateinit var repository: DogRepository

    private lateinit var viewModel: DogViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = DogViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchAllBreeds publica la lista de razas`() = runTest {
        val razas = listOf("akita", "beagle")
        `when`(repository.getBreedsList()).thenReturn(Result.success(razas))

        viewModel.fetchAllBreeds()

        assertEquals(razas, viewModel.breedsList.value)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `fetchAllBreeds publica el error cuando la API falla`() = runTest {
        `when`(repository.getBreedsList()).thenReturn(Result.failure(Exception("Error HTTP 500")))

        viewModel.fetchAllBreeds()

        assertNull(viewModel.breedsList.value)
        assertEquals("Error HTTP 500", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `fetchAllBreeds muestra el loading solo mientras responde la API`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        `when`(repository.getBreedsList()).thenReturn(Result.success(emptyList()))

        viewModel.fetchAllBreeds()
        assertTrue(viewModel.isLoading.value!!)

        advanceUntilIdle()
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `fetchDogImageByBreed publica la imagen de la raza pedida`() = runTest {
        `when`(repository.getRandomImageByBreed("akita")).thenReturn(Result.success(IMAGEN))

        viewModel.fetchDogImageByBreed("akita")

        verify(repository).getRandomImageByBreed("akita")
        assertEquals(IMAGEN, viewModel.imageUrl.value)
    }

    @Test
    fun `fetchDogImageByBreed publica el error cuando la raza no existe`() = runTest {
        `when`(repository.getRandomImageByBreed("gato")).thenReturn(Result.failure(Exception("Raza no encontrada")))

        viewModel.fetchDogImageByBreed("gato")

        assertNull(viewModel.imageUrl.value)
        assertEquals("Raza no encontrada", viewModel.errorMessage.value)
    }

    @Test
    fun `fetchRandomDogImage publica una imagen aleatoria`() = runTest {
        `when`(repository.getRandomDogImage()).thenReturn(Result.success(IMAGEN))

        viewModel.fetchRandomDogImage()

        assertEquals(IMAGEN, viewModel.imageUrl.value)
        assertFalse(viewModel.isLoading.value!!)
    }

    private companion object {
        const val IMAGEN = "https://images.dog.ceo/breeds/akita/foto.jpg"
    }
}
