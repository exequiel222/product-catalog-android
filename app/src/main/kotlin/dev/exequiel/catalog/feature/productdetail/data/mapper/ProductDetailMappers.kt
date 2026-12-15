package dev.exequiel.catalog.feature.productdetail.data.mapper

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.productdetail.data.remote.ProductDetailDto
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

fun ProductDetailDto.toDomain(): ProductDetailModel = ProductDetailModel(
    id = id,
    title = title,
    description = description,
    price = MoneyModel.of(price, CurrencyModel.USD),
    category = CategoryModel(category),
    imageUrl = image,
)
