package com.eurekup.lunegate.ui.navigation

import android.content.Intent
import androidx.navigation.Navigator
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.eurekup.lunegate.MainNavigationDirections
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.ui.MainActivity
import com.eurekup.lunegate.ui.base.navigation.BaseNavigator
import com.eurekup.lunegate.ui.settings.SettingsFragmentDirections
import com.eurekup.lunegate.ui.splash.SplashFragmentDirections
import com.eurekup.lunegate.ui.themes.ThemesFragmentDirections

@Suppress("TooManyFunctions")
class AppNavigator : BaseNavigator.AppBaseNavigator() {

    fun goBack() {
        fragment?.run {
            if (childFragmentManager.backStackEntryCount == 0) {
                activity?.finish()
            } else {
                findNavController().popBackStack()
            }
        } ?: activity?.finish()
    }

    fun goToInvitation() {
        fragment?.findNavController()
            ?.navigate(
                SplashFragmentDirections.actionToScreenInvitation(modal = true),
                navOptions {
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
        activity?.finish()
    }

    fun goToStart() {
        fragment?.run {
            findNavController().navigate(
                SplashFragmentDirections.actionToScreenMain(),
                navOptions {
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
            activity?.finish()
        } ?: activity?.run {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    fun goToHome(clearBackStack: Boolean) {
        val clearOptions =
            clearBackStackTo(clear = clearBackStack, to = R.id.screen_home, popUpToInclusive = true)

        fragment?.findNavController()
            ?.navigate(
                MainNavigationDirections.actionToScreenHome(),
                navOptions {
                    popUpTo(clearOptions?.popUpToId ?: -1)
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
    }

    fun goToThemes(clearBackStack: Boolean) {
        val clearOptions = clearBackStackTo(clear = clearBackStack, to = R.id.screen_home)

        fragment?.findNavController()
            ?.navigate(
                MainNavigationDirections.actionToScreenThemes(),
                navOptions {
                    popUpTo(clearOptions?.popUpToId ?: -1)
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
    }

    fun goToChat(clearBackStack: Boolean) {
        val clearOptions = clearBackStackTo(clear = clearBackStack, to = R.id.screen_home)

        fragment?.findNavController()
            ?.navigate(
                MainNavigationDirections.actionToScreenChat(),
                navOptions {
                    popUpTo(clearOptions?.popUpToId ?: -1)
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
    }

    fun goToSettings(clearBackStack: Boolean) {
        val clearOptions = clearBackStackTo(clear = clearBackStack, to = R.id.screen_home)

        fragment?.findNavController()
            ?.navigate(
                MainNavigationDirections.actionToScreenSettings(),
                navOptions {
                    popUpTo(clearOptions?.popUpToId ?: -1)
                    anim {
                        enter = R.anim.alpha_in
                        exit = R.anim.alpha_out
                        popEnter = R.anim.alpha_in
                        popExit = R.anim.alpha_out
                    }
                }
            )
    }

    fun gotoEditTheme(
        clearBackStack: Boolean,
        theme: Atmosphere?,
        extras: FragmentNavigator.Extras?
    ) {
        val clearOptions = clearBackStackTo(clear = clearBackStack, to = R.id.screen_themes)

        extras?.let {
            fragment?.findNavController()
                ?.navigate(
                    ThemesFragmentDirections.actionScreenThemesToScreenEditTheme(theme),
                    extras as Navigator.Extras
                )
        } ?: run {
            fragment?.findNavController()
                ?.navigate(
                    ThemesFragmentDirections.actionScreenThemesToScreenEditTheme(theme),
                    navOptions {
                        popUpTo(clearOptions?.popUpToId ?: -1)
                        anim {
                            enter = R.anim.alpha_in
                            exit = R.anim.alpha_out
                            popEnter = R.anim.alpha_in
                            popExit = R.anim.alpha_out
                        }
                    }
                )
        }
    }

    fun goToEditSecurityCode() {
        fragment?.findNavController()
            ?.navigate(SettingsFragmentDirections.actionScreenSettingsToEditSecurityCode())
    }

    fun goToCreateVoiceActions() {
        fragment?.findNavController()
            ?.navigate(SettingsFragmentDirections.actionScreenSettingsToCreateVoiceActions())
    }

    fun goToAddHouse() {
        fragment?.findNavController()
            ?.navigate(
                SettingsFragmentDirections.actionScreenSettingsToAddHouse(modal = false),
                navOptions {
                    anim {
                        enter = R.anim.slide_in_right
                        exit = R.anim.slide_out_left
                        popEnter = R.anim.slide_in_left
                        popExit = R.anim.slide_out_right
                    }
                }
            )
    }

    fun goToChangeHouse() {
        fragment?.findNavController()
            ?.navigate(SettingsFragmentDirections.actionScreenSettingsToChangeHouse())
    }
}
