package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentHomeBlindsBinding
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration
import com.eurekup.lunegate.ui.home.viewholder.AllBlindItemViewHolder
import com.eurekup.lunegate.ui.home.viewholder.BlindItemViewHolder
import com.eurekup.lunegate.viewmodel.home.BlindViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.viewModel

class BlindsFragment : HomeBaseFragment() {
    private lateinit var binding: FragmentHomeBlindsBinding

    private val blindViewModel by viewModel<BlindViewModel>()

    private var blindsAdapter: BaseRecyclerAdapter<Any>? = null
    private var animatedOnStart: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBlindsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initViewModel()
    }

    private fun initView() {
        initRecyclerView()

        binding.backButton.setSafeOnClickListener {
            blindViewModel.onBack()
        }
    }

    private fun initRecyclerView() {
        activity?.let { fragmentActivity ->
            blindsAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            blindsAdapter?.apply {
                bind<Blind, BlindItemViewHolder>()
                bind<Status, AllBlindItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let {
                        when (it) {
                            is Blind -> {
                                when (view.id) {
                                    R.id.blind_up_button -> {
                                        blindViewModel.moveUp(it)
                                    }
                                    R.id.blind_down_button -> {
                                        blindViewModel.moveDown(it)
                                    }
                                    R.id.blind_stop_button -> {
                                        blindViewModel.stop(it)
                                    }
                                }
                            }
                            is Status -> {
                                when (view.id) {
                                    R.id.blind_up_button -> {
                                        blindViewModel.moveAllUp()
                                    }
                                    R.id.blind_down_button -> {
                                        blindViewModel.moveAllDown()
                                    }
                                    R.id.blind_stop_button -> {
                                        blindViewModel.stopAll()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            with(binding.blindsRecycler) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                addItemDecoration(PaddingOffsetDecoration(resources, 0, 20, 0))
                layoutAnimation = AnimationUtils.loadLayoutAnimation(
                    context,
                    R.anim.layout_animation_slide_left_no_delay
                )
                adapter = blindsAdapter
            }
        }
    }

    private fun setCapabilityStatus(status: Status) {
        val (capabilityRes, statusTextRes) = when (status) {
            Status.UP -> {
                Pair(R.drawable.ic_blind_up, R.string.move_up)
            }
            Status.MOVING_UP -> {
                Pair(R.drawable.ic_blind_up, R.string.move_up)
            }
            Status.DOWN -> {
                Pair(R.drawable.ic_blind_down, R.string.move_down)
            }
            Status.MOVING_DOWN -> {
                Pair(R.drawable.ic_blind_down, R.string.move_down)
            }
            Status.STOP -> {
                Pair(R.drawable.ic_blind, -1)
            }
        }

        binding.run {
            itemCapabilityIcon.setImageResource(capabilityRes)
            itemCapabilityStatusText.text =
                if (statusTextRes != -1) resources.getString(statusTextRes) else ""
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
            homeTemperatureValueText.text =
                resources.getString(R.string.temperature_degrees, status.temp.toString())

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
        observe(blindViewModel.blinds) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> {
                    blindsAdapter?.addAll(it.data)
                    if (!animatedOnStart) {
                        binding.blindsRecycler.scheduleLayoutAnimation()
                        animatedOnStart = true
                    }

                    val status = it.data.find { item -> item is Status } as? Status ?: Status.STOP
                    setCapabilityStatus(status)
                }
                is Result.Error -> {
                    showError(it.error)
                }

            }
        }
    }
}
