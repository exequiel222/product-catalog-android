package dev.exequiel.catalog.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

@OptIn(KoinExperimentalAPI::class)
class AppModulesTest {

    @Test
    fun `every dependency of the app has a definition`() {
        module { includes(appModules) }.verify(
            // Los pone Android, no un módulo de la app.
            extraTypes = listOf(Context::class, SavedStateHandle::class),
        )
    }
}
