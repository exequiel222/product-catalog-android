package dev.exequiel.catalog.feature.catalog.data.remote

import retrofit2.http.GET

/** El listado de https://fakestoreapi.com. Los precios vienen en dólares. */
interface ProductApi {
    @GET("products")
    suspend fun getProducts(): List<ProductDto>

    companion object {
        const val BASE_URL = "https://fakestoreapi.com/"
    }
}
