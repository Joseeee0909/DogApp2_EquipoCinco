package com.dogapp.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.dogapp.R
import com.dogapp.databinding.FragmentDetalleCitaBinding
import com.dogapp.model.Cita
import com.dogapp.viewmodel.CitaViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment para visualizar el detalle de una cita existente (HU 4.0).
 */
@AndroidEntryPoint
class DetalleCitaFragment : Fragment() {

    private var _binding: FragmentDetalleCitaBinding? = null
    private val binding get() = _binding!!

    private val citaViewModel: CitaViewModel by viewModels()
    private var citaId: String = ""
    private var citaActual: Cita? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        citaId = arguments?.getString("citaId", "") ?: ""

        binding.curvedToolbar.setTitle("")
        binding.curvedToolbar.showBackButton {
            findNavController().navigateUp()
        }

        if (citaId.isBlank()) {
            cerrarConMensaje(R.string.msg_cita_no_existe)
            return
        }

        setupListeners()
        observeViewModel()

        citaViewModel.getCitaById(citaId)
    }

    private fun observeViewModel() {
        citaViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarDetalle.isVisible = isLoading
            binding.fabEliminar.isEnabled = !isLoading
            binding.fabEditar.isEnabled = !isLoading
        }

        citaViewModel.selectedCita.observe(viewLifecycleOwner) { cita ->
            if (cita == null) {
                cerrarConMensaje(R.string.msg_cita_no_existe)
            } else {
                citaActual = cita
                mostrarCita(cita)
            }
        }

        // Solo se atiende el fallo de la consulta: el de eliminar llega por operationStatus
        citaViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (error != null && citaActual == null) {
                cerrarConMensaje(R.string.msg_error_cargar_cita)
            }
        }

        citaViewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                true -> {
                    citaViewModel.resetOperationStatus()
                    findNavController().navigate(R.id.action_detalleCitaFragment_to_homeFragment)
                }
                false -> {
                    citaViewModel.resetOperationStatus()
                    Toast.makeText(requireContext(), R.string.msg_error_eliminar, Toast.LENGTH_SHORT).show()
                }
                null -> {}
            }
        }
    }

    private fun mostrarCita(cita: Cita) {
        binding.curvedToolbar.setTitle(cita.nombreMascota)
        binding.tvTurno.text = getString(R.string.label_turno, cita.turno)
        binding.tvRaza.text = cita.raza
        binding.tvSintoma.text = cita.sintoma
        binding.tvPropietario.text = getString(R.string.label_propietario, cita.nombrePropietario)
        binding.tvTelefono.text = getString(R.string.label_telefono, cita.telefono)

        Glide.with(this)
            .load(if (cita.imagenUrl.isEmpty()) R.drawable.perro else cita.imagenUrl)
            .centerCrop()
            .placeholder(R.drawable.perro)
            .error(R.drawable.perro)
            .into(binding.ivMascota)

        binding.grupoContenido.isVisible = true
        binding.fabEliminar.isVisible = true
        binding.fabEditar.isVisible = true
    }

    private fun setupListeners() {
        binding.fabEliminar.setOnClickListener {
            val cita = citaActual ?: return@setOnClickListener
            citaViewModel.deleteCita(cita)
        }

        binding.fabEditar.setOnClickListener {
            if (citaActual == null) return@setOnClickListener
            if (findNavController().currentDestination?.id == R.id.detalleCitaFragment) {
                val bundle = Bundle().apply {
                    putString("citaId", citaId)
                }
                findNavController().navigate(
                    R.id.action_detalleCitaFragment_to_editarCitaFragment,
                    bundle
                )
            }
        }
    }

    private fun cerrarConMensaje(@StringRes mensaje: Int) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
