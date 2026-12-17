package com.um.swapsiswa.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.um.swapsiswa.ai.AiSwapMatchResult
import com.um.swapsiswa.databinding.ItemAiMatchBinding

class AiMatchAdapter(
    private var matches: List<AiSwapMatchResult>,
    private val onItemClick: (AiSwapMatchResult) -> Unit
) : RecyclerView.Adapter<AiMatchAdapter.AiMatchViewHolder>() {

    fun updateData(newMatches: List<AiSwapMatchResult>) {
        matches = newMatches
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AiMatchViewHolder {
        val binding = ItemAiMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AiMatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AiMatchViewHolder, position: Int) {
        holder.bind(matches[position])
    }

    override fun getItemCount(): Int = matches.size

    inner class AiMatchViewHolder(private val binding: ItemAiMatchBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AiSwapMatchResult) {
            binding.tvMatchScore.text = "${item.compatibilityScorePercent}% AI Match"
            binding.tvMatchCategory.text = item.listing.category.displayName
            binding.tvMatchTitle.text = item.listing.title
            binding.tvMatchReason.text = item.matchReason
            binding.tvMatchSpot.text = "Spot: ${item.recommendedMeetupSpot}"
            binding.tvMatchMode.text = item.listing.exchangeMode.displayName

            binding.cardAiMatch.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}