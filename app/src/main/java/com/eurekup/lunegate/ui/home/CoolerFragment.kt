package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentHomeCoolerBinding
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.home.CoolerViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.viewModel

class CoolerFragment : HomeBaseFragment() {
    private lateinit var binding: FragmentHomeCoolerBinding

    private val coolerViewModel by viewModel<CoolerViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeCoolerBinding.inflate(layoutInflater, container, false)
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
                coolerViewModel.onBack()
            }

            coolerDecreaseButton.setSafeOnClickListener {
                coolerViewModel.decrease()
            }

            coolerIncreaseButton.setSafeOnClickListener {
                coolerViewModel.increase()
            }

            coolerSwitch.setOnCheckedChangeListener { _, isChecked ->
                coolerViewModel.turnOn(isChecked)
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
        observe(coolerViewModel.cooler) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> {
                    binding.run {
                        coolerTemperatureText.text = "${it.data.temp}º"
                        coolerSwitch.isChecked = it.data.active
                        showCoolerButtonsEnabled(it.data.temp)
                    }
                    setCapabilityStatus(it.data.active)
                }
                is Result.Error -> {
                    showError(it.error)
                }
            }
        }
    }

    private fun showCoolerButtonsEnabled(temperature: Long) {
        binding.run {
            coolerDecreaseButton.isEnabled = temperature > 10
            coolerIncreaseButton.isEnabled = temperature < 35
        }
    }
}
