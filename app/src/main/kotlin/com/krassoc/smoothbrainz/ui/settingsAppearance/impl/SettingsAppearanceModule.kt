package com.krassoc.smoothbrainz.ui.settingsAppearance.impl

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsAppearanceModule = module {
    viewModelOf(::SettingsAppearanceViewModel)
}