package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.UseCase
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

class GetProductsUseCase(
    private val productRepository: ProductRepository,
) : UseCase<Unit, List<Product>>() {

    override suspend fun execute(params: Unit): List<Product> = productRepository.getProducts()
}
