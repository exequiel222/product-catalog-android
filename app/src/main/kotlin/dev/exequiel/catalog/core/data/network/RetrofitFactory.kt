package dev.exequiel.catalog.core.data.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Los DTOs declaran sólo los campos que usan: el resto del JSON se ignora. */
val networkJson = Json { ignoreUnknownKeys = true }

/** La misma configuración para la app y para los tests de los repositorios. */
fun createRetrofit(baseUrl: String, client: OkHttpClient = OkHttpClient()): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
        .build()
