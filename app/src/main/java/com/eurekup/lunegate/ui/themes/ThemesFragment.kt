package com.eurekup.lunegate.ui.themes

import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentThemesBinding
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereCapability
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration
import com.eurekup.lunegate.ui.themes.pagetransformer.ZoomOutPageTransformer
import com.eurekup.lunegate.ui.themes.viewholder.ThemeCapabilityItemViewHolder
import com.eurekup.lunegate.ui.themes.viewholder.ThemeItemViewHolder
import com.eurekup.lunegate.viewmodel.themes.ThemesViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.error.Failure
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

@Suppress("TooManyFunctions")
class ThemesFragment : Fragment() {
    private lateinit var binding: FragmentThemesBinding

    private val themesViewModel by viewModel<ThemesViewModel>()

    private var atmospheresAdapter: BaseRecyclerAdapter<Atmosphere>? = null
    private var atmosphereCapabilitiesAdapter: BaseRecyclerAdapter<AtmosphereCapability>? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentThemesBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initViewModel()
    }

    private fun initView() {
        initCapabilitiesRecyclerView()
        initThemesRecyclerView()

        binding.run {
            themesCreateButton.setSafeOnClickListener {  // boton, Crear un nuevo ambiente
                themesViewModel.createTheme()
            }

            themeSwitch.padlockSwitch.setOnCheckedChangeListener { _, isChecked ->
                val colorRes = if (isChecked) {
                    R.color.blue
                } else {
                    R.color.gray
                }

                context?.let {
                    themeSwitch.padlockSwitchOnText.setTextColor(
                        ContextCompat.getColor(
                            it,
                            colorRes
                        )
                    )
                }

                try {
                    atmospheresAdapter?.getItem(atmosphereViewpager.currentItem)?.let { item ->
                        themesViewModel.selectCurrentAtmosphere(item, isChecked)
                    }
                } catch (exception: IndexOutOfBoundsException) {
                    Log.e("", exception.stackTraceToString())
                }
            }
        }
    }

    private fun initThemesRecyclerView() {
        activity?.let { fragmentActivity ->
            atmospheresAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            atmospheresAdapter?.apply {
                bind<Atmosphere, ThemeItemViewHolder>()
                setItemClickListener { position, view ->
                    if (view.id == R.id.item_atmosphere_edit) {
                        atmospheresAdapter?.data?.elementAt(position)?.let { element ->
                            handleItemClicked(view, element)
                        }
                    }
                }
            }

            with(binding.atmosphereViewpager) {
                adapter = atmospheresAdapter
                setPageTransformer(ZoomOutPageTransformer())

                registerOnPageChangeCallback(object :
                    ViewPager2.OnPageChangeCallback() {

                    @Suppress("LongMethod")
                    override fun onPageSelected(position: Int) {
                        val size = atmospheresAdapter?.data?.size ?: 0
                        if (size == 0) {
                            themesViewModel.discardTheme()
                        } else {
                            atmospheresAdapter?.data?.elementAt(position)?.let { atmosphere ->
                                val atmosphereCapabilitiesList =
                                    createAtmosphereCapabilities(atmosphere)

                                atmosphereCapabilitiesAdapter?.addAll(atmosphereCapabilitiesList)
                                CoroutineScope(Dispatchers.Main).launch {
                                    delay(100)
                                    if (atmosphereCapabilitiesList.isNotEmpty()) {
                                        binding.atmosphereCapabilities.scrollToPosition(0)
                                    }
                                }
                                binding.themeSwitch.padlockSwitch.isChecked = atmosphere.active
                            }
                            super.onPageSelected(position)
                        }
                    }
                })
            }
        }
    }

    private fun createAtmosphereCapabilities(atmosphere: Atmosphere): List<AtmosphereCapability> {
        return mutableListOf<AtmosphereCapability>().apply {
            atmosphere.heating?.let {
                add(
                    AtmosphereCapability(
                        capability = getString(R.string.list, getString(R.string.heating)),
                        value = getString(R.string.degrees, it.temp)
                    )
                )
            }

            atmosphere.cooler?.let {
                add(
                    AtmosphereCapability(
                        capability = getString(R.string.list, getString(R.string.cooler)),
                        value = getString(R.string.degrees, it.temp)
                    )
                )
            }

            atmosphere.blinds?.let {
                add(
                    AtmosphereCapability(
                        capability = getString(R.string.list, getString(R.string.blind)),
                        value = "${it.upHour} - ${it.downHour}"
                    )
                )
            }

            atmosphere.security?.let {
                add(
                    AtmosphereCapability(
                        capability = getString(R.string.list, getString(R.string.secure)),
                        value = "${it.startHour}"
                    )
                )
            }

            atmosphere.days.takeIf { it.isNotEmpty() }?.let { list ->
                val days = list
                    .sorted()
                    .map { it.initial(resources) }
                    .joinToString(separator = " / ")

                add(
                    AtmosphereCapability(
                        capability = getString(R.string.list, getString(R.string.repeat)),
                        value = days
                    )
                )
            }
        }
    }

    private fun handleItemClicked(view: View, item: Atmosphere) {  // boton de editar y navegar
        createExtrasNavigation(view)?.let { extras ->
            themesViewModel.editTheme(item, extras)
        }
    }

    private fun createExtrasNavigation(view: View): FragmentNavigator.Extras? {
        val image = view.rootView.findViewById<ImageView>(R.id.item_atmosphere_image)

        return image?.let { image ->
            FragmentNavigatorExtras(
                image to image.transitionName
            )
        }
    }

    private fun initCapabilitiesRecyclerView() {
        activity?.let { fragmentActivity ->
            atmosphereCapabilitiesAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            atmosphereCapabilitiesAdapter?.apply {
                bind<AtmosphereCapability, ThemeCapabilityItemViewHolder>()
            }

            with(binding.atmosphereCapabilities) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                addItemDecoration(
                    PaddingOffsetDecoration(resources, 0, 7, 0)
                )
                adapter = atmosphereCapabilitiesAdapter
            }
        }
    }

    private fun initViewModel() {
        observe(themesViewModel.atmospheres) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> showAtmosphereSuccess(it.data)
                is Result.Error -> showAtmosphereError(it.error)
            }
        }
        themesViewModel.getAtmospheres()
    }

    private fun showAtmosphereSuccess(data: List<Atmosphere>) {
        binding.apply {
            if (data.isEmpty()) {
                themesViewModel.createTheme(first = true)  //Cuando no hay ningun ambiente, navega a la vista de crear un nuevo ambiente.
            } else {
                atmospheresAdapter?.addAll(data)
            }
        }
    }

    private fun showAtmosphereError(error: Failure) {
        atmospheresAdapter?.clear()
    }
}

fun Day.initial(resources: Resources): String = when (this) {
    Day.MONDAY -> resources.getString(R.string.initial_monday)
    Day.TUESDAY -> resources.getString(R.string.initial_tuesday)
    Day.WEDNESDAY -> resources.getString(R.string.initial_wednesday)
    Day.THURSDAY -> resources.getString(R.string.initial_thursday)
    Day.FRIDAY -> resources.getString(R.string.initial_friday)
    Day.SATURDAY -> resources.getString(R.string.initial_saturday)
    Day.SUNDAY -> resources.getString(R.string.initial_sunday)
}
