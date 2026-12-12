package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.model.Cita
import com.dogapp.repository.CitaRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la gestión de Citas.
 */
class CitaViewModel : ViewModel() {

    private val repository = CitaRepository(FirebaseFirestore.getInstance())

    private val _allCitas = MutableLiveData<List<Cita>>(emptyList())
    val allCitas: LiveData<List<Cita>> = _allCitas

    private val _selectedCita = MutableLiveData<Cita?>()
    val selectedCita: LiveData<Cita?> = _selectedCita

    private val _operationStatus = MutableLiveData<Boolean?>()
    val operationStatus: LiveData<Boolean?> = _operationStatus

    fun loadCitas() {
        viewModelScope.launch {
            repository.getAllCitas()
                .onSuccess { _allCitas.value = it }
                .onFailure { _operationStatus.value = false }
        }
    }

    fun getCitaById(id: String) {
        viewModelScope.launch {
            repository.getCitaById(id)
                .onSuccess { _selectedCita.value = it }
                .onFailure { _operationStatus.value = false }
        }
    }

    fun insertCita(cita: Cita) {
        viewModelScope.launch {
            repository.insertCita(cita)
                .onSuccess { _operationStatus.value = true }
                .onFailure { _operationStatus.value = false }
        }
    }

    fun updateCita(cita: Cita) {
        viewModelScope.launch {
            repository.updateCita(cita)
                .onSuccess { _operationStatus.value = true }
                .onFailure { _operationStatus.value = false }
        }
    }

    fun deleteCitaById(id: String) {
        viewModelScope.launch {
            repository.deleteCitaById(id)
                .onSuccess { _operationStatus.value = true }
                .onFailure { _operationStatus.value = false }
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = null
    }
}
