package com.dogapp.webservice

import com.dogapp.utils.Constants
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente Retrofit temporal para instanciar el servicio de la API Dog CEO.
 * Será reemplazado por el módulo de Dagger Hilt en el siguiente paso.
 */
object RetrofitClient {

    val dogApiService: DogApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DogApiService::class.java)
    }
}
