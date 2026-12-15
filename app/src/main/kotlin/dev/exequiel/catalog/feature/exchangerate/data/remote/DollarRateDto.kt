package dev.exequiel.catalog.feature.exchangerate.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Una cotización del dólar tal como la devuelve la API. */
@Serializable
data class DollarRateDto(
    /** Lo que se paga en pesos para comprar un dólar. */
    @SerialName("venta") val sellingPrice: Double,
)
