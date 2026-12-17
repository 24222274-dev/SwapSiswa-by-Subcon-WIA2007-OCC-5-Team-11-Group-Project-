package com.um.swapsiswa.ui.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.um.swapsiswa.R
import com.um.swapsiswa.databinding.ItemHandoverBinding
import com.um.swapsiswa.model.HandoverStatus
import com.um.swapsiswa.model.HandoverTransaction

class HandoverAdapter(
    private var handovers: List<HandoverTransaction>,
    private val onCompleteClick: (HandoverTransaction) -> Unit
) : RecyclerView.Adapter<HandoverAdapter.HandoverViewHolder>() {

    fun updateData(newHandovers: List<HandoverTransaction>) {
        handovers = newHandovers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HandoverViewHolder {
        val binding = ItemHandoverBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HandoverViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HandoverViewHolder, position: Int) {
        holder.bind(handovers[position])
    }

    override fun getItemCount(): Int = handovers.size

    inner class HandoverViewHolder(private val binding: ItemHandoverBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HandoverTransaction) {
            val context = binding.root.context
            binding.tvHandoverItemTitle.text = item.itemTitle
            binding.tvHandoverDateTime.text = item.scheduledDateTime
            binding.tvHandoverSpot.text = "Meetup Spot: ${item.meetupSpot}"
            binding.tvHandoverListerRequester.text = "Lister: ${item.listerName} • Requester: ${item.requesterName}"

            binding.tvHandoverStatus.text = item.status.displayName
            when (item.status) {
                HandoverStatus.REQUESTED -> {
                    binding.tvHandoverStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_requested_bg))
                    binding.tvHandoverStatus.setTextColor(ContextCompat.getColor(context, R.color.status_requested_text))
                    binding.btnCompleteHandover.visibility = View.VISIBLE
                    binding.btnCompleteHandover.text = "Confirm Handover Completed"
                }
                HandoverStatus.MEETUP_SCHEDULED -> {
                    binding.tvHandoverStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_scheduled_bg))
                    binding.tvHandoverStatus.setTextColor(ContextCompat.getColor(context, R.color.status_scheduled_text))
                    binding.btnCompleteHandover.visibility = View.VISIBLE
                    binding.btnCompleteHandover.text = "Mark as Handover Completed"
                }
                HandoverStatus.COMPLETED -> {
                    binding.tvHandoverStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_completed_bg))
                    binding.tvHandoverStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed_text))
                    binding.btnCompleteHandover.visibility = View.GONE
                }
                HandoverStatus.CANCELLED -> {
                    binding.tvHandoverStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.slate_200))
                    binding.tvHandoverStatus.setTextColor(ContextCompat.getColor(context, R.color.slate_600))
                    binding.btnCompleteHandover.visibility = View.GONE
                }
            }

            binding.btnCompleteHandover.setOnClickListener {
                onCompleteClick(item)
            }
        }
    }
}