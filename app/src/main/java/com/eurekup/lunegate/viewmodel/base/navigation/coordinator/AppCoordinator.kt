package com.eurekup.lunegate.viewmodel.base.navigation.coordinator

import androidx.navigation.fragment.FragmentNavigator
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.ui.navigation.AppNavigator

@Suppress("TooManyFunctions")
class AppCoordinator(
    private val appNavigator: AppNavigator
) {
    fun goBack() {
        appNavigator.goBack()
    }

    fun goToInvitation() {
        appNavigator.goToInvitation()
    }

    fun goToStart() {
        appNavigator.goToStart()
    }

    fun goToHome() {
        appNavigator.goToHome(clearBackStack = true)
    }

    fun goToThemes() {
        appNavigator.goToThemes(clearBackStack = true)
    }

    fun goToChat() {
        appNavigator.goToChat(clearBackStack = true)
    }

    fun goToSettings() {
        appNavigator.goToSettings(clearBackStack = true)
    }

    fun goToEditTheme(element: Atmosphere? = null, extras: FragmentNavigator.Extras?) {
        appNavigator.gotoEditTheme(clearBackStack = false, theme = element, extras = extras)
    }

    fun goToCreateTheme(first: Boolean = false, element: Atmosphere? = null) {
        appNavigator.gotoEditTheme(clearBackStack = first, theme = element, extras = null)
    }

    fun goToEditSecurityCode() {
        appNavigator.goToEditSecurityCode()
    }

    fun goToCreateVoiceActions() {
        appNavigator.goToCreateVoiceActions()
    }

    fun goToAddHouse() {
        appNavigator.goToAddHouse()
    }

    fun goToChangeHouse() {
        appNavigator.goToChangeHouse()
    }
}
