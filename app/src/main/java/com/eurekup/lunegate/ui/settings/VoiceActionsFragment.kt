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
import com.eurekup.lunegate.databinding.FragmentVoiceActionsBinding
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.model.VoiceActionHeaderItem
import com.eurekup.lunegate.domain.model.VoiceActionItem
import com.eurekup.lunegate.domain.model.VoiceActionItemElement
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration
import com.eurekup.lunegate.ui.mapper.toVoiceActionItems
import com.eurekup.lunegate.ui.settings.viewholder.VoiceActionHeaderItemViewHolder
import com.eurekup.lunegate.ui.settings.viewholder.VoiceActionItemViewHolder
import com.eurekup.lunegate.viewmodel.MainViewModel
import com.eurekup.lunegate.viewmodel.settings.VoiceActionViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class VoiceActionsFragment : Fragment() {
    private lateinit var binding: FragmentVoiceActionsBinding

    private val mainViewModel by sharedViewModel<MainViewModel>()
    private val voiceActionViewModel by viewModel<VoiceActionViewModel>()

    private var voiceActionsAdapter: BaseRecyclerAdapter<VoiceActionItemElement>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initViewModel()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentVoiceActionsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        initView()
    }

    private fun initView() {
        binding.backButton.setSafeOnClickListener {
            voiceActionViewModel.onBack()
        }

        activity?.let { fragmentActivity ->
            voiceActionsAdapter = BaseRecyclerAdapter(fragmentActivity.applicationContext)
            voiceActionsAdapter?.apply {
                bind<VoiceActionItem, VoiceActionItemViewHolder>()
                bind<VoiceActionHeaderItem, VoiceActionHeaderItemViewHolder>()
                setItemClickListener { position, view ->
                    getItem(position)?.let { item ->
                        if (item is VoiceActionItem) {
                            when (view.id) {
                                R.id.voice_action_item -> {
                                }
                                R.id.voice_action_button -> {
                                    voiceActionViewModel.recognizeAction(item.action)
                                }
                            }
                        }
                    }
                }
            }

            with(binding.voiceActionsRecycler) {
                layoutManager = LinearLayoutManager(fragmentActivity, RecyclerView.VERTICAL, false)
                addItemDecoration(
                    PaddingOffsetDecoration(resources, 0, 0, 0)
                )
                layoutAnimation = AnimationUtils.loadLayoutAnimation(
                    context,
                    R.anim.layout_animation_slide_left
                )
                adapter = voiceActionsAdapter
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

        observe(voiceActionViewModel.voiceActions) { voiceActions ->
            voiceActionsAdapter?.addAll(voiceActions.toVoiceActionItems())
            binding.voiceActionsRecycler.scheduleLayoutAnimation()
        }

        observe(voiceActionViewModel.speechRecognizeStatus) { either ->
            either.fold(
                {
                },
                { pair ->
                    val (action, status) = pair
                    val list = voiceActionsAdapter?.data?.map { item ->
                        if (item is VoiceActionItem) {
                            if (item.action == action) item.status = status
                        }
                        item
                    }
                    list?.let { voiceActionsAdapter?.addAll(it) }
                }
            )
        }
    }
}
