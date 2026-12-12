package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.model.Cita
import com.dogapp.repository.CitaRepository
import com.dogapp.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel encargado de la gestión de Citas.
 * Recibe CitaRepository y DogRepository por constructor mediante Dagger Hilt para facilitar pruebas unitarias con Mockito.
 */
@HiltViewModel
class CitaViewModel @Inject constructor(
    private val repository: CitaRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    private val _allCitas = MutableLiveData<List<Cita>>(emptyList())
    val allCitas: LiveData<List<Cita>> = _allCitas

    private val _selectedCita = MutableLiveData<Cita?>()
    val selectedCita: LiveData<Cita?> = _selectedCita

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _operationStatus = MutableLiveData<Boolean?>()
    val operationStatus: LiveData<Boolean?> = _operationStatus

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadCitas() {
        _isLoading.value = true
        viewModelScope.launch {
            repository.getAllCitas()
                .onSuccess {
                    _allCitas.value = it
                    _errorMessage.value = null
                }
                .onFailure {
                    _errorMessage.value = it.localizedMessage ?: "Error al cargar citas"
                }
            _isLoading.value = false
        }
    }

    fun getCitaById(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.getCitaById(id)
                .onSuccess {
                    _selectedCita.value = it
                    _errorMessage.value = null
                }
                .onFailure {
                    _errorMessage.value = it.localizedMessage ?: "Error al obtener la cita"
                }
            _isLoading.value = false
        }
    }

    fun insertCitaWithDynamicImage(
        nombreMascota: String,
        raza: String,
        nombrePropietario: String,
        telefono: String,
        sintoma: String
    ) {
        _isLoading.value = true
        viewModelScope.launch {
            val imageUrl = dogRepository.getRandomImageByBreed(raza)
                .getOrElse { dogRepository.getRandomDogImage().getOrDefault("") }

            val nuevaCita = Cita(
                nombreMascota = nombreMascota,
                raza = raza,
                propietario = nombrePropietario,
                telefono = telefono,
                sintoma = sintoma,
                imagenUrl = imageUrl
            )
            repository.insertCita(nuevaCita)
                .onSuccess {
                    _operationStatus.value = true
                    _errorMessage.value = null
                }
                .onFailure {
                    _operationStatus.value = false
                    _errorMessage.value = it.localizedMessage ?: "Error al guardar la cita"
                }
            _isLoading.value = false
        }
    }

    fun insertCita(cita: Cita) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.insertCita(cita)
                .onSuccess {
                    _operationStatus.value = true
                    _errorMessage.value = null
                }
                .onFailure {
                    _operationStatus.value = false
                    _errorMessage.value = it.localizedMessage ?: "Error al guardar la cita"
                }
            _isLoading.value = false
        }
    }

    fun updateCita(cita: Cita) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.updateCita(cita)
                .onSuccess {
                    _operationStatus.value = true
                    _errorMessage.value = null
                }
                .onFailure {
                    _operationStatus.value = false
                    _errorMessage.value = it.localizedMessage ?: "Error al actualizar la cita"
                }
            _isLoading.value = false
        }
    }

    fun updateCitaWithDynamicImage(cita: Cita, razaAnterior: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val nuevaImagen = if (!cita.raza.equals(razaAnterior, ignoreCase = true)) {
                dogRepository.getRandomImageByBreed(cita.raza).getOrDefault(cita.imagenUrl)
            } else {
                cita.imagenUrl
            }

            repository.updateCita(cita.copy(imagenUrl = nuevaImagen))
                .onSuccess {
                    _operationStatus.value = true
                    _errorMessage.value = null
                }
                .onFailure {
                    _operationStatus.value = false
                    _errorMessage.value = it.localizedMessage ?: "Error al actualizar la cita"
                }
            _isLoading.value = false
        }
    }

    fun deleteCita(cita: Cita) {
        deleteCitaById(cita.id)
    }

    fun deleteCitaById(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.deleteCitaById(id)
                .onSuccess {
                    _operationStatus.value = true
                    _errorMessage.value = null
                }
                .onFailure {
                    _operationStatus.value = false
                    _errorMessage.value = it.localizedMessage ?: "Error al eliminar la cita"
                }
            _isLoading.value = false
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = null
    }
}
