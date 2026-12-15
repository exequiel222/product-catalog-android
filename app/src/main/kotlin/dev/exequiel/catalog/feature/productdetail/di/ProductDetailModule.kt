package dev.exequiel.catalog.feature.productdetail.di

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.database.AppDatabase
import dev.exequiel.catalog.feature.productdetail.data.ProductDetailRepositoryImpl
import dev.exequiel.catalog.feature.productdetail.data.remote.ProductDetailApi
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository
import dev.exequiel.catalog.feature.productdetail.domain.usecase.GetProductDetailUseCase
import dev.exequiel.catalog.feature.productdetail.navigation.ProductDetailDestination
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val productDetailModule = module {
    single<ProductDetailApi> {
        createRetrofit(baseUrl = ProductDetailApi.BASE_URL, client = get()).create(ProductDetailApi::class.java)
    }
    single { get<AppDatabase>().productDetailDao() }
    singleOf(::ProductDetailRepositoryImpl) { bind<ProductDetailRepository>() }

    factoryOf(::GetProductDetailUseCase)

    viewModel {
        ProductDetailViewModel(
            productId = get<SavedStateHandle>().toRoute<ProductDetailDestination>().productId,
            getProductDetail = get(),
            observeCartQuantities = get(),
            addToCart = get(),
            removeFromCart = get(),
        )
    }
}
