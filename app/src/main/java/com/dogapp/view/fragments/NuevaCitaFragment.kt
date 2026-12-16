package com.dogapp.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentNuevaCitaBinding
import com.dogapp.utils.CitaFormValidator
import com.dogapp.viewmodel.CitaViewModel
import com.dogapp.viewmodel.DogViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment para el registro de una nueva cita veterinaria.
 */
@AndroidEntryPoint
class NuevaCitaFragment : Fragment() {

    private var _binding: FragmentNuevaCitaBinding? = null
    private val binding get() = _binding!!

    private val citaViewModel: CitaViewModel by viewModels()
    private val dogViewModel: DogViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNuevaCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.curvedToolbar.setTitle("Nueva Cita")
        binding.curvedToolbar.showBackButton {
            findNavController().popBackStack()
        }

        setupSpinnersAndAutoComplete()
        setupValidation()
        setupListeners()
        observeViewModel()
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        // Al rotar, restaurar el texto filtra la lista de síntomas; se quita el filtro para ver todas las opciones
        (binding.spinnerSintomas.adapter as ArrayAdapter<*>).filter.filter(null)
    }

    private fun setupSpinnersAndAutoComplete() {
        dogViewModel.fetchAllBreeds()

        dogViewModel.breedsList.observe(viewLifecycleOwner) { breeds ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, breeds)
            binding.camposCita.actvRaza.setAdapter(adapter)
            binding.camposCita.actvRaza.threshold = 2
        }

        dogViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.camposCita.actvRaza.isEnabled = !loading
        }

        dogViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }

        val sintomasList = resources.getStringArray(R.array.lista_sintomas).toList()
        val sintomasAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, sintomasList)
        binding.spinnerSintomas.setAdapter(sintomasAdapter)
        binding.spinnerSintomas.setText("Síntomas", false)
        binding.spinnerSintomas.setOnClickListener {
            binding.spinnerSintomas.showDropDown()
        }
        binding.spinnerSintomas.setOnFocusChangeListener { _, hasFocus ->
            // Al rotar, el foco se restaura antes de que exista la ventana y abrir la lista cerraría la app
            if (hasFocus && binding.spinnerSintomas.isAttachedToWindow) {
                binding.spinnerSintomas.showDropDown()
            }
        }
    }

    private fun setupValidation() {
        CitaFormValidator.setupValidation(binding.camposCita) { isValid ->
            binding.btnGuardarCita.isEnabled = isValid
        }
    }

    private fun setupListeners() {
        binding.btnGuardarCita.setOnClickListener {
            val sintoma = binding.spinnerSintomas.text.toString().trim()
            if (sintoma.isEmpty() || sintoma == "Síntomas") {
                Toast.makeText(requireContext(), "Selecciona un síntoma", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mascota = binding.camposCita.etNombreMascota.text.toString().trim()
            val raza = binding.camposCita.actvRaza.text.toString().trim()
            val propietario = binding.camposCita.etNombrePropietario.text.toString().trim()
            val telefono = binding.camposCita.etTelefono.text.toString().trim()

            binding.btnGuardarCita.isEnabled = false

            citaViewModel.insertCitaWithDynamicImage(
                nombreMascota = mascota,
                raza = raza,
                nombrePropietario = propietario,
                telefono = telefono,
                sintoma = sintoma
            )
        }
    }

    private fun observeViewModel() {
        citaViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            if (loading) {
                binding.progressBarNuevaCita.visibility = View.VISIBLE
                binding.btnGuardarCita.isEnabled = false
                binding.camposCita.etNombreMascota.isEnabled = false
                binding.camposCita.actvRaza.isEnabled = false
                binding.camposCita.etNombrePropietario.isEnabled = false
                binding.camposCita.etTelefono.isEnabled = false
                binding.spinnerSintomas.isEnabled = false
            } else {
                binding.progressBarNuevaCita.visibility = View.GONE
                binding.camposCita.etNombreMascota.isEnabled = true
                binding.camposCita.actvRaza.isEnabled = true
                binding.camposCita.etNombrePropietario.isEnabled = true
                binding.camposCita.etTelefono.isEnabled = true
                binding.spinnerSintomas.isEnabled = true
                binding.btnGuardarCita.isEnabled = CitaFormValidator.isFormValid(binding.camposCita)
            }
        }

        citaViewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                true -> {
                    citaViewModel.resetOperationStatus()
                    try {
                        findNavController().popBackStack()
                    } catch (e: Exception) {
                        findNavController().navigateUp()
                    }
                }
                false -> {
                    citaViewModel.resetOperationStatus()
                    val errorMsg = citaViewModel.errorMessage.value ?: "Error al guardar la cita. Inténtalo de nuevo."
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                    binding.btnGuardarCita.isEnabled = CitaFormValidator.isFormValid(binding.camposCita)
                }
                null -> {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
