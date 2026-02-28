package com.eurekup.lunegate.ui

import androidx.appcompat.app.AppCompatActivity
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.ViewAlertBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class AlertActivity : AppCompatActivity() {
    abstract fun showSuccess(message: String, onCompleted: () -> Unit = {})
    abstract fun showError(message: String, onCompleted: () -> Unit = {})

    protected fun showSuccessAlert(
        containerAlertView: ViewAlertBinding,
        message: String,
        onCompleted: () -> Unit = {}
    ) {
        containerAlertView.containerAlert.setBackgroundResource(R.color.green)
        showAlert(containerAlertView, message, onCompleted)
    }

    protected fun showErrorAlert(
        containerAlertView: ViewAlertBinding,
        message: String,
        onCompleted: () -> Unit = {}
    ) {
        containerAlertView.containerAlert.setBackgroundResource(R.color.red)
        showAlert(containerAlertView, message, onCompleted)
    }

    private fun showAlert(
        containerAlertView: ViewAlertBinding,
        message: String,
        onCompleted: () -> Unit = {}
    ) {
        containerAlertView.run {
            alertMessageText.text = message
            containerAlert.animate()
                .translationY(containerAlert.height.toFloat())
                .setDuration(500L)
                .withEndAction {
                    CoroutineScope(Dispatchers.Main).launch {
                        delay(1500)
                        containerAlert.animate()
                            .withEndAction { onCompleted() }
                            .translationY(0f)
                            .duration = 800L
                    }
                }
        }
    }
}
