package dev.exequiel.catalog.feature.catalog.data.mapper

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.data.local.ProductEntity
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

fun ProductDto.toDomain(): ProductModel = ProductModel(
    id = id,
    title = title,
    description = description,
    price = MoneyModel.of(price, CurrencyModel.USD),
    category = CategoryModel(category),
    imageUrl = image,
)

fun ProductEntity.toDomain(): ProductModel = ProductModel(
    id = id,
    title = title,
    description = description,
    price = MoneyModel(priceCents, CurrencyModel.valueOf(currency)),
    category = CategoryModel(category),
    imageUrl = imageUrl,
)

/** [position] es el lugar del producto en el listado que mandó la API. */
fun ProductModel.toEntity(position: Int): ProductEntity = ProductEntity(
    id = id,
    position = position,
    title = title,
    description = description,
    priceCents = price.cents,
    currency = price.currency.name,
    category = category.name,
    imageUrl = imageUrl,
)
