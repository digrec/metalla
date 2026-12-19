package com.digrec.metalla.di

import com.digrec.metalla.core.domain.DefaultDispatcherProvider
import com.digrec.metalla.core.domain.DispatcherProvider
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Koin module providing core infrastructure bindings (e.g., coroutine dispatchers). */
val coreModule = module { singleOf(::DefaultDispatcherProvider) bind DispatcherProvider::class }
