package dev.exequiel.catalog.feature.cart.di

import dev.exequiel.catalog.database.AppDatabase
import dev.exequiel.catalog.feature.cart.data.CartRepositoryImpl
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ClearCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.DeleteCartItemUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartQuantitiesUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.cart.presentation.cart.CartViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val cartModule = module {
    single { get<AppDatabase>().cartDao() }
    singleOf(::CartRepositoryImpl) { bind<CartRepository>() }

    factoryOf(::ObserveCartUseCase)
    factoryOf(::ObserveCartQuantitiesUseCase)
    factoryOf(::AddToCartUseCase)
    factoryOf(::RemoveFromCartUseCase)
    factoryOf(::DeleteCartItemUseCase)
    factoryOf(::ClearCartUseCase)

    viewModelOf(::CartViewModel)
}
