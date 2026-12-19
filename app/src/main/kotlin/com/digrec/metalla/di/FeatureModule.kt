package com.digrec.metalla.di

import com.digrec.metalla.features.dashboard.DashboardViewModel
import com.digrec.metalla.features.home.HomeViewModel
import com.digrec.metalla.features.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin module providing feature ViewModel bindings. */
val featureModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::SettingsViewModel)
}
