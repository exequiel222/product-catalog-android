package dev.exequiel.catalog.database

import android.content.Context
import androidx.room.Room
import org.koin.dsl.module

val databaseModule = module {
    single { Room.databaseBuilder(get<Context>(), AppDatabase::class.java, AppDatabase.NAME).build() }
}
