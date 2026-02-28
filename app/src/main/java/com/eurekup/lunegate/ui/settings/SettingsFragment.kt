package com.eurekup.lunegate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentSettingsBinding
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.settings.SettingsOption
import com.eurekup.lunegate.viewmodel.settings.SettingsViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding

    private val settingsViewModel by viewModel<SettingsViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSettingsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        initView()
    }

    private fun initView() {
        initAnimation()

        binding.run {
            brightnessContainer.run {
                brightnessSwitch.padlockSwitch.setOnCheckedChangeListener { _, isChecked ->
                    settingsViewModel.turnThermostatDynamicBrightness(isChecked)
                }
                brightnessSeekbar.setOnSeekBarChangeListener(object :
                    SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    }

                    override fun onStopTrackingTouch(seekBar: SeekBar?) {
                        seekBar?.progress?.let { settingsViewModel.setThermostatBrightness(it) }
                    }
                })
            }

            securityContainer.root.setSafeOnClickListener {
                settingsViewModel.editSecurityCode()
            }

            createVoiceActionsContainer.root.setSafeOnClickListener {
                settingsViewModel.createVoiceActions()
            }

            addHouseContainer.root.setSafeOnClickListener {
                settingsViewModel.addHouse()
            }

            changeHouseContainer.root.setSafeOnClickListener {
                settingsViewModel.changeHouse()
            }
        }
    }

    private fun initAnimation() {
        context?.let {
            binding.containersLayout.startAnimation(
                AnimationUtils.loadAnimation(
                    it,
                    R.anim.item_animation_from_left
                )
            )
        }
    }

    private fun initViewModel() {
        observe(settingsViewModel.options) {
            showOptions(it)
        }

        observe(settingsViewModel.geofenceStatus) { result ->
            when (result) {
                is Result.Success -> {
                    binding.localizationContainer.run {
                        localizationSwitch.padlockSwitch.isChecked = result.data
                    }
                }
                else -> {}
            }
        }

        observe(settingsViewModel.brightness) { result ->
            when (result) {
                is Result.Loading -> {
                }
                is Result.Success -> {
                    binding.brightnessContainer.run {
                        brightnessSeekbar.progress = result.data
                    }
                }
                is Result.Error -> {
                }
            }
        }

        observe(settingsViewModel.dynamicBrightness) { result ->
            when (result) {
                is Result.Loading -> {
                }
                is Result.Success -> {
                    binding.brightnessContainer.run {
                        brightnessSwitch.padlockSwitch.isChecked = result.data
                        brightnessSeekbar.isEnabled = result.data.not()
                    }
                }
                is Result.Error -> {
                }
            }
        }
    }

    private fun activateGeofence(activate: Boolean) {
        binding.localizationContainer.run {
            root.show(activate)
            localizationSwitch.padlockSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
                settingsViewModel.activateGeofencing(isChecked)
            }
        }
    }

    private fun showOptions(options: List<SettingsOption>) {
        binding.run {
            activateGeofence(options.contains(SettingsOption.LOCALIZATION))
            brightnessContainer.root.show(options.contains(SettingsOption.BRIGHTNESS))
            securityContainer.root.show(options.contains(SettingsOption.SECURITY_CODE))
            createVoiceActionsContainer.root.show(options.contains(SettingsOption.VOICE_ACTION))
            addHouseContainer.root.show(options.contains(SettingsOption.ADD_HOUSE))
            changeHouseContainer.root.show(options.contains(SettingsOption.CHANGE_HOUSE))
        }
    }
}
