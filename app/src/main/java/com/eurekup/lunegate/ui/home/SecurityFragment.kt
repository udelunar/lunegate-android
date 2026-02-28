package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentHomeSecurityBinding
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.home.SecurityViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class SecurityFragment : HomeBaseFragment() {
    private lateinit var binding: FragmentHomeSecurityBinding

    private val securityViewModel by sharedViewModel<SecurityViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeSecurityBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initViewModel()
    }

    private fun initView() {
        binding.run {
            backButton.setSafeOnClickListener {
                securityViewModel.onBack()
            }

            padlockSwitch.setOnCheckedChangeListener { _, isChecked ->
                val colorRes = if (isChecked) {
                    R.color.blue
                } else {
                    R.color.gray
                }

                context?.let {
                    padlockSwitchOnText.setTextColor(
                        ContextCompat.getColor(
                            it,
                            colorRes
                        )
                    )
                }
                padlockImage.show(isChecked)
                showSwitchGroup(isChecked)
                showCodeGroup(!isChecked)

                if (isChecked) {
                    securityViewModel.enableSecurity()
                }
            }

            padlockCodeInputEdit.doAfterTextChanged {
                padlockCodeAcceptButton.isEnabled = it.isNullOrEmpty().not()
            }

            padlockCodeAcceptButton.setSafeOnClickListener {
                securityViewModel.disableSecurity(padlockCodeInputEdit.text.toString())
                padlockCodeInputEdit.isEnabled = false
                closeKeyboard()
            }

            padlockCodeCancelButton.setSafeOnClickListener {
                binding.padlockSwitch.isChecked = true
                padlockCodeInputEdit.text?.clear()
                closeKeyboard()
            }
        }
    }

    private fun setCapabilityStatus(active: Boolean) {
        binding.run {
            itemCapabilityIcon.isActivated = active
            itemCapabilityStatusText.text = resources.getString(
                if (active) {
                    R.string.on
                } else {
                    R.string.off
                }
            )
        }
    }

    override fun setDayTimeZone(daytime: DayTimeZone) {
        val colorRes = when (daytime) {
            DayTimeZone.MORNING,
            DayTimeZone.AFTERNOON,
            DayTimeZone.EVENING -> {
                R.color.dark_blue
            }
            DayTimeZone.NIGHT -> {
                R.color.white
            }
        }

        binding.run {
            context?.let {
                backButton.setColorFilter(ContextCompat.getColor(it, colorRes))
                currentStatusHeader.run {
                    homeTemperatureValueText.setTextColor(ContextCompat.getColor(it, colorRes))
                    homeTemperatureText.setTextColor(ContextCompat.getColor(it, colorRes))
                    homeTemperatureIcon.setColorFilter(ContextCompat.getColor(it, colorRes))
                    homeHumidityValueText.setTextColor(ContextCompat.getColor(it, colorRes))
                    homeHumidityText.setTextColor(ContextCompat.getColor(it, colorRes))
                    homeHumidityIcon.setColorFilter(ContextCompat.getColor(it, colorRes))
                    homeHumidityPercentIcon.setColorFilter(ContextCompat.getColor(it, colorRes))
                }
            }
        }
    }

    override fun showCurrentStatus(status: Current) {
        binding.currentStatusHeader.run {
            homeTemperatureGroup.show()
            homeTemperatureValueText.text = "${status.temp}º"

            homeHumidityGroup.show()
            homeHumidityValueText.text = "${status.humidity}"
        }
    }

    override fun hideCurrentStatus() {
        binding.currentStatusHeader.run {
            homeTemperatureGroup.hide()
            homeHumidityGroup.hide()
        }
    }

    private fun initViewModel() {
        observe(securityViewModel.security) { result ->
            binding.run {
                when (result) {
                    is Result.Success -> {
                        loader.hide()
                        padlockCodeInputEdit.isEnabled = true
                        padlockCodeInputEdit.text?.clear()
                        padlockCodeCancelButton.isEnabled = true

                        padlockSwitch.isChecked = result.data.active
                        padlockImage.run {
                            isActivated = result.data.active
                            show()
                        }

                        if (!result.data.active) {
                            showSwitchGroup(true)
                            showCodeGroup(false)
                        }

                        setCapabilityStatus(result.data.active)
                    }
                    is Result.Error -> {
                        loader.hide()
                        padlockCodeInputEdit.isEnabled = true
                        padlockCodeInputEdit.text?.clear()
                        padlockCodeCancelButton.isEnabled = true
                    }
                    is Result.Loading -> {
                        loader.show()
                        padlockCodeAcceptButton.isEnabled = false
                        padlockCodeCancelButton.isEnabled = false
                    }
                }
            }
        }
    }

    private fun showSwitchGroup(visible: Boolean) {
        binding.run {
            loader.hide()
            homeSecuritySwitchGroup.show(visible)
        }
    }

    private fun showCodeGroup(visible: Boolean) {
        binding.run {
            loader.hide()
            homeSecurityCodeGroup.show(visible)
        }
    }
}
