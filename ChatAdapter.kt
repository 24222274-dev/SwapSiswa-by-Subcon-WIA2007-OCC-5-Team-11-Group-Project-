package com.um.swapsiswa.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.um.swapsiswa.databinding.ItemChatMessageBinding
import com.um.swapsiswa.model.ChatMessage

class ChatAdapter(
    private var messages: List<ChatMessage>,
    private val currentUserId: String,
    private val listerId: String,
    private val onAcceptProposal: (ChatMessage) -> Unit,
    private val onRejectProposal: (ChatMessage) -> Unit,
    private val onCompleteProposal: (ChatMessage) -> Unit
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    fun updateData(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    inner class ChatViewHolder(private val binding: ItemChatMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ChatMessage) {
            val isMine = item.senderId == currentUserId

            when {
                item.isProposal -> {
                    binding.layoutProposalCard.visibility = View.VISIBLE
                    binding.layoutSystemNotice.visibility = View.GONE
                    binding.layoutMine.visibility = View.GONE
                    binding.layoutOther.visibility = View.GONE

                    binding.tvProposalDetails.text = item.messageText
                    val isLister = currentUserId == listerId

                    val statusRaw = item.messageText.lines().find { it.startsWith("Status:") }?.substringAfter("Status:")?.trim() ?: "Pending Lister Acceptance"
                    val statusText = "Status: $statusRaw"
                    binding.tvProposalStatus.text = statusText

                    val isPending = statusRaw.contains("Pending", ignoreCase = true)
                    val isAccepted = statusRaw.contains("Accepted", ignoreCase = true) || statusRaw.contains("Waiting for other", ignoreCase = true)
                    val isCompleted = statusRaw.contains("Completed", ignoreCase = true)
                    val isRejected = statusRaw.contains("Rejected", ignoreCase = true)

                    val listerDone = item.messageText.contains("ListerDone: true", ignoreCase = true)
                    val requesterDone = item.messageText.contains("RequesterDone: true", ignoreCase = true)
                    val requesterId = item.messageText.lines().find { it.startsWith("RequesterId:") }?.substringAfter("RequesterId:")?.trim() ?: ""

                    val myDone = if (isLister) listerDone else (currentUserId == requesterId && requesterDone)

                    if (isLister && isPending) {
                        binding.layoutProposalActions.visibility = View.VISIBLE
                        binding.btnAcceptProposal.visibility = View.VISIBLE
                        binding.btnRejectProposal.visibility = View.VISIBLE
                        binding.btnCompleteProposal.visibility = View.GONE
                    } else if (isAccepted && !isCompleted && !isRejected && !myDone) {
                        binding.layoutProposalActions.visibility = View.VISIBLE
                        binding.btnAcceptProposal.visibility = View.GONE
                        binding.btnRejectProposal.visibility = View.GONE
                        binding.btnCompleteProposal.visibility = View.VISIBLE
                    } else {
                        binding.layoutProposalActions.visibility = View.GONE
                    }

                    binding.btnAcceptProposal.setOnClickListener { onAcceptProposal(item) }
                    binding.btnRejectProposal.setOnClickListener { onRejectProposal(item) }
                    binding.btnCompleteProposal.setOnClickListener { onCompleteProposal(item) }
                }
                item.isSystemNotice -> {
                    binding.layoutProposalCard.visibility = View.GONE
                    binding.layoutSystemNotice.visibility = View.VISIBLE
                    binding.layoutMine.visibility = View.GONE
                    binding.layoutOther.visibility = View.GONE
                    binding.tvSystemNotice.text = item.messageText
                }
                isMine -> {
                    binding.layoutProposalCard.visibility = View.GONE
                    binding.layoutSystemNotice.visibility = View.GONE
                    binding.layoutMine.visibility = View.VISIBLE
                    binding.layoutOther.visibility = View.GONE
                    binding.tvTextMine.text = item.messageText
                    binding.tvTimeMine.text = item.timestamp
                }
                else -> {
                    binding.layoutProposalCard.visibility = View.GONE
                    binding.layoutSystemNotice.visibility = View.GONE
                    binding.layoutMine.visibility = View.GONE
                    binding.layoutOther.visibility = View.VISIBLE
                    binding.tvSenderOther.text = item.senderName
                    binding.tvTextOther.text = item.messageText
                    binding.tvTimeOther.text = item.timestamp
                }
            }
        }
    }
}