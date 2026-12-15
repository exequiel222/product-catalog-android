package dev.exequiel.catalog.feature.catalog.testing

import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product

object ProductSamples {
    val electronics = Category("electronics")
    val jewelery = Category("jewelery")

    val monitor = Product(
        id = 1,
        title = "Samsung Monitor",
        description = "27 inch monitor",
        price = Money(99900),
        category = electronics,
        imageUrl = "https://example.com/monitor.png",
    )
    val ring = Product(
        id = 2,
        title = "Silver Ring",
        description = "925 silver ring",
        price = Money(1099),
        category = jewelery,
        imageUrl = "https://example.com/ring.png",
    )
    val hardDrive = Product(
        id = 3,
        title = "WD External Hard Drive",
        description = "2TB USB 3.0",
        price = Money(6400),
        category = electronics,
        imageUrl = "https://example.com/drive.png",
    )

    val all = listOf(monitor, ring, hardDrive)
}
