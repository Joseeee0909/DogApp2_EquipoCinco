package com.dogapp.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentLoginBinding
import com.dogapp.utils.applyDogAppTitleFont
import com.dogapp.viewmodel.AuthStatus
import com.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 1.0: ventana de Login y Registro con Firebase Authentication.
 */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val loginViewModel: LoginViewModel by viewModels()

    private val email get() = binding.etEmail.text.toString()
    private val password get() = binding.etPassword.text.toString()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvAppName.applyDogAppTitleFont()
        setupBackButton()
        setupListeners()
        observeViewModel()
    }

    /** Atrás cierra la app y muestra el escritorio; al volver a entrar inicia otra vez en el Splash. */
    private fun setupBackButton() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            requireActivity().finish()
        }
    }

    private fun setupListeners() {
        binding.etEmail.doAfterTextChanged { loginViewModel.onFieldsChanged(email, password) }
        binding.etPassword.doAfterTextChanged { loginViewModel.onFieldsChanged(email, password) }
        binding.btnLogin.setOnClickListener { loginViewModel.login(email, password) }
        binding.tvRegister.setOnClickListener { loginViewModel.register(email, password) }
    }

    private fun observeViewModel() {
        loginViewModel.isFormComplete.observe(viewLifecycleOwner) { isComplete ->
            binding.btnLogin.isEnabled = isComplete
            binding.tvRegister.isEnabled = isComplete
        }

        loginViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingOverlay.isVisible = isLoading
        }

        loginViewModel.authStatus.observe(viewLifecycleOwner) { status ->
            if (status == null) return@observe
            loginViewModel.resetAuthStatus()
            when (status) {
                AuthStatus.SUCCESS ->
                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                AuthStatus.LOGIN_ERROR -> showToast(R.string.msg_login_incorrecto)
                AuthStatus.REGISTER_ERROR -> showToast(R.string.msg_error_registro)
            }
        }
    }

    private fun showToast(@StringRes message: Int) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
