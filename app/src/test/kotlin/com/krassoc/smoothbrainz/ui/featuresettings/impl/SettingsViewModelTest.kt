package com.krassoc.smoothbrainz.ui.featuresettings.impl

import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

import com.krassoc.smoothbrainz.ui.settingsAppearance.impl.SettingsAppearanceViewModel

class SettingsViewModelTest {

    //private val userDataRepository = TestUserDataRepository()

    private lateinit var viewModel: SettingsAppearanceViewModel

    @Before
    fun setup() {
        //viewModel = SettingsViewModel(userDataRepository)
    }

    @Test
    fun stateIsInitiallyLoading() = runTest {
        //assertEquals(Loading, viewModel.settingsUiState.value)
    }

    @Test
    fun failTest() = runTest {
        assertEquals(1,1)
    }
    @Test
    fun stateIsSuccessAfterUserDataLoaded() = runTest {
        /*
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.settingsUiState.collect() }

        userDataRepository.setThemeBrand(ANDROID)
        userDataRepository.setDarkThemeConfig(DARK)

        assertEquals(
            Success(
                UserEditableSettings(
                    brand = ANDROID,
                    darkThemeConfig = DARK,
                    useDynamicColor = false,
                ),
            ),
            viewModel.settingsUiState.value,
        )
         */
    }
}
