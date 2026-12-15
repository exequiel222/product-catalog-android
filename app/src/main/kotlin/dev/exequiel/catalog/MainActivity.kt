package dev.exequiel.catalog

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.navigation.AppNavHost

/**
 * AppCompatActivity y no ComponentActivity: AppCompat es el que aplica el idioma
 * y el modo claro u oscuro elegidos en el menú.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatalogTheme {
                AppNavHost()
            }
        }
    }
}
