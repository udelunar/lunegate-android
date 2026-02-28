package com.eurekup.lunegate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentChangeHouseBinding
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.ui.settings.viewholder.HouseItemViewHolder
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.settings.HouseViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ChangeHouseFragment : Fragment() {
    private lateinit var binding: FragmentChangeHouseBinding

    private val mainViewModel by sharedViewModel<MainViewModel>()
    private val houseViewModel by viewModel<HouseViewModel>()

    private var housesAdapter: BaseRecyclerAdapter<House>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initViewModel()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChangeHouseBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        initView()
    }

    private fun initView() {
        initRecyclerView()

        binding.backButton.setSafeOnClickListener {
            houseViewModel.onBack()
        }
    }

    private fun initRecyclerView() {
        activity?.let { fragmentActivity ->
            housesAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            housesAdapter?.apply {
                bind<House, HouseItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let {
                        houseViewModel.changeToHouse(it)
                    }
                }
            }

            with(binding.housesRecycler) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                layoutAnimation = AnimationUtils.loadLayoutAnimation(
                    context,
                    R.anim.layout_animation_slide_left_no_delay
                )
                adapter = housesAdapter
            }
        }
    }

    private fun initViewModel() {
        observe(mainViewModel.daytimeZone) {
            val colorRes = when (it) {
                DayTimeZone.MORNING,
                DayTimeZone.AFTERNOON,
                DayTimeZone.EVENING -> R.color.dark_blue
                DayTimeZone.NIGHT -> R.color.white
            }

            binding.run {
                context?.let { backButton.setColorFilter(ContextCompat.getColor(it, colorRes)) }
            }
        }

        observe(houseViewModel.houses) { result ->
            binding.run {
                when (result) {
                    is Result.Loading -> showLoading()
                    is Result.Success -> showData(result.data)
                    is Result.Error -> showError()
                }
            }
        }
    }

    private fun showLoading() {
        binding.apply {
            loader.show()
            housesRecycler.hide()
        }
    }

    private fun showData(data: List<House>) {
        binding.apply {
            loader.hide()
            housesRecycler.show()
            housesAdapter?.addAll(data)
            binding.housesRecycler.scheduleLayoutAnimation()
        }
    }

    private fun showError() {
        binding.apply {
            loader.hide()
            housesRecycler.hide()
        }
    }
}
