package com.digrec.metalla.di

import androidx.room.Room
import com.digrec.metalla.core.data.local.MetallaDatabase
import com.digrec.metalla.core.data.repository.OfflineFirstPortfolioRepository
import com.digrec.metalla.core.domain.repository.PortfolioRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Koin module providing persistence (Room database, DAOs) and repository implementations. */
val dataModule = module {
    single {
        Room.databaseBuilder(
                androidContext(),
                MetallaDatabase::class.java,
                MetallaDatabase.DATABASE_NAME,
            )
            .build()
    }
    single { get<MetallaDatabase>().productDao() }
    single { get<MetallaDatabase>().supplierDao() }
    single { get<MetallaDatabase>().itemDao() }

    singleOf(::OfflineFirstPortfolioRepository) bind PortfolioRepository::class
}
