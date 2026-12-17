package com.um.swapsiswa.ui.adapters

import android.content.res.ColorStateList
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.um.swapsiswa.R
import com.um.swapsiswa.databinding.ItemListingBinding
import com.um.swapsiswa.model.ExchangeMode
import com.um.swapsiswa.model.ItemCondition
import com.um.swapsiswa.model.Listing

class ListingAdapter(
    private var listings: List<Listing>,
    private val onItemClick: (Listing) -> Unit,
    private val onSaveClick: (Listing) -> Unit
) : RecyclerView.Adapter<ListingAdapter.ListingViewHolder>() {

    fun updateData(newListings: List<Listing>) {
        listings = newListings
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListingViewHolder {
        val binding = ItemListingBinding.inflate(android.view.LayoutInflater.from(parent.context), parent, false)
        return ListingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListingViewHolder, position: Int) {
        holder.bind(listings[position])
    }

    override fun getItemCount(): Int = listings.size

    inner class ListingViewHolder(private val binding: ItemListingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Listing) {
            val context = binding.root.context
            binding.tvTitle.text = item.title
            binding.tvPriceOrTarget.text = item.priceOrSwapTarget
            binding.tvDescription.text = item.description
            binding.tvListerInfo.text = "${item.listerName} • ${item.listerCollege} (${item.listerFaculty})"
            binding.tvMeetupZone.text = item.campusZone

            if (item.imageUriStr.isNotBlank()) {
                binding.ivItemPhoto.visibility = View.VISIBLE
                try {
                    binding.ivItemPhoto.setImageURI(Uri.parse(item.imageUriStr))
                } catch (e: Exception) {
                    binding.ivItemPhoto.visibility = View.GONE
                }
            } else {
                binding.ivItemPhoto.visibility = View.GONE
            }

            // Badges styling
            binding.tvExchangeModeBadge.text = item.exchangeMode.displayName
            when (item.exchangeMode) {
                ExchangeMode.FREE -> {
                    binding.tvExchangeModeBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_free_bg))
                    binding.tvExchangeModeBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_free_text))
                }
                ExchangeMode.SWAP -> {
                    binding.tvExchangeModeBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_swap_bg))
                    binding.tvExchangeModeBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_swap_text))
                }
                ExchangeMode.LOW_COST -> {
                    binding.tvExchangeModeBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_lowcost_bg))
                    binding.tvExchangeModeBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_lowcost_text))
                }
            }

            binding.tvConditionBadge.text = item.condition.displayName
            when (item.condition) {
                ItemCondition.LIKE_NEW -> {
                    binding.tvConditionBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_like_new_bg))
                    binding.tvConditionBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_like_new_text))
                }
                ItemCondition.GOOD -> {
                    binding.tvConditionBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_good_bg))
                    binding.tvConditionBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_good_text))
                }
                ItemCondition.FAIR -> {
                    binding.tvConditionBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.badge_fair_bg))
                    binding.tvConditionBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_fair_text))
                }
            }

            // Save/Wishlist icon tint
            val tintColor = if (item.isSaved) ContextCompat.getColor(context, R.color.teal_secondary) else ContextCompat.getColor(context, R.color.slate_400)
            binding.btnSave.setColorFilter(tintColor)

            binding.btnSave.setOnClickListener {
                onSaveClick(item)
            }

            binding.cardListing.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}