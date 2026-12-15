package dev.exequiel.catalog.feature.exchangerate.data.remote

import retrofit2.http.GET

/** Cotizaciones públicas del dólar en Argentina (https://dolarapi.com). */
interface ExchangeRateApi {
    @GET("v1/dolares/oficial")
    suspend fun getOfficialDollar(): DollarRateDto

    companion object {
        const val BASE_URL = "https://dolarapi.com/"
    }
}
