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
import com.dogapp.databinding.FragmentEditarCitaBinding
import com.dogapp.model.Cita
import com.dogapp.utils.CitaFormValidator
import com.dogapp.viewmodel.CitaViewModel
import com.dogapp.viewmodel.DogViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditarCitaFragment : Fragment() {

    private var _binding: FragmentEditarCitaBinding? = null
    private val binding get() = _binding!!

    private val citaViewModel: CitaViewModel by viewModels()
    private val dogViewModel: DogViewModel by viewModels()
    private var citaId: String = ""
    private var citaOriginal: Cita? = null
    private var restaurandoEstado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        citaId = arguments?.getString("citaId", "") ?: ""
        restaurandoEstado = savedInstanceState != null

        binding.curvedToolbar.setTitle(getString(R.string.title_editar_cita))
        binding.curvedToolbar.showBackButton {
            findNavController().navigateUp()
        }

        if (citaId.isBlank()) {
            Toast.makeText(requireContext(), R.string.msg_cita_no_existe, Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        setupAutoCompleteRaza()
        setupValidation()
        setupListeners()
        observeViewModel()

        citaViewModel.getCitaById(citaId)
    }

    private fun setupAutoCompleteRaza() {
        dogViewModel.fetchAllBreeds()

        dogViewModel.breedsList.observe(viewLifecycleOwner) { breeds ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, breeds)
            binding.camposCita.actvRaza.setAdapter(adapter)
            binding.camposCita.actvRaza.threshold = 2
        }

        dogViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun precargarDatos(cita: Cita) {
        binding.camposCita.etNombreMascota.setText(cita.nombreMascota)
        binding.camposCita.actvRaza.setText(cita.raza, false)
        binding.camposCita.etNombrePropietario.setText(cita.propietario)
        binding.camposCita.etTelefono.setText(cita.telefono)
        validarFormulario()
    }

    private fun setupValidation() {
        CitaFormValidator.setupValidation(binding.camposCita) { isValid ->
            val isLoading = citaViewModel.isLoading.value == true
            binding.btnEditarCita.isEnabled = !isLoading && citaOriginal != null && isValid
        }
    }

    private fun validarFormulario() {
        val mascota = binding.camposCita.etNombreMascota.text.toString().trim()
        val raza = binding.camposCita.actvRaza.text.toString().trim()
        val propietario = binding.camposCita.etNombrePropietario.text.toString().trim()
        val telefono = binding.camposCita.etTelefono.text.toString().trim()
        val cleanPhone = telefono.filter { it.isDigit() }

        val isLoading = citaViewModel.isLoading.value == true
        val isValid = !isLoading &&
                citaOriginal != null &&
                mascota.isNotEmpty() &&
                raza.isNotEmpty() &&
                propietario.isNotEmpty() &&
                cleanPhone.length in 7..10

        binding.btnEditarCita.isEnabled = isValid
    }

    private fun setupListeners() {
        binding.btnEditarCita.setOnClickListener {
            val original = citaOriginal ?: return@setOnClickListener

            val citaEditada = original.copy(
                nombreMascota = binding.camposCita.etNombreMascota.text.toString().trim(),
                raza = binding.camposCita.actvRaza.text.toString().trim(),
                propietario = binding.camposCita.etNombrePropietario.text.toString().trim(),
                telefono = binding.camposCita.etTelefono.text.toString().trim()
            )

            citaViewModel.updateCitaWithDynamicImage(citaEditada, original.raza)
        }
    }

    private fun observeViewModel() {
        citaViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBarEditar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.camposCita.etNombreMascota.isEnabled = !loading
            binding.camposCita.actvRaza.isEnabled = !loading
            binding.camposCita.etNombrePropietario.isEnabled = !loading
            binding.camposCita.etTelefono.isEnabled = !loading
            validarFormulario()
        }

        citaViewModel.selectedCita.observe(viewLifecycleOwner) { cita ->
            if (cita == null) {
                Toast.makeText(requireContext(), R.string.msg_cita_no_existe, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else if (citaOriginal == null) {
                citaOriginal = cita
                if (restaurandoEstado) validarFormulario() else precargarDatos(cita)
            }
        }

        citaViewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                true -> {
                    citaViewModel.resetOperationStatus()
                    findNavController().navigate(R.id.action_editarCitaFragment_to_homeFragment)
                }
                false -> {
                    citaViewModel.resetOperationStatus()
                    Toast.makeText(requireContext(), R.string.msg_error_editar, Toast.LENGTH_SHORT).show()
                    validarFormulario()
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
