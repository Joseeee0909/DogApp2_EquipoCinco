package com.dogapp.utils

import androidx.core.widget.doAfterTextChanged
import com.dogapp.databinding.LayoutCamposCitaBinding

/**
 * Validador reutilizable para el formulario de citas (compartido entre NuevaCitaFragment y EditarCitaFragment).
 * Valida que los 4 campos estén completos y que el teléfono sea numérico válido (7 a 10 dígitos).
 */
object CitaFormValidator {

    fun setupValidation(
        camposBinding: LayoutCamposCitaBinding,
        onValidationChanged: (Boolean) -> Unit
    ) {
        val watcher = {
            val mascota = camposBinding.etNombreMascota.text.toString().trim()
            val raza = camposBinding.actvRaza.text.toString().trim()
            val propietario = camposBinding.etNombrePropietario.text.toString().trim()
            val telefono = camposBinding.etTelefono.text.toString().trim()

            val cleanPhone = telefono.filter { it.isDigit() }
            val isPhoneValid = cleanPhone.length in 7..10

            val isValid = mascota.isNotEmpty() &&
                    raza.isNotEmpty() &&
                    propietario.isNotEmpty() &&
                    isPhoneValid

            onValidationChanged(isValid)
        }

        camposBinding.etNombreMascota.doAfterTextChanged { watcher() }
        camposBinding.actvRaza.doAfterTextChanged { watcher() }
        camposBinding.etNombrePropietario.doAfterTextChanged { watcher() }
        camposBinding.etTelefono.doAfterTextChanged { watcher() }

        watcher()
    }
}
