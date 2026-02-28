package com.eurekup.lunegate.ui.commons

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.eurekup.lunegate.databinding.BottomNavigationViewBinding
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import org.koin.core.KoinComponent
import org.koin.core.inject
import kotlin.properties.Delegates

enum class BottomNavigationItems {
    HOME, THEMES, CHAT, SETTINGS;
}

class CustomBottomNavigationView : ConstraintLayout, KoinComponent {
    constructor(context: Context) : super(context)
    constructor(context: Context, attributeSet: AttributeSet) : super(context, attributeSet)
    constructor(context: Context, attributeSet: AttributeSet, defStyleAttr: Int) : super(
        context,
        attributeSet,
        defStyleAttr
    )

    private val appCoordinator: AppCoordinator by inject()

    private var binding =
        BottomNavigationViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var navigationStatus: BottomNavigationItems by Delegates.observable(
        BottomNavigationItems.HOME
    ) { _, oldValue, newValue ->
        if (oldValue != newValue) {
            when (newValue) {
                BottomNavigationItems.HOME -> {
                    appCoordinator.goToHome()
                }
                BottomNavigationItems.THEMES -> {
                    appCoordinator.goToThemes()
                }
                BottomNavigationItems.CHAT -> {
                    appCoordinator.goToChat()
                }
                BottomNavigationItems.SETTINGS -> {
                    appCoordinator.goToSettings()
                }
            }
        }
        styleButtons(newValue)
    }

    init {
        navigationStatus = BottomNavigationItems.HOME
        initListeners()
    }

    private fun initListeners() {
        binding.run {
            homeBottomItem.setSafeOnClickListener {
                navigationStatus = BottomNavigationItems.HOME
            }
            themesBottomItem.setSafeOnClickListener {
                navigationStatus = BottomNavigationItems.THEMES
            }
            chatBottomItem.setSafeOnClickListener {
                navigationStatus = BottomNavigationItems.CHAT
            }
            settingsBottomItem.setSafeOnClickListener {
                navigationStatus = BottomNavigationItems.SETTINGS
            }
        }
    }

    private fun styleButtons(option: BottomNavigationItems) {
        binding.run {
            homeBottomItem.isSelected = option == BottomNavigationItems.HOME
            themesBottomItem.isSelected = option == BottomNavigationItems.THEMES
            chatBottomItem.isSelected = option == BottomNavigationItems.CHAT
            settingsBottomItem.isSelected = option == BottomNavigationItems.SETTINGS
        }
    }

    fun selectHome() {
        navigationStatus = BottomNavigationItems.HOME
    }

    fun selectThemes() {
        navigationStatus = BottomNavigationItems.THEMES
    }

    fun selectChat() {
        navigationStatus = BottomNavigationItems.CHAT
    }

    fun selectSettings() {
        navigationStatus = BottomNavigationItems.SETTINGS
    }
}
