package com.dogapp.data.repository

import com.dogapp.data.model.Cita

/**
 * Repositorio de citas. Se implementará con Cloud Firestore en el siguiente paso.
 */
class CitaRepository {

    suspend fun getAllCitas(): List<Cita> = emptyList()

    suspend fun getCitaById(id: String): Cita? = null

    suspend fun insertCita(cita: Cita) {}

    suspend fun updateCita(cita: Cita) {}

    suspend fun deleteCitaById(id: String) {}
}
