package com.eurekup.lunegate.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.ActivityRootBinding
import com.eurekup.lunegate.ui.base.extensions.hideSystemUI
import com.eurekup.lunegate.viewmodel.RootViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class RootActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRootBinding

    private val rootViewModel by viewModel<RootViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme_NoActionBar)
        super.onCreate(savedInstanceState)
        binding = ActivityRootBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hideSystemUI()
        initViewModel()
    }

    private fun initViewModel() {
        rootViewModel.loadConfiguration()
    }
}
