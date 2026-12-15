package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.UseCase
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

/** Un producto por su id. */
class GetProductUseCase(
    private val productRepository: ProductRepository,
) : UseCase<Int, Product>() {

    override suspend fun execute(params: Int): Product = productRepository.getProduct(params)
}
