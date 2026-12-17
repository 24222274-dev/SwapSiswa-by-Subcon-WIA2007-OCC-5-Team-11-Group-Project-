package com.um.swapsiswa.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.um.swapsiswa.databinding.ItemChatPreviewBinding
import com.um.swapsiswa.model.Listing

data class ChatPreviewItem(
    val listing: Listing,
    val partnerName: String,
    val lastMessage: String,
    val timeStr: String
)

class ChatPreviewAdapter(
    private var chatPreviews: List<ChatPreviewItem>,
    private val onItemClick: (ChatPreviewItem) -> Unit
) : RecyclerView.Adapter<ChatPreviewAdapter.ChatPreviewViewHolder>() {

    fun updateData(newList: List<ChatPreviewItem>) {
        chatPreviews = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatPreviewViewHolder {
        val binding = ItemChatPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatPreviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatPreviewViewHolder, position: Int) {
        holder.bind(chatPreviews[position])
    }

    override fun getItemCount(): Int = chatPreviews.size

    inner class ChatPreviewViewHolder(private val binding: ItemChatPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ChatPreviewItem) {
            binding.tvChatListerName.text = "${item.partnerName} • ${item.listing.title}"
            binding.tvLastMessage.text = item.lastMessage
            binding.tvLastTime.text = item.timeStr

            binding.cardChatPreview.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}