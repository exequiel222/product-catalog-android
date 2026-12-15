package dev.exequiel.catalog.feature.exchangerate.testing

import dev.exequiel.catalog.feature.exchangerate.data.remote.DollarRateDto
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import java.io.IOException

/** La API en memoria. Con [isOffline], cada pedido falla como sin conexión. */
class FakeExchangeRateApi(
    var sellingPrice: Double = 1000.0,
    var isOffline: Boolean = false,
) : ExchangeRateApi {

    override suspend fun getOfficialDollar(): DollarRateDto {
        if (isOffline) throw IOException("sin conexión")
        return DollarRateDto(sellingPrice = sellingPrice)
    }
}
