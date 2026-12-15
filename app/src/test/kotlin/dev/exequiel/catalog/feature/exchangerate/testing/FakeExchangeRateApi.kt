package dev.exequiel.catalog.feature.exchangerate.testing

import dev.exequiel.catalog.feature.exchangerate.data.remote.DollarRateDto
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import java.io.IOException
import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * La API en memoria. Con [isOffline], cada pedido falla como sin conexión; con
 * [responseDelay], la respuesta tarda en llegar.
 */
class FakeExchangeRateApi(
    var sellingPrice: Double = 1000.0,
    var isOffline: Boolean = false,
    var responseDelay: Duration = Duration.ZERO,
) : ExchangeRateApi {

    var requestCount = 0
        private set

    override suspend fun getOfficialDollar(): DollarRateDto {
        requestCount++
        delay(responseDelay)
        if (isOffline) throw IOException("sin conexión")
        return DollarRateDto(sellingPrice = sellingPrice)
    }
}
