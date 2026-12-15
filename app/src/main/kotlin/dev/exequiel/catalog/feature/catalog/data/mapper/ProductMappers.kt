package dev.exequiel.catalog.feature.catalog.data.mapper

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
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
