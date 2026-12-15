package dev.exequiel.catalog.feature.catalog.presentation.ui.component

import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel

/** La API manda las categorías en minúscula («electronics»); se muestran con mayúscula inicial. */
val CategoryModel.displayName: String
    get() = name.replaceFirstChar { it.uppercaseChar() }
