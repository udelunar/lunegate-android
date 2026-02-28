package com.eurekup.lunegate.ui.chat

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.eurekup.lunegate.BuildConfig
import com.eurekup.lunegate.R
import com.eurekup.lunegate.databinding.FragmentChatBinding
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.ui.base.extensions.closeKeyboard
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.observe
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.eurekup.lunegate.ui.base.extensions.show
import com.eurekup.lunegate.ui.chat.viewholder.ChatItemViewHolder
import com.eurekup.lunegate.viewmodel.chat.ChatViewModel
import com.gigigo.baserecycleradapter.adapter.BaseRecyclerAdapter
import com.rocket.android.core.viewmodel.Result
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.koin.androidx.viewmodel.ext.android.viewModel

class ChatFragment : Fragment() {
    private lateinit var binding: FragmentChatBinding

    private val chatViewModel by viewModel<ChatViewModel>()

    private var chatAdapter: BaseRecyclerAdapter<ChatMessage>? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChatBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initViewModel()
    }

    private fun initView() {
        binding.run {
            chatDateText.text = getCurrentDateTime()

            chatContactButton.setSafeOnClickListener {
                contactByEmail()
            }

            chatInputEdit.doAfterTextChanged {
                checkIsEnabledSendButton()
            }

            sendButton.setSafeOnClickListener {
                chatViewModel.sendMessage(chatInputEdit.text.toString())
                closeKeyboard()
            }
        }
    }

    private fun checkIsEnabledSendButton() {
        binding.run {
            sendButton.isEnabled = chatInputEdit.text.isNullOrEmpty().not()
        }
    }

    private fun initChatRecyclerView(userId: UserID) {
        activity?.let { fragmentActivity ->
            if (chatAdapter == null) {
                val baseViewHolderFactory =
                    ChatViewHolderFactory(fragmentActivity.applicationContext, userId)
                chatAdapter = BaseRecyclerAdapter(baseViewHolderFactory)
                chatAdapter?.apply {
                    bind<ChatMessage, ChatItemViewHolder>()
                }

                with(binding.chatRecycler) {
                    layoutManager =
                        androidx.recyclerview.widget.LinearLayoutManager(
                            fragmentActivity,
                            androidx.recyclerview.widget.RecyclerView.VERTICAL,
                            false
                        )
                    addItemDecoration(
                        com.eurekup.lunegate.ui.commons.decoration.PaddingOffsetDecoration(
                            resources,
                            0,
                            0,
                            20
                        )
                    )
                    adapter = chatAdapter
                }
            }
        }
    }

    private fun initViewModel() {
        observe(chatViewModel.userId) { result ->
            binding.run {
                when (result) {
                    is Result.Loading -> {
                        loader.show()
                    }
                    is Result.Success -> {
                        loader.hide()
                        initChatRecyclerView(result.data)
                    }
                    is Result.Error -> {
                        loader.hide()
                    }
                }
            }
        }

        observe(chatViewModel.messages) {
            binding.run {
                when (it) {
                    is Result.Loading -> {
                        loader.show()
                        chatInputEdit.isEnabled = false
                        sendButton.isEnabled = false
                    }
                    is Result.Success -> {
                        loader.hide()
                        chatInputEdit.isEnabled = true
                        chatInputEdit.text?.clear()

                        chatAdapter?.addAll(it.data)
                        chatRecycler.scrollToPosition(it.data.size - 1)
                    }
                    is Result.Error -> {
                        loader.hide()
                        chatInputEdit.text?.clear()
                    }
                }
            }
        }
    }

    private fun getCurrentDateTime(): String = SimpleDateFormat(
        "EEE, dd MMM, HH:mm",
        Locale.getDefault()
    ).format(Calendar.getInstance().time)

    private fun contactByEmail() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data =
                Uri.parse("mailto:${BuildConfig.SUPPORT_EMAIL}?subject=${getString(R.string.email_subject)}")
        }
        startActivity(Intent.createChooser(emailIntent, getString(R.string.send_feedback)))
    }
}
