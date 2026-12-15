package dev.exequiel.catalog.feature.catalog.domain.model

/** Una categoría del catálogo, identificada por su nombre (así la define la API). */
data class CategoryModel(val name: String) {
    /**
     * La API manda las categorías en minúscula («electronics»); se muestran con
     * mayúscula inicial. Vive en el modelo porque lo usan el catálogo y el detalle.
     */
    val displayName: String get() = name.replaceFirstChar { it.uppercaseChar() }
}
