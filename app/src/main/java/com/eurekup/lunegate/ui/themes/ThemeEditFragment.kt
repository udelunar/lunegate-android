package com.eurekup.lunegate.ui.themes

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionInflater
import com.bumptech.glide.Glide
import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.databinding.FragmentThemeEditBinding
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.MainActivity
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.loadImage
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.openKeyboard
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration
import com.eurekup.lunegate.ui.model.AtmosphereEditionBlinds
import com.eurekup.lunegate.ui.model.AtmosphereEditionCooler
import com.eurekup.lunegate.ui.model.AtmosphereEditionHeating
import com.eurekup.lunegate.ui.model.AtmosphereEditionSecurity
import com.eurekup.lunegate.ui.model.Time
import com.eurekup.lunegate.ui.model.print
import com.eurekup.lunegate.ui.themes.viewholder.AllBlindEditItemViewHolder
import com.eurekup.lunegate.ui.themes.viewholder.BlindEditItemViewHolder
import com.eurekup.lunegate.viewmodel.themes.ThemesViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.error.Failure
import java.util.Calendar
import org.koin.androidx.viewmodel.ext.android.viewModel

@Suppress("TooManyFunctions")
class ThemeEditFragment : Fragment() {
    companion object {
        const val REQUEST_FOR_IMAGE_CODE = 1
    }

    private lateinit var binding: FragmentThemeEditBinding
    private val args: ThemeEditFragmentArgs by navArgs()  // argumento de navegacion (la atmosfera, es nul cuando das crear y no nul cuando editas)

