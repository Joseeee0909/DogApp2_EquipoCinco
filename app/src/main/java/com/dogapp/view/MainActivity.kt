package com.dogapp.view

import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import com.dogapp.R
import com.dogapp.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Actividad principal que aloja el NavHostFragment para la navegación.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupSystemBarsBackground()
    }

    /**
     * Splash y Login se ven a pantalla completa: la zona detrás de las barras del sistema
     * toma el color de fondo de cada ventana, sin franjas que parezcan toolbars.
     */
    private fun setupSystemBarsBackground() {
        val insetsController = WindowCompat.getInsetsController(window, binding.main)
        val lightBarsByDefault = insetsController.isAppearanceLightStatusBars
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        navHost.navController.addOnDestinationChangedListener { _, destination, _ ->
            val darkBackground = when (destination.id) {
                R.id.splashFragment -> R.color.splash_background
                R.id.loginFragment -> R.color.login_background
                else -> null
            }
            binding.main.setBackgroundColor(
                darkBackground?.let { ContextCompat.getColor(this, it) } ?: Color.TRANSPARENT
            )
            insetsController.isAppearanceLightStatusBars = darkBackground == null && lightBarsByDefault
            insetsController.isAppearanceLightNavigationBars = darkBackground == null && lightBarsByDefault
        }
    }
}
