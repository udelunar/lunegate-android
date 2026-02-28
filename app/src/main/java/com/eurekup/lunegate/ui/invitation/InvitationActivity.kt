package com.eurekup.lunegate.ui.invitation

import android.os.Bundle
import androidx.navigation.navArgs
import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.databinding.ActivityInvitationBinding
import com.eurekup.lunegate.ui.AlertActivity
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.invisible
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.onTextChanged
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.viewmodel.invitation.InvitationViewModel
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.error.Failure
import org.koin.androidx.viewmodel.ext.android.viewModel

class InvitationActivity : AlertActivity() {
    private lateinit var binding: ActivityInvitationBinding
    private val args: InvitationActivityArgs by navArgs()

    private val invitationViewModel by viewModel<InvitationViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.SplashTheme)
        super.onCreate(savedInstanceState)
        binding = ActivityInvitationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initViewModel()
    }

    private fun initView() {
        binding.run {
            backButton.run {
                hide(args.modal)
                setSafeOnClickListener {
                    invitationViewModel.onBack()
                }
            }
            option2CodeInputEdit.run {
                setOnFocusChangeListener { _, hasFocus ->
                    if (hasFocus) {
                        this.hint = ""
                    } else {
                        this.hint = getString(R.string.invitation_code_default_hint)
                    }
                }
                onTextChanged {
                    invitationViewModel.setCode(it)
                }
            }
            scanButton.setSafeOnClickListener {
                invitationViewModel.launchNfcReader()
            }
            sendButton.setSafeOnClickListener {
                invitationViewModel.sendCode()
                closeKeyboard()
            }
        }
    }

    private fun initViewModel() {
        observe(invitationViewModel.validation) { map ->
            val codeValidated = map[InvitationViewModel.ValidationFields.CODE] ?: false
            binding.sendButton.isEnabled = codeValidated
        }

        observe(invitationViewModel.codeReaded) {
            binding.run {
                when (it) {
                    is Result.Loading -> showCodeLoading()
                    is Result.Success -> showCodeSuccess(it.data)
                    is Result.Error -> showCodeError(it.error)
                }
            }
        }

        observe(invitationViewModel.checked) {
            binding.run {
                when (it) {
                    is Result.Loading -> showCheckLoading()
                    else -> showCheckFinished()
                }
            }
        }
    }

    override fun showSuccess(message: String, onCompleted: () -> Unit) {
        showSuccessAlert(
            containerAlertView = binding.containerAlertView,
            message = message,
            onCompleted = onCompleted
        )
    }

    override fun showError(message: String, onCompleted: () -> Unit) {
        showErrorAlert(
            containerAlertView = binding.containerAlertView,
            message = message,
            onCompleted = onCompleted
        )
    }

    private fun showCodeLoading() {
        binding.apply {
            scanLoader.show()
            scanButton.invisible()
        }
    }

    private fun showCodeSuccess(data: String) {
        binding.apply {
            scanLoader.hide()
            scanButton.show()
            option2CodeInputEdit.setText(data)
            invitationViewModel.sendCode()
        }
    }

    private fun showCodeError(error: Failure) {
        binding.apply {
            scanLoader.hide()
            scanButton.show()
            when (error) {
                DataFailure.NfcNotSupported -> {
                    scanButton.isEnabled = false
                }
                else -> scanButton.isEnabled = true
            }
        }
    }

    private fun showCheckLoading() {
        binding.apply {
            sendLoader.show()
            sendButton.hide()
            option2CodeInputEdit.isEnabled = false
        }
    }

    private fun showCheckFinished() {
        binding.apply {
            sendLoader.hide()
            sendButton.show()
            option2CodeInputEdit.isEnabled = true
            sendButton.isEnabled = true
        }
    }
}
