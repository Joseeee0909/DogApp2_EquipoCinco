package com.dogapp.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dogapp.R
import com.dogapp.databinding.FragmentHomeBinding
import com.dogapp.view.adapters.CitaAdapter
import com.dogapp.viewmodel.CitaViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment principal que muestra la lista de citas registradas desde Firestore.
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val citaViewModel: CitaViewModel by viewModels()
    private lateinit var citaAdapter: CitaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.curvedToolbar.configureAsHomeHeader()
        binding.curvedToolbar.setTitle("Administrador\n   de Citas")
        binding.curvedToolbar.hideBackButton()

        setupRecyclerView()
        setupBackNavigation()
        setupListeners()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        citaViewModel.loadCitas()
    }

    private fun setupBackNavigation() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().moveTaskToBack(true)
                }
            }
        )
    }

    private fun setupListeners() {
        binding.fabAddCita.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_nuevaCitaFragment)
        }
    }

    private fun observeViewModel() {
        citaViewModel.isLoading.observe(viewLifecycleOwner) {
            actualizarVistaEstado()
        }

        citaViewModel.allCitas.observe(viewLifecycleOwner) { citas ->
            val lista = citas ?: emptyList()
            citaAdapter.submitList(lista)
            actualizarVistaEstado()
        }

        citaViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun actualizarVistaEstado() {
        val isLoading = citaViewModel.isLoading.value == true
        val lista = citaViewModel.allCitas.value ?: emptyList()

        binding.progressBarHome.visibility = if (isLoading) View.VISIBLE else View.GONE

        when {
            isLoading -> {
                binding.rvCitas.visibility = View.GONE
                binding.tvEmptyState.visibility = View.GONE
            }
            lista.isEmpty() -> {
                binding.rvCitas.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
            }
            else -> {
                binding.rvCitas.visibility = View.VISIBLE
                binding.tvEmptyState.visibility = View.GONE
            }
        }
    }

    private fun setupRecyclerView() {
        citaAdapter = CitaAdapter { cita ->
            if (findNavController().currentDestination?.id == R.id.homeFragment) {
                val bundle = Bundle().apply {
                    putString("citaId", cita.id)
                }
                findNavController().navigate(
                    R.id.action_homeFragment_to_detalleCitaFragment,
                    bundle
                )
            }
        }
        binding.rvCitas.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = citaAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}