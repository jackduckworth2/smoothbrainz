package com.krassoc.smoothbrainz.ui.settingsListenbrainz.impl

import com.krassoc.smoothbrainz.ui.settingsAppearance.impl.SettingsAppearanceViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsListenbrainzModule = module {
    viewModelOf(::SettingsListenbrainzViewModel)
}