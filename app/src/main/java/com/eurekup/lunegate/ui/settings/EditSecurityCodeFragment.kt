package com.eurekup.lunegate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentEditSecurityCodeBinding
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.settings.EditSecurityViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class EditSecurityCodeFragment : Fragment() {
    private lateinit var binding: FragmentEditSecurityCodeBinding

    private val mainViewModel by sharedViewModel<MainViewModel>()
    private val editSecurityViewModel by viewModel<EditSecurityViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initViewModel()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditSecurityCodeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        initView()
    }

    private fun initView() {
        binding.run {

            backButton.setSafeOnClickListener {
                editSecurityViewModel.onBack()
            }

            oldSecurityCodeInputEdit.doAfterTextChanged {
                checkIsEnabledSendButton()
            }

            newSecurityCodeInputEdit.doAfterTextChanged {
                checkIsEnabledSendButton()
            }

            securityCodeAcceptButton.setSafeOnClickListener {
                editSecurityViewModel.editSecurityCode(
                    oldCode = oldSecurityCodeInputEdit.text.toString(),
                    newCode = newSecurityCodeInputEdit.text.toString()
                )
                closeKeyboard()
            }
        }
    }

    private fun checkIsEnabledSendButton() {
        binding.run {
            securityCodeAcceptButton.isEnabled = newSecurityCodeInputEdit.text.isNullOrEmpty()
                .not() && oldSecurityCodeInputEdit.text.isNullOrEmpty().not()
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

        observe(editSecurityViewModel.security) { result ->
            binding.run {
                when (result) {
                    is Result.Loading -> showLoading()
                    is Result.Success -> showSuccess()
                    is Result.Error -> showError()
                }
            }
        }
    }

    private fun showLoading() {
        binding.apply {
            loader.show()
            securityCodeAcceptButton.isEnabled = false
        }
    }

    private fun showSuccess() {
        binding.apply {
            loader.hide()
            oldSecurityCodeInputEdit.run {
                isEnabled = true
                text?.clear()
            }
            newSecurityCodeInputEdit.run {
                isEnabled = true
                text?.clear()
            }
        }
    }

    private fun showError() {
        binding.apply {
            loader.hide()

            oldSecurityCodeInputEdit.run {
                isEnabled = true
                text?.clear()
            }
            newSecurityCodeInputEdit.run {
                isEnabled = true
                text?.clear()
            }
        }
    }
}
