package com.eurekup.lunegate.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.eurekup.lunegate.databinding.FragmentSecurityWarningBinding
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.onTextChanged
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.home.SecurityViewModel
import com.rocket.android.core.viewmodel.Result
import org.koin.androidx.viewmodel.ext.android.viewModel

class SecurityWarningFragment : DialogFragment() {
    private lateinit var binding: FragmentSecurityWarningBinding

    private val securityViewModel by viewModel<SecurityViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSecurityWarningBinding.inflate(layoutInflater, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initViewModel()
    }

    private fun initView() {
        isCancelable = false

        binding.run {
            securityCodeInputEdit.onTextChanged {
                securityCodeAcceptButton.isEnabled = it.isEmpty().not()
            }

            securityCodeAcceptButton.setSafeOnClickListener {
                securityViewModel.disableWarningSecurity(securityCodeInputEdit.text.toString())
                closeKeyboard()
            }
        }
    }

    private fun initViewModel() {
        observe(securityViewModel.security) {
            binding.run {
                when (it) {
                    is Result.Success -> {
                        securityCodeInputEdit.isEnabled = true
                        securityCodeInputEdit.text?.clear()
                        securityCodeAcceptButton.show()
                        loader.hide()
                        if (!it.data.warning) {
                            dismiss()
                        }
                    }
                    is Result.Error -> {
                        securityCodeInputEdit.isEnabled = true
                        securityCodeInputEdit.text?.clear()
                        securityCodeAcceptButton.show()
                        loader.hide()
                    }
                    is Result.Loading -> {
                        securityCodeInputEdit.isEnabled = false
                        securityCodeAcceptButton.hide()
                        loader.show()
                    }
                }
            }
        }
    }
}
