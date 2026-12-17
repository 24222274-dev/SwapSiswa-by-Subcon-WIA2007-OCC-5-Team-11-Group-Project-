package com.um.swapsiswa.ui.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.um.swapsiswa.databinding.ActivityChatDetailBinding
import com.um.swapsiswa.databinding.DialogScheduleHandoverBinding
import com.um.swapsiswa.model.Listing
import com.um.swapsiswa.ui.adapters.ChatAdapter
import com.um.swapsiswa.viewmodel.MainViewModel

class ChatDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatDetailBinding
    private val viewModel: MainViewModel by viewModels()

    private var listing: Listing? = null
    private lateinit var chatAdapter: ChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        listing = intent.getSerializableExtra("EXTRA_LISTING") as? Listing
        val isOpenProposal = intent.getBooleanExtra("EXTRA_OPEN_PROPOSAL", false)

        if (listing == null) {
            finish()
            return
        }

        val item = listing!!

        binding.tvChatTitle.text = "Chat with ${item.listerName}"
        binding.tvChatSubtitle.text = "Item: ${item.title}"

        binding.btnChatBack.setOnClickListener {
            finish()
        }

        setupRecyclerView(item.listerId)

        // Load chat messages
        val messagesLiveData = viewModel.getChatMessages(item.id)
        messagesLiveData.observe(this) { msgList ->
            chatAdapter.updateData(msgList)
            if (msgList.isNotEmpty()) {
                binding.rvMessages.scrollToPosition(msgList.size - 1)
            }
        }

        // If user came from "Propose Swap" button outside chat, open propose swap dialog automatically
        if (isOpenProposal) {
            showProposeSwapDialog(item)
        }

        binding.btnSendMessage.setOnClickListener {
            sendMessage(item.id)
        }

        binding.btnScheduleHandover.setOnClickListener {
            showProposeSwapDialog(item)
        }

        binding.btnShareChat.setOnClickListener {
            shareChatTranscript(item)
        }
    }

    private fun setupRecyclerView(listerId: String) {
        val currentUserId = viewModel.user.value?.id ?: ""
        chatAdapter = ChatAdapter(
            messages = emptyList(),
            currentUserId = currentUserId,
            listerId = listerId,
            onAcceptProposal = { proposalMsg ->
                viewModel.updateProposalAction(proposalMsg.listingId, proposalMsg.id, "ACCEPT", currentUserId)
                val list = viewModel.getChatMessages(proposalMsg.listingId).value ?: emptyList()
                chatAdapter.updateData(list)
                Toast.makeText(this, "Swap Proposal Accepted! Meetup scheduled.", Toast.LENGTH_SHORT).show()
            },
            onRejectProposal = { proposalMsg ->
                viewModel.updateProposalAction(proposalMsg.listingId, proposalMsg.id, "REJECT", currentUserId)
                val list = viewModel.getChatMessages(proposalMsg.listingId).value ?: emptyList()
                chatAdapter.updateData(list)
                Toast.makeText(this, "Swap Proposal Rejected.", Toast.LENGTH_SHORT).show()
            },
            onCompleteProposal = { proposalMsg ->
                viewModel.updateProposalAction(proposalMsg.listingId, proposalMsg.id, "DONE", currentUserId)
                val list = viewModel.getChatMessages(proposalMsg.listingId).value ?: emptyList()
                chatAdapter.updateData(list)
                Toast.makeText(this, "Marked as done! Both users must confirm to complete swap.", Toast.LENGTH_LONG).show()
            }
        )

        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatDetailActivity).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }
    }

    private fun sendMessage(listingId: String) {
        val text = binding.etMessageInput.text.toString().trim()
        if (text.isEmpty()) return

        viewModel.sendChatMessage(listingId, text)
        binding.etMessageInput.setText("")

        val list = viewModel.getChatMessages(listingId).value ?: emptyList()
        chatAdapter.updateData(list)
        if (list.isNotEmpty()) {
            binding.rvMessages.smoothScrollToPosition(list.size - 1)
        }
    }

    private fun showProposeSwapDialog(item: Listing) {
        val dialogBinding = DialogScheduleHandoverBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        val spots = viewModel.getHandoverSpots().map { "${it.name} (${it.zone})" }
        val spotAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, spots)
        spotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.dialogSpinnerSpot.adapter = spotAdapter

        // Default to user's preferred meetup spot if available
        val userPrefSpot = viewModel.user.value?.preferredMeetupSpot ?: item.preferredMeetupSpot
        val defaultIndex = viewModel.getHandoverSpots().indexOfFirst { it.name.contains(userPrefSpot, ignoreCase = true) }
        if (defaultIndex != -1) {
            dialogBinding.dialogSpinnerSpot.setSelection(defaultIndex)
        }

        dialogBinding.dialogBtnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogBtnConfirm.setOnClickListener {
            val selectedSpotIndex = dialogBinding.dialogSpinnerSpot.selectedItemPosition
            val spotName = viewModel.getHandoverSpots().getOrNull(selectedSpotIndex)?.name ?: userPrefSpot
            val dateTime = dialogBinding.dialogEtDateTime.text.toString().trim().ifEmpty { "Tomorrow, 2:30 PM" }
            val notes = dialogBinding.dialogEtNotes.text.toString().trim()

            viewModel.sendSwapProposal(
                listingId = item.id,
                spot = spotName,
                dateTime = dateTime,
                notes = notes
            )

            Toast.makeText(this, "Swap Proposal Sent!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()

            // Refresh chat messages
            val list = viewModel.getChatMessages(item.id).value ?: emptyList()
            chatAdapter.updateData(list)
            if (list.isNotEmpty()) {
                binding.rvMessages.smoothScrollToPosition(list.size - 1)
            }
        }

        dialog.show()
    }

    private fun shareChatTranscript(item: Listing) {
        val messages = viewModel.getChatMessages(item.id).value ?: emptyList()
        val transcript = StringBuilder().apply {
            append("=== SwapSiswa Secure Chat Transcript ===\n")
            append("Item: ${item.title}\n")
            append("Lister: ${item.listerName}\n\n")
            for (msg in messages) {
                if (msg.isSystemNotice) {
                    append("[Notice] ${msg.messageText}\n")
                } else if (msg.isProposal) {
                    append("[Swap Proposal]\n${msg.messageText}\n")
                } else {
                    append("${msg.senderName} (${msg.timestamp}): ${msg.messageText}\n")
                }
            }
            append("\nShared via SwapSiswa (UM WIA2007 / SDG 12)")
        }.toString()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "SwapSiswa Chat Transcript - ${item.title}")
            putExtra(Intent.EXTRA_TEXT, transcript)
        }
        startActivity(Intent.createChooser(intent, "Share Chat Transcript via"))
    }
}