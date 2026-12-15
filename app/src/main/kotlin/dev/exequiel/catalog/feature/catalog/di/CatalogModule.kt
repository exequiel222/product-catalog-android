package dev.exequiel.catalog.feature.catalog.di

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.feature.catalog.data.ProductRepositoryImpl
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductUseCase
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import dev.exequiel.catalog.feature.catalog.navigation.ProductDetailDestination
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogViewModel
import dev.exequiel.catalog.feature.catalog.presentation.productdetail.ProductDetailViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val catalogModule = module {
    single<ProductApi> {
        createRetrofit(baseUrl = ProductApi.BASE_URL, client = get()).create(ProductApi::class.java)
    }
    singleOf(::ProductRepositoryImpl) { bind<ProductRepository>() }

    factoryOf(::GetProductsUseCase)
    factoryOf(::GetProductUseCase)

    viewModelOf(::CatalogViewModel)
    viewModel {
        ProductDetailViewModel(
            productId = get<SavedStateHandle>().toRoute<ProductDetailDestination>().productId,
            getProduct = get(),
        )
    }
}
