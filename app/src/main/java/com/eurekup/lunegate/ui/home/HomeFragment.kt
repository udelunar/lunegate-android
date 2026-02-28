package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentHomeBinding
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.CapabilityItem
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.ui.MainActivity
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration
import com.eurekup.lunegate.ui.home.viewholder.AtmosphereItemViewHolder
import com.eurekup.lunegate.ui.home.viewholder.CapabilityItemViewHolder
import com.eurekup.lunegate.viewmodel.themes.ThemesViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.error.Failure
import org.koin.androidx.viewmodel.ext.android.viewModel

@Suppress("TooManyFunctions")
class HomeFragment : HomeBaseFragment() {
    private lateinit var binding: FragmentHomeBinding

    private val themesViewModel by viewModel<ThemesViewModel>()

    private var capabilitiesAdapter: BaseRecyclerAdapter<CapabilityItem>? = null
    private var atmospheresAdapter: BaseRecyclerAdapter<Atmosphere>? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initViewModel()
    }

    override fun setDayTimeZone(daytime: DayTimeZone) {
        val colorRes = when (daytime) {
            DayTimeZone.MORNING -> {
                binding.homeGreetingsText.text = getString(R.string.good_morning)
                R.color.dark_blue
            }
            DayTimeZone.AFTERNOON,
            DayTimeZone.EVENING -> {
                binding.homeGreetingsText.text = getString(R.string.good_afternoon)
                R.color.dark_blue
            }
            DayTimeZone.NIGHT -> {
                binding.homeGreetingsText.text = getString(R.string.good_night)
                R.color.white
            }
        }

        binding.run {
            context?.let {
                homeGreetingsText.setTextColor(ContextCompat.getColor(it, colorRes))
                homeDirectionText.setTextColor(ContextCompat.getColor(it, colorRes))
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

    private fun initView() {
        (activity as MainActivity).navigationBottom?.selectHome()
        initRecyclerView()
    }

    private fun initRecyclerView() {
        initCapabilitiesRecycler()
        initThemesRecycler()
    }

    @Suppress("LongMethod")
    private fun initCapabilitiesRecycler() {
        activity?.let { fragmentActivity ->
            capabilitiesAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            capabilitiesAdapter?.apply {
                bind<CapabilityItem, CapabilityItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let { item -> handleItemClicked(view, item) }
                }
            }

            with(binding.capabilitiesRecycler) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                addItemDecoration(PaddingOffsetDecoration(resources, 0, 0, 0))
                layoutAnimation =
                    AnimationUtils.loadLayoutAnimation(context, R.anim.layout_animation_slide_left)
                adapter = capabilitiesAdapter
            }
        }
    }

    private fun initThemesRecycler() {
        activity?.let { fragmentActivity ->
            atmospheresAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            atmospheresAdapter?.apply {
                bind<Atmosphere, AtmosphereItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let { item ->
                        themesViewModel.selectCurrentAtmosphere(item)
                    }
                }
            }

            with(binding.atmosphereRecycler) {
                setHasFixedSize(true)
                layoutManager =
                    LinearLayoutManager(fragmentActivity, RecyclerView.HORIZONTAL, false)
                addItemDecoration(PaddingOffsetDecoration(resources, 36, 12, 36))
                layoutAnimation =
                    AnimationUtils.loadLayoutAnimation(context, R.anim.layout_animation_slide_left)
                setHasFixedSize(true)
                adapter = atmospheresAdapter
            }
        }
    }

    private fun initViewModel() {
        observe(homeViewModel.houseLocation) {
            binding.run {
                when (it) {
                    is Result.Loading -> {}
                    is Result.Success -> showLocationSuccess(it.data)
                    is Result.Error -> showLocationError(it.error)
                }
            }
        }

        observe(homeViewModel.capabilities) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> showCapabilitiesSuccess(it.data)
                is Result.Error -> showCapabilitiesError(it.error)
            }
        }

        observe(themesViewModel.atmospheres) {
            binding.run {
                when (it) {
                    is Result.Loading -> {}
                    is Result.Success -> showAtmospheresSuccess(it.data)
                    is Result.Error -> showAtmospheresError(it.error)
                }
            }
        }

        themesViewModel.getAtmospheres()
    }

    private fun handleItemClicked(view: View, item: CapabilityItem) {
        val extras = createExtrasNavigation(view)

        when (item.capability) {
            Capability.HEATING -> goToHeating(extras)
            Capability.COOLER -> goToCooler(extras)
            Capability.BLIND -> goToBlind(extras)
            Capability.SECURE -> goToSecure(extras)
            Capability.NONE -> {
            }
        }
    }

    private fun createExtrasNavigation(view: View): FragmentNavigator.Extras {
        val iconBackground =
            view.findViewById<ImageView>(R.id.item_capability_icon_background)
        val image = view.findViewById<ImageView>(R.id.item_capability_icon)
        val name = view.findViewById<TextView>(R.id.item_capability_text)

        return binding.currentStatusHeader.let { currentStatus ->
            FragmentNavigatorExtras(
                iconBackground to iconBackground.transitionName,
                image to image.transitionName,
                name to name.transitionName,
                currentStatus.homeTemperatureValueText to getString(R.string.transition_home_temperature_value_text),
                currentStatus.homeTemperatureText to getString(R.string.transition_home_temperature_text),
                currentStatus.homeTemperatureIcon to getString(R.string.transition_home_temperature_icon),
                currentStatus.homeHumidityValueText to getString(R.string.transition_home_humidity_value_text),
                currentStatus.homeHumidityText to getString(R.string.transition_home_humidity_text),
                currentStatus.homeHumidityIcon to getString(R.string.transition_home_humidity_icon),
                currentStatus.homeHumidityPercentIcon to getString(R.string.transition_home_humidity_percent_icon)
            )
        }
    }

    private fun goToHeating(extras: FragmentNavigator.Extras) {
        findNavController().navigate(
            HomeFragmentDirections.actionScreenHomeToScreenHeating(),
            extras
        )
    }

    private fun goToCooler(extras: FragmentNavigator.Extras) {
        findNavController().navigate(
            HomeFragmentDirections.actionScreenHomeToScreenCooler(),
            extras
        )
    }

    private fun goToBlind(extras: FragmentNavigator.Extras) {
        findNavController().navigate(
            HomeFragmentDirections.actionScreenHomeToScreenBlinds(),
            extras
        )
    }

    private fun goToSecure(extras: FragmentNavigator.Extras) {
        findNavController().navigate(
            HomeFragmentDirections.actionScreenHomeToScreenSecurity(),
            extras
        )
    }

    private fun showLocationSuccess(data: Location?) {
        binding.apply {
            data?.let { location ->
                homeDirectionText.show(location.city.isNotEmpty())
                homeDirectionText.text =
                    resources.getString(R.string.house_at, location.city.capitalize())
            }
        }
    }

    private fun showLocationError(error: Failure) {
        binding.apply {
            homeDirectionText.hide()
            showError(error)
        }
    }

    private fun showCapabilitiesSuccess(data: List<CapabilityItem>) {
        binding.apply {
            capabilitiesAdapter?.addAll(data)
            binding.capabilitiesRecycler.scheduleLayoutAnimation()
        }
    }

    private fun showCapabilitiesError(error: Failure) {
        binding.apply {
            capabilitiesAdapter?.clear()
        }
    }

    private fun showAtmospheresSuccess(data: List<Atmosphere>) {
        binding.apply {
            homeAtmospheresGroup.show(data.isNotEmpty())
            atmospheresAdapter?.addAll(data)
            binding.atmosphereRecycler.scheduleLayoutAnimation()
        }
    }

    private fun showAtmospheresError(error: Failure) {
        binding.apply {
            homeAtmospheresGroup.hide()
        }
    }
}
