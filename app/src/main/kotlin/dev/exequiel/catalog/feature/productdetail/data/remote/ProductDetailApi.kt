package dev.exequiel.catalog.feature.productdetail.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** El detalle de un producto en https://fakestoreapi.com. El precio viene en dólares. */
interface ProductDetailApi {
    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") productId: Int): ProductDetailDto

    companion object {
        const val BASE_URL = "https://fakestoreapi.com/"
    }
}
