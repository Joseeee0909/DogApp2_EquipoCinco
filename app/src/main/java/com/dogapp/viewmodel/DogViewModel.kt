package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel encargado de gestionar los datos obtenidos de la API Dog CEO.
 * Recibe DogRepository por constructor mediante Dagger Hilt.
 */
@HiltViewModel
class DogViewModel @Inject constructor(
    private val repository: DogRepository
) : ViewModel() {

    private val _imageUrl = MutableLiveData<String?>()
    val imageUrl: LiveData<String?> = _imageUrl

    private val _breedsList = MutableLiveData<List<String>>()
    val breedsList: LiveData<List<String>> = _breedsList

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun fetchRandomDogImage() {
        _isLoading.value = true
        viewModelScope.launch {
            repository.getRandomDogImage()
                .onSuccess { url ->
                    _imageUrl.value = url
                    _errorMessage.value = null
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.localizedMessage ?: "Error de red"
                }
            _isLoading.value = false
        }
    }

    fun fetchDogImageByBreed(breed: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.getRandomImageByBreed(breed)
                .onSuccess { url ->
                    _imageUrl.value = url
                    _errorMessage.value = null
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.localizedMessage ?: "Raza no encontrada"
                }
            _isLoading.value = false
        }
    }

    fun fetchAllBreeds() {
        _isLoading.value = true
        viewModelScope.launch {
            repository.getBreedsList()
                .onSuccess { breeds ->
                    _breedsList.value = breeds
                    _errorMessage.value = null
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.localizedMessage ?: "Error al cargar razas"
                }
            _isLoading.value = false
        }
    }
}
