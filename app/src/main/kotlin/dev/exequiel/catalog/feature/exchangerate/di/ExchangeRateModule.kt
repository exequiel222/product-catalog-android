package dev.exequiel.catalog.feature.exchangerate.di

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.database.AppDatabase
import dev.exequiel.catalog.feature.exchangerate.data.ExchangeRateRepositoryImpl
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import dev.exequiel.catalog.feature.exchangerate.domain.usecase.RefreshExchangeRateUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val exchangeRateModule = module {
    single<ExchangeRateApi> {
        createRetrofit(baseUrl = ExchangeRateApi.BASE_URL, client = get()).create(ExchangeRateApi::class.java)
    }
    single { get<AppDatabase>().exchangeRateDao() }
    // A mano y no con singleOf: el reloj tiene valor por defecto y no se inyecta.
    single<ExchangeRateRepository> { ExchangeRateRepositoryImpl(api = get(), dao = get(), appScope = get()) }

    factoryOf(::RefreshExchangeRateUseCase)
}
