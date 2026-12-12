package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.data.model.Cita
import com.dogapp.data.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la gestión de Citas.
 */
class CitaViewModel : ViewModel() {

    private val repository = CitaRepository()

    private val _allCitas = MutableLiveData<List<Cita>>(emptyList())
    val allCitas: LiveData<List<Cita>> = _allCitas

    private val _selectedCita = MutableLiveData<Cita?>()
    val selectedCita: LiveData<Cita?> = _selectedCita

    private val _operationStatus = MutableLiveData<Boolean?>()
    val operationStatus: LiveData<Boolean?> = _operationStatus

    fun loadCitas() {
        viewModelScope.launch(Dispatchers.IO) {
            _allCitas.postValue(repository.getAllCitas())
        }
    }

    fun getCitaById(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _selectedCita.postValue(repository.getCitaById(id))
        }
    }

    fun insertCita(cita: Cita) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.insertCita(cita)
                _operationStatus.postValue(true)
            } catch (e: Exception) {
                _operationStatus.postValue(false)
            }
        }
    }

    fun updateCita(cita: Cita) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updateCita(cita)
                _operationStatus.postValue(true)
            } catch (e: Exception) {
                _operationStatus.postValue(false)
            }
        }
    }

    fun deleteCitaById(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteCitaById(id)
                _operationStatus.postValue(true)
            } catch (e: Exception) {
                _operationStatus.postValue(false)
            }
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = null
    }
}
