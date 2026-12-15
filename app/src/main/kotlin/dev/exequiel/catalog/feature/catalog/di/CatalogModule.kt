package dev.exequiel.catalog.feature.catalog.di

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.database.AppDatabase
import dev.exequiel.catalog.feature.catalog.data.ProductRepositoryImpl
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val catalogModule = module {
    single<ProductApi> {
        createRetrofit(baseUrl = ProductApi.BASE_URL, client = get()).create(ProductApi::class.java)
    }
    single { get<AppDatabase>().productDao() }
    singleOf(::ProductRepositoryImpl) { bind<ProductRepository>() }

    factoryOf(::GetProductsUseCase)

    viewModelOf(::CatalogViewModel)
}
