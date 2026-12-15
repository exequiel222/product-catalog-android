package dev.exequiel.catalog.feature.catalog.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** El catálogo de prueba de https://fakestoreapi.com. Los precios vienen en dólares. */
interface ProductApi {
    @GET("products")
    suspend fun getProducts(): List<ProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto

    companion object {
        const val BASE_URL = "https://fakestoreapi.com/"
    }
}
