package com.dogapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application principal requerida por Dagger Hilt.
 */
@HiltAndroidApp
class DogAppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Las ventanas tienen fondo blanco fijo: en modo oscuro los textos quedarían claros sobre blanco
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
