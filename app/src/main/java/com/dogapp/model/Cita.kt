package com.dogapp.model

import com.google.firebase.firestore.Exclude

/**
 * Modelo de datos que representa una cita veterinaria en Cloud Firestore.
 * Todos los campos tienen valores por defecto para permitir la deserialización de Firestore.
 */
data class Cita(
    val id: String = "",
    val turno: Int = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
) {
    @get:Exclude
    val nombrePropietario: String
        get() = propietario
}
