package com.um.swapsiswa.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.um.swapsiswa.databinding.FragmentMessagesBinding
import com.um.swapsiswa.model.HandoverStatus
import com.um.swapsiswa.ui.activities.ChatDetailActivity
import com.um.swapsiswa.ui.adapters.ChatPreviewAdapter
import com.um.swapsiswa.ui.adapters.ChatPreviewItem
import com.um.swapsiswa.ui.adapters.HandoverAdapter
import com.um.swapsiswa.viewmodel.MainViewModel

class MessagesFragment : Fragment() {

    private var _binding: FragmentMessagesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var handoverAdapter: HandoverAdapter
    private lateinit var chatPreviewAdapter: ChatPreviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupHandoversRecyclerView()
        setupChatsRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        // Refresh listings/messages when returning to fragment
        viewModel.loadInitialData()
    }

    private fun setupHandoversRecyclerView() {
        handoverAdapter = HandoverAdapter(
            handovers = emptyList(),
            onCompleteClick = { handover ->
                viewModel.updateHandoverStatus(handover.id, HandoverStatus.COMPLETED)
                Toast.makeText(requireContext(), "Handover marked COMPLETED!", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvHandovers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = handoverAdapter
        }
    }

    private fun setupChatsRecyclerView() {
        chatPreviewAdapter = ChatPreviewAdapter(
            chatPreviews = emptyList(),
            onItemClick = { previewItem ->
                val intent = Intent(requireContext(), ChatDetailActivity::class.java).apply {
                    putExtra("EXTRA_LISTING", previewItem.listing)
                }
                startActivity(intent)
            }
        )

        binding.rvActiveChats.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = chatPreviewAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.handovers.observe(viewLifecycleOwner) { handoversList ->
            handoverAdapter.updateData(handoversList)
        }

        viewModel.allListings.observe(viewLifecycleOwner) { listings ->
            val currentUserId = viewModel.user.value?.id ?: ""
            val previewItems = listings.mapNotNull { item ->
                val msgs = viewModel.getChatMessages(item.id).value ?: emptyList()
                if (msgs.isNotEmpty()) {
                    val lastMsg = msgs.last()
                    val isLastMine = lastMsg.senderId == currentUserId
                    val prefix = if (isLastMine) "You: " else "${lastMsg.senderName}: "
                    val lastText = "$prefix${lastMsg.messageText}"

                    val partner = if (item.listerId == currentUserId) {
                        val otherMsg = msgs.firstOrNull { it.senderId != currentUserId && !it.isSystemNotice }
                        otherMsg?.senderName ?: "Interested Student"
                    } else {
                        item.listerName
                    }

                    ChatPreviewItem(
                        listing = item,
                        partnerName = partner,
                        lastMessage = lastText,
                        timeStr = lastMsg.timestamp
                    )
                } else null
            }
            chatPreviewAdapter.updateData(previewItems)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}