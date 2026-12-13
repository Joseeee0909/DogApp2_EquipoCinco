package com.dogapp.view.fragments

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withStarted
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentSplashBinding
import com.dogapp.utils.applyDogAppTitleFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * HU 0.1: ventana de bienvenida con ícono animado que se muestra durante
 * 5 segundos y luego navega a Login.
 */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private var startTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Se conserva el inicio para que al rotar la pantalla no se reinicien los 5 segundos
        startTime = savedInstanceState?.getLong(KEY_START_TIME) ?: 0L
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvSplashTitle.applyDogAppTitleFont()

        // Los 5 segundos se cuentan desde que el Splash se dibuja por primera vez
        view.doOnPreDraw {
            if (startTime == 0L) startTime = SystemClock.elapsedRealtime()
            goToLoginWhenTimeEnds()
        }
    }

    private fun goToLoginWhenTimeEnds() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(startTime + SPLASH_DURATION_MS - SystemClock.elapsedRealtime())
            // Si la app está en segundo plano, espera a que vuelva a ser visible para navegar
            viewLifecycleOwner.withStarted {
                findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_START_TIME, startTime)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val SPLASH_DURATION_MS = 5_000L
        const val KEY_START_TIME = "startTime"
    }
}
