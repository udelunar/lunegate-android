package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentHomeHeatingBinding
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.home.HeatingViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.viewModel

class HeatingFragment : HomeBaseFragment() {
    private lateinit var binding: FragmentHomeHeatingBinding

    private val heatingViewModel by viewModel<HeatingViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeHeatingBinding.inflate(layoutInflater, container, false)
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
                heatingViewModel.onBack()
            }

            heatingDecreaseButton.setSafeOnClickListener {
                heatingViewModel.decrease()
            }

            heatingIncreaseButton.setSafeOnClickListener {
                heatingViewModel.increase()
            }

            heatingSwitch.setOnCheckedChangeListener { _, isChecked ->
                heatingViewModel.turnOn(isChecked)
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
            homeTemperatureValueText.text = resources.getString(R.string.temperature_degrees, status.temp.toString())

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
        observe(heatingViewModel.heating) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> {
                    binding.run {
                        heatingTemperatureText.text = "${it.data.temp}º"
                        heatingSwitch.isChecked = it.data.active
                        showHeatingButtonsEnabled(it.data.temp)
                    }

                    setCapabilityStatus(it.data.active)
                }
                is Result.Error -> {
                    showError(it.error)
                }
            }
        }
    }

    private fun showHeatingButtonsEnabled(temperature: Long) {
        binding.run {
            heatingDecreaseButton.isEnabled = temperature > 10
            heatingIncreaseButton.isEnabled = temperature < 35
        }
    }
}
