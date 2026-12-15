package dev.exequiel.catalog.feature.exchangerate.di

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.database.AppDatabase
import dev.exequiel.catalog.feature.exchangerate.data.ExchangeRateRepositoryImpl
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val exchangeRateModule = module {
    single<ExchangeRateApi> {
        createRetrofit(baseUrl = ExchangeRateApi.BASE_URL, client = get()).create(ExchangeRateApi::class.java)
    }
    single { get<AppDatabase>().exchangeRateDao() }
    singleOf(::ExchangeRateRepositoryImpl) { bind<ExchangeRateRepository>() }
}
