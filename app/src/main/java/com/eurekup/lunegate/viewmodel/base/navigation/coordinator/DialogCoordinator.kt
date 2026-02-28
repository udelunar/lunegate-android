package com.eurekup.lunegate.viewmodel.base.navigation.coordinator

import com.eurekup.lunegate.ui.navigation.DialogNavigator
import com.rocket.core.domain.error.Failure

class DialogCoordinator(
    private val dialogNavigator: DialogNavigator
) {
    fun showSecurityAlert() {
        dialogNavigator.showSecurityAlert()
    }

    fun showSuccess(message: String? = null, onCompleted: () -> Unit = {}) {
        dialogNavigator.showSuccess(message, onCompleted)
    }

    fun showError(failure: Failure? = null, onCompleted: () -> Unit = {}) {
        dialogNavigator.showError(failure, onCompleted)
    }
}
