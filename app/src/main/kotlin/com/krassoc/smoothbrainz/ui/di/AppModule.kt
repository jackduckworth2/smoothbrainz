package com.krassoc.smoothbrainz.ui.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

import com.krassoc.smoothbrainz.ui.feature1.impl.feature1Module
import com.krassoc.smoothbrainz.ui.settingsListenbrainz.impl.settingsListenbrainzModule
import com.krassoc.smoothbrainz.ui.MainActivityViewModel
import com.krassoc.smoothbrainz.ui.settingsAppearance.impl.settingsAppearanceModule

val featureModules = module {
    includes(feature1Module, settingsAppearanceModule, settingsListenbrainzModule)
}
val viewModelModules = module {
    viewModelOf(::MainActivityViewModel)
}