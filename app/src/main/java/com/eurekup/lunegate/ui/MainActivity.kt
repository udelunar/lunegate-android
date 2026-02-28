package com.eurekup.lunegate.ui

import android.content.Intent
import android.os.Bundle
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.audio.VoiceActionDeeplinkHandler
import com.eurekup.lunegate.databinding.ActivityMainBinding
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.commons.CustomBottomNavigationView
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.home.SecurityViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AlertActivity() {
    private lateinit var binding: ActivityMainBinding

    private val mainViewModel by viewModel<MainViewModel>()
    private val securityViewModel by viewModel<SecurityViewModel>()

    private val voiceActionDeeplinkHandler by inject<VoiceActionDeeplinkHandler>()

    var navigationBottom: CustomBottomNavigationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initNavigation()
        initViewModel()

        intent?.let { voiceActionDeeplinkHandler.handleIntent(it) }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { voiceActionDeeplinkHandler.handleIntent(it) }
    }

    private fun initNavigation() {
        navigationBottom = binding.navView
        // val navController = findNavController(R.id.nav_host_fragment)
        // binding.navView.setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(findNavController(R.id.nav_host_fragment), null)
    }

    private fun initViewModel() {
        observe(mainViewModel.daytimeZone) {
            binding.daytimeImage.setImageResource(
                when (it) {
                    DayTimeZone.MORNING -> R.drawable.morning_background
                    DayTimeZone.AFTERNOON,
                    DayTimeZone.EVENING -> R.drawable.afternoon_background
                    DayTimeZone.NIGHT -> R.drawable.night_background
                }
            )
        }

        securityViewModel.loadSecurity()
    }

    override fun showSuccess(message: String, onCompleted: () -> Unit) {
        showSuccessAlert(
            containerAlertView = binding.containerAlertView,
            message = message,
            onCompleted = onCompleted
        )
    }

    override fun showError(message: String, onCompleted: () -> Unit) {
        showErrorAlert(
            containerAlertView = binding.containerAlertView,
            message = message,
            onCompleted = onCompleted
        )
    }
}
