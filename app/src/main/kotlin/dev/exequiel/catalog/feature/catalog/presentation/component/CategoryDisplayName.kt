package dev.exequiel.catalog.feature.catalog.presentation.component

import dev.exequiel.catalog.feature.catalog.domain.model.Category

/** La API manda las categorías en minúscula («electronics»); se muestran con mayúscula inicial. */
val Category.displayName: String
    get() = name.replaceFirstChar { it.uppercaseChar() }
