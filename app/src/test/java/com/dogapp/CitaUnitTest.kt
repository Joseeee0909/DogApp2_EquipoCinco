package com.dogapp

import com.dogapp.data.model.Cita
import com.dogapp.view.adapters.CitaAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CitaUnitTest {

    @Test
    fun citaModel_initialization_isCorrect() {
        val cita = Cita(
            id = "doc_1",
            turno = 1,
            nombreMascota = "Firulais",
            raza = "Labrador",
            propietario = "Juan Pérez",
            telefono = "3001234567",
            sintoma = "Solo duerme",
            imagenUrl = "https://images.dog.ceo/breeds/labrador/n02099712_1234.jpg"
        )

        assertEquals("doc_1", cita.id)
        assertEquals(1, cita.turno)
        assertEquals("Firulais", cita.nombreMascota)
        assertEquals("Labrador", cita.raza)
        assertEquals("Juan Pérez", cita.propietario)
        assertEquals("3001234567", cita.telefono)
        assertEquals("Solo duerme", cita.sintoma)
        assertEquals("https://images.dog.ceo/breeds/labrador/n02099712_1234.jpg", cita.imagenUrl)
    }

    @Test
    fun citaDiffCallback_areItemsTheSame_returnsTrueForSameId() {
        val diffCallback = CitaAdapter.CitaDiffCallback()
        val cita1 = Cita(id = "abc10", turno = 10, nombreMascota = "Max", raza = "Poodle", propietario = "Ana", telefono = "3001234567", sintoma = "No come")
        val cita2 = Cita(id = "abc10", turno = 10, nombreMascota = "Max Modificado", raza = "Poodle", propietario = "Ana", telefono = "3001234567", sintoma = "No come")

        assertTrue(diffCallback.areItemsTheSame(cita1, cita2))
    }

    @Test
    fun citaDiffCallback_areItemsTheSame_returnsFalseForDifferentId() {
        val diffCallback = CitaAdapter.CitaDiffCallback()
        val cita1 = Cita(id = "abc1", turno = 1, nombreMascota = "Max", raza = "Poodle", propietario = "Ana", telefono = "3001234567", sintoma = "No come")
        val cita2 = Cita(id = "abc2", turno = 2, nombreMascota = "Max", raza = "Poodle", propietario = "Ana", telefono = "3001234567", sintoma = "No come")

        assertFalse(diffCallback.areItemsTheSame(cita1, cita2))
    }
}
