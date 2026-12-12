package com.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application principal requerida por Dagger Hilt.
 */
@HiltAndroidApp
class DogAppApplication : Application()