    private val themesViewModel by viewModel<ThemesViewModel>()
    private var blindsAdapter: BaseRecyclerAdapter<Any>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedElementEnterTransition =
            TransitionInflater.from(requireContext()).inflateTransition(android.R.transition.move)
        initViewModel()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentThemeEditBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        initView()
    }

    private fun initView() {
        binding.run {
            themeCancelText.setSafeOnClickListener {
                themesViewModel.discardTheme()
            }
            // Boton guardar
            themeAcceptText.setSafeOnClickListener {
                themesViewModel.saveTheme()
            }

            daysThemeLayout.run {
                daysThemeMonday.setOnClickListener { themesViewModel.toggleDay(Day.MONDAY) }
                daysThemeTuesday.setOnClickListener { themesViewModel.toggleDay(Day.TUESDAY) }
                daysThemeWednesday.setOnClickListener { themesViewModel.toggleDay(Day.WEDNESDAY) }
                daysThemeThursday.setOnClickListener { themesViewModel.toggleDay(Day.THURSDAY) }
                daysThemeFriday.setOnClickListener { themesViewModel.toggleDay(Day.FRIDAY) }
                daysThemeSaturday.setOnClickListener { themesViewModel.toggleDay(Day.SATURDAY) }
                daysThemeSunday.setOnClickListener { themesViewModel.toggleDay(Day.SUNDAY) }
            }

            initHeatingSection()
            initCoolerSection()
            initBlindSection()
            initSecureSection()
        }

        when (val atmosphere = args.theme) {
            is Atmosphere -> {
                binding.themeCancelText.show()
                loadAtmosphere(atmosphere)
            }
            null -> {
                binding.themeCancelText.hide()
                loadEmpty()
            }
        }
    }

    private fun loadAtmosphere(atmosphere: Atmosphere) {
        context?.let {
            binding.run {
                viewGroupThemeDescription.show()
                viewGroupNewThemeDescription.hide()

                themesPhotoImage.setSafeOnClickListener {
                    selectPhotoFromGallery()
                }
                themeNameText.run {
                    setText(atmosphere.name)
                    hint = atmosphere.name
                    isEnabled = true
                    doAfterTextChanged {
                        themesViewModel.editName(it?.toString())
                    }
                    setSafeOnClickListener {
                        this@ThemeEditFragment.openKeyboard(it)
                    }
                    setOnFocusChangeListener { _, hasFocus ->
                        if (!hasFocus) closeKeyboard()
                    }
                }
            }
            themesViewModel.loadAtmosphere(atmosphere)
        }
    }

    private fun loadEmpty() {
        context?.let {
            binding.run {
                viewGroupNewThemeDescription.show()
                viewGroupThemeDescription.hide()

                themeNewPhotoButton.setSafeOnClickListener {
                    selectPhotoFromGallery()
                }
                themeNewNameText.run {
                    hint = getString(R.string.name_of_theme)
                    isEnabled = true
                    doAfterTextChanged {
                        themesViewModel.editName(it?.toString())
                    }
                    setSafeOnClickListener {
                        this@ThemeEditFragment.openKeyboard(it)
                    }
                    setOnFocusChangeListener { _, hasFocus ->
                        if (!hasFocus) closeKeyboard()
                    }
                }
                themeImage.setBackgroundColor(ContextCompat.getColor(it, R.color.gray))
            }
            themesViewModel.loadAtmosphere()
        }
    }

    @Suppress("LongMethod")
    private fun initViewModel() {
        observe(themesViewModel.capabilities) { result ->
            binding.run {
                when (result) {
                    is Result.Success -> {
                        result.data.forEach {
                            when (it) {
                                Capability.HEATING -> showHeatingSection()
                                Capability.COOLER -> showCoolerSection()
                                Capability.BLIND -> showBlindSection()
                                Capability.SECURE -> showSecureSection()
                                else -> {
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        observe(themesViewModel.loading) {
            when (it) {
                is Result.Loading -> binding.loader.show()
                is Result.Success -> binding.loader.hide()
                is Result.Error -> binding.loader.hide()
            }
        }

        observe(themesViewModel.atmosphere) {
            it?.image?.let {
                loadImage(it)
            }

            showHeatingData(it?.heating)
            showCoolerData(it?.cooler)
            showBlindsData(it?.blinds)
            showSecurityData(it?.security)
            showDaysData(it?.days)
        }
    }

    private fun initHeatingSection() {
        binding.heaterThemeLayout.run {
            heaterThemeCheckbox.run {
                setOnCheckedChangeListener { _, isChecked ->
                    showHeatingEnabled(isChecked)
                    themesViewModel.heaterEnable(isChecked)
                }
            }
            heaterDecreaseButton.setOnClickListener { themesViewModel.heaterDecrease() }
            heaterIncreaseButton.setOnClickListener { themesViewModel.heaterIncrease() }
        }
    }

    private fun initCoolerSection() {
        binding.coolerThemeLayout.run {
            coolerThemeCheckbox.run {
                setOnCheckedChangeListener { _, isChecked ->
                    showCoolerEnabled(isChecked)
                    themesViewModel.coolerEnable(isChecked)
                }
            }
            coolerDecreaseButton.setOnClickListener { themesViewModel.coolerDecrease() }
            coolerIncreaseButton.setOnClickListener { themesViewModel.coolerIncrease() }
        }
    }

    private fun initSecureSection() {
        binding.securityThemeLayout.run {
            securityThemeCheckbox.run {
                setOnCheckedChangeListener { _, isChecked ->
                    showSecureEnabled(isChecked)
                    themesViewModel.securityEnable(isChecked)
                }
            }
        }
    }

    private fun initBlindSection() {
        initBlindsRecyclerView()

        binding.blindsThemeLayout.run {
            blindsThemeCheckbox.run {
                setOnCheckedChangeListener { _, isChecked ->
                    showBlindsEnabled(isChecked)
                    themesViewModel.blindsEnable(isChecked)
                }
            }
        }
    }

    private fun initBlindsRecyclerView() {
        activity?.let { fragmentActivity ->
            blindsAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            blindsAdapter?.apply {
                bind<Blind, BlindEditItemViewHolder>()
                bind<Status, AllBlindEditItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let {
                        when (it) {
                            is Blind -> {
                                when (view.id) {
                                    R.id.blind_item_checkbox -> {
                                        val isChecked = try {
                                            (view as CheckBox).isChecked
                                        } catch (exception: Exception) {
                                            false
                                        }
                                        themesViewModel.selectBlind(it, isChecked)
                                    }
                                }
                            }
                            is Status -> {
                                when (view.id) {
                                    R.id.blind_item_checkbox -> {
                                        val isChecked = try {
                                            (view as CheckBox).isChecked
                                        } catch (exception: Exception) {
                                            false
                                        }
                                        themesViewModel.selectAllBlinds(isChecked)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            with(binding.blindsThemeLayout.blindsThemeRecycler) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                addItemDecoration(PaddingOffsetDecoration(resources, 0, 15, 0))
                adapter = blindsAdapter
            }
        }
    }

    //---- HEATING ----

    private fun showHeatingEnabled(enabled: Boolean) {
        binding.heaterThemeLayout.run {
            heaterThemeGroup.show(enabled)
            heaterThemeCheckbox.isChecked = enabled
            heaterTemperatureText.isEnabled = enabled
        }
    }

    private fun showHeatingButtonsEnabled(temperature: Long) {
        binding.heaterThemeLayout.run {
            heaterDecreaseButton.isEnabled = temperature > 10
            heaterIncreaseButton.isEnabled = temperature < 35
        }
    }

    private fun showHeatingSection() {
        binding.heaterThemeLayout.root.show()
    }

    //---- COOLER ----
    private fun showCoolerEnabled(enabled: Boolean) {
        binding.coolerThemeLayout.run {
            coolerThemeGroup.show(enabled)
            coolerThemeCheckbox.isChecked = enabled
            coolerTemperatureText.isEnabled = enabled
        }
    }

    private fun showCoolerButtonsEnabled(temperature: Long) {
        binding.coolerThemeLayout.run {
            coolerDecreaseButton.isEnabled = temperature > 10
            coolerIncreaseButton.isEnabled = temperature < 35
        }
    }

    private fun showCoolerSection() {
        binding.coolerThemeLayout.root.show()
    }

    //------ SECURE -----

    private fun showSecureEnabled(enabled: Boolean) {
        binding.securityThemeLayout.run {
            securityThemeCheckbox.isChecked = enabled
            securityStartTime.root.show(enabled)
        }
    }

    private fun showSecureSection() {
        binding.securityThemeLayout.root.show()
    }

    //------ BLINDS --------

    private fun showBlindsEnabled(enabled: Boolean) {
        binding.blindsThemeLayout.run {
            blindsThemeCheckbox.isChecked = enabled
            blindsThemeGroup.show(enabled)
            blindsThemeRecycler.show(enabled)
        }
    }

    private fun showBlindSection() {
        binding.blindsThemeLayout.root.show()
    }

    //-----

    private fun setDaysSection(days: List<Day>) {
        binding.daysThemeLayout.apply {
            daysThemeMonday.isSelected = days.contains(Day.MONDAY)
            daysThemeTuesday.isSelected = days.contains(Day.TUESDAY)
            daysThemeWednesday.isSelected = days.contains(Day.WEDNESDAY)
            daysThemeThursday.isSelected = days.contains(Day.THURSDAY)
            daysThemeFriday.isSelected = days.contains(Day.FRIDAY)
            daysThemeSaturday.isSelected = days.contains(Day.SATURDAY)
            daysThemeSunday.isSelected = days.contains(Day.SUNDAY)
        }
    }

    private fun showTimePicker(
        context: Context,
        defaultTime: Time?,
        onSuccess: (Time) -> Unit
    ) {
        val (defaultHour, defaultMinute) = defaultTime?.let {
            Pair(it.hour, it.minute)
        } ?: run {
            var hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            var minutes = Calendar.getInstance().get(Calendar.MINUTE)
            Pair(hour, minutes)
        }

        TimePickerDialog(
            context,
            { view, hourOfDay, minute ->
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                }
                onSuccess(
                    Time(
                        hour = cal.get(Calendar.HOUR_OF_DAY),
                        minute = cal.get(Calendar.MINUTE)
                    )
                )
            },
            defaultHour, defaultMinute, true
        ).show()
    }

    private fun showHeatingData(editionHeating: AtmosphereEditionHeating?) {
        editionHeating?.let { heating ->
            binding.heaterThemeLayout.run {
                showHeatingEnabled(heating.enabled)
                showHeatingButtonsEnabled(heating.temp)

                heaterTemperatureText.text = getString(R.string.degrees, heating.temp)

                heaterStartTime.run {
                    timeTitle.text = getString(R.string.start_time)
                    timeText.run {
                        val startHour = heating.startHour?.print() ?: getString(R.string.select)
                        text = startHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = heating.startHour,
                                    onSuccess = { themesViewModel.heaterStartTime(it) }
                                )
                            }
                        }
                    }
                }

                heaterEndTime.run {
                    timeTitle.text = getString(R.string.end_time)
                    timeText.run {
                        val finishHour =
                            heating.finishHour?.print() ?: getString(R.string.select)
                        text = finishHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = heating.finishHour,
                                    onSuccess = { themesViewModel.heaterEndTime(it) }
                                )
                            }
                        }
                    }
                }
            }
        } ?: run { binding.heaterThemeLayout.heaterThemeCheckbox.isChecked = false }
    }

    private fun showSecurityData(editionSecurity: AtmosphereEditionSecurity?) {
        editionSecurity?.let { security ->
            binding.securityThemeLayout.run {
                showSecureEnabled(security.enabled)
                securityStartTime.run {
                    timeTitle.text = getString(R.string.start_time)
                    timeText.run {
                        val startHour =
                            security.startHour?.print() ?: getString(R.string.select)
                        text = startHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = security.startHour,
                                    onSuccess = { themesViewModel.securityStartTime(it) }
                                )
                            }
                        }
                    }
                    securityThemeCheckbox.isChecked = security.enabled
                }
            }
        } ?: run { binding.securityThemeLayout.securityThemeCheckbox.isChecked = false }
    }


    private fun showCoolerData(editionCooler: AtmosphereEditionCooler?) {
        editionCooler?.let { cooler ->
            binding.coolerThemeLayout.run {
                showCoolerEnabled(cooler.enabled)
                showCoolerButtonsEnabled(cooler.temp)

                if (cooler.temp == 0L && cooler.enabled == false) {
                    cooler.temp = 20
                }
                coolerTemperatureText.text = getString(R.string.degrees, cooler.temp) // Edu

                coolerStartTime.run {
                    timeTitle.text = getString(R.string.start_time)
                    timeText.run {
                        val startHour = cooler.startHour?.print() ?: getString(R.string.select)
                        text = startHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = cooler.startHour,
                                    onSuccess = { themesViewModel.coolerStartTime(it) }
                                )
                            }
                        }
                    }
                }

                coolerEndTime.run {
                    timeTitle.text = getString(R.string.end_time)
                    timeText.run {
                        val finishHour =
                            cooler.finishHour?.print() ?: getString(R.string.select)
                        text = finishHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = cooler.finishHour,
                                    onSuccess = { themesViewModel.coolerEndTime(it) }
                                )
                            }
                        }
                    }
                }
            }
        } ?: run { binding.coolerThemeLayout.coolerThemeCheckbox.isChecked = false }
    }

    private fun showBlindsData(editionBlinds: AtmosphereEditionBlinds?) {
        editionBlinds?.let { blinds ->
            blinds.situations.blind?.let {
                    list -> blindsAdapter?.addAll(list)
            }

            binding.blindsThemeLayout.run {
                showBlindsEnabled(blinds.enabled)

                blindsStartTime.run {
                    timeTitle.text = getString(R.string.up_time)
                    timeText.run {
                        val upHour = blinds.upHour?.print() ?: getString(R.string.select)
                        text = upHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = blinds.upHour,
                                    onSuccess = { themesViewModel.blindsStarTime(it) }
                                )
                            }
                        }
                    }
                }

                blindsEndTime.run {
                    timeTitle.text = getString(R.string.down_time)
                    timeText.run {
                        val downHour = blinds.downHour?.print() ?: getString(R.string.select)
                        text = downHour
                        setOnClickListener {
                            context?.let {
                                showTimePicker(
                                    context = it,
                                    defaultTime = blinds.downHour,
                                    onSuccess = { themesViewModel.blindsEndTime(it) }
                                )
                            }
                        }
                    }
                }
            }
        } ?: run { binding.blindsThemeLayout.blindsThemeCheckbox.isChecked = false }
    }

    private fun showDaysData(editionDays: List<Day>?) {
        editionDays?.let { days ->
            binding.daysThemeLayout.run {
                setDaysSection(days)
            }
        }
    }

    private fun selectPhotoFromGallery() {
        val pickPhoto = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        startActivityForResult(pickPhoto, REQUEST_FOR_IMAGE_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (requestCode == REQUEST_FOR_IMAGE_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                intent?.data?.let { uri ->
                    themesViewModel.editImage(uri)
                } ?: showError(DataFailure.NoFileSelected)
            }
        }
    }

    private fun loadImage(src: String) {
        context?.let { context ->
            Glide.with(context)
                .loadImage(src)
                .placeholder(R.color.gray)
                .error(R.color.gray)
                .into(binding.themeImage)
        }
    }

    private fun showError(failure: Failure? = null) {
        (activity as MainActivity).showError(
            failure?.data?.toString() ?: resources.getString(R.string.default_error_message)
        )
    }
}
