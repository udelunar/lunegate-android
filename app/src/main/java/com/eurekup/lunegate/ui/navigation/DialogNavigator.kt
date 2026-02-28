package com.eurekup.lunegate.ui.navigation

import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.ui.AlertActivity
import com.eurekup.lunegate.ui.SecurityWarningFragment
import com.eurekup.lunegate.ui.base.navigation.BaseNavigator
import com.rocket.android.core.data.network.error.NetworkFailure
import com.rocket.core.domain.error.Failure

class DialogNavigator : BaseNavigator.FeatureBaseNavigator() {
    fun showSecurityAlert() {
        fragment?.let {
            val dialog = SecurityWarningFragment()
            dialog.show(it.childFragmentManager, "WarningDialog")
        }
    }

    fun showSuccess(msg: String? = null, onCompleted: () -> Unit = {}) {
        activity?.let {
            val message = msg ?: it.resources.getString(R.string.success)
            (it as AlertActivity).showSuccess(message, onCompleted)
        }
    }

    fun showError(failure: Failure? = null, onCompleted: () -> Unit = {}) {
        activity?.let {
            val message = when (failure) {
                DataFailure.NfcDisabled -> {
                    it.resources.getString(R.string.enable_nfc_retry)
                }
                DataFailure.NfcNotSupported -> {
                    it.resources.getString(R.string.nfc_not_supported)
                }
                is DataFailure.NfcReadError -> {
                    it.resources.getString(R.string.error_reading_nfc)
                }
                DomainFailure.IncorrectSecurityCode -> {
                    it.resources.getString(R.string.incorrect_security_code)
                }
                DomainFailure.SameSecurityCode -> {
                    it.resources.getString(R.string.same_security_code)
                }
                DataFailure.MessageNotSent -> {
                    it.resources.getString(R.string.message_not_sent)
                }
                is NetworkFailure.JsonFormat -> {
                    it.resources.getString(R.string.default_error_message)
                }
                else -> {
                    failure?.data?.toString()
                        ?: it.resources.getString(R.string.default_error_message)
                }
            }

            (it as AlertActivity).showError(message, onCompleted)
        }
    }
}
