package com.eurekup.lunegate.ui.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.navGraphViewModels
import androidx.transition.TransitionInflater
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.MainActivity
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.home.HomeViewModel
import com.eurekup.lunegate.viewmodel.home.HomeViewModelFactory
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.error.Failure
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

open class HomeBaseFragment : Fragment() {
    protected val mainViewModel by sharedViewModel<MainViewModel>()
    protected val homeViewModel: HomeViewModel by navGraphViewModels(R.id.main_navigation) { HomeViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedElementEnterTransition =
            TransitionInflater.from(requireContext()).inflateTransition(android.R.transition.move)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
    }

    private fun initViewModel() {
        observe(mainViewModel.daytimeZone) {
            setDayTimeZone(it)
        }

        observe(homeViewModel.currentStatus) {
            when (it) {
                is Result.Loading -> {}
                is Result.Success -> showCurrentStatus(it.data)
                is Result.Error -> hideCurrentStatus()
            }
        }
    }

    protected open fun setDayTimeZone(daytime: DayTimeZone) {}

    protected open fun showCurrentStatus(status: Current) {}

    protected open fun hideCurrentStatus() {}

    protected fun showError(failure: Failure? = null) {
        (activity as MainActivity).showError(
            failure?.data?.toString() ?: resources.getString(R.string.default_error_message)
        )
    }
}
