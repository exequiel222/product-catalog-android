package dev.exequiel.catalog.feature.catalog.data.mapper

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = Money.of(price, Currency.USD),
    category = Category(category),
    imageUrl = image,
)
