package com.digrec.metalla.di

import org.koin.dsl.module

/** Root Koin module composing all application layer modules. */
val appModule = module { includes(coreModule, domainModule, dataModule, featureModule) }
