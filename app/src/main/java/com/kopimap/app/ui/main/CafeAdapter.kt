package com.kopimap.app.ui.main

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kopimap.app.R
import com.kopimap.app.databinding.ItemCafeBinding
import com.kopimap.app.util.LocationUtils
import java.util.Locale

class CafeAdapter(
    private val onCafeClick: (CafeWithDistance) -> Unit
) : ListAdapter<CafeWithDistance, CafeAdapter.CafeViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CafeViewHolder {
        val binding = ItemCafeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CafeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CafeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CafeViewHolder(
        private val binding: ItemCafeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CafeWithDistance) {
            val cafe = item.cafe
            val context = binding.root.context

            binding.tvCategory.text = cafe.category
            binding.tvCafeName.text = cafe.name
            binding.tvAddress.text = cafe.address
            binding.tvRating.text = String.format(Locale.getDefault(), "%.1f", cafe.rating)
            binding.tvPriceAndHours.text = cafe.priceRange
            val wifiLabel = if (cafe.hasWifi) {
                context.getString(R.string.wifi_available)
            } else {
                context.getString(R.string.wifi_unavailable)
            }
            binding.tvWifiBadge.text = "• $wifiLabel"
            binding.tvDistance.text = item.distanceKm?.let {
                LocationUtils.formatDistance(it)
            } ?: context.getString(R.string.distance_unknown)

            if (cafe.photoUri.isNotBlank()) {
                binding.ivPlaceholderIcon.visibility = View.GONE
                val model: Any = if (cafe.photoUri.startsWith("http")) {
                    cafe.photoUri
                } else {
                    Uri.parse(cafe.photoUri)
                }
                Glide.with(context)
                    .load(model)
                    .centerCrop()
                    .into(binding.ivCafePhoto)
            } else {
                Glide.with(context).clear(binding.ivCafePhoto)
                binding.ivCafePhoto.setImageDrawable(null)
                binding.ivPlaceholderIcon.visibility = View.VISIBLE
            }

            binding.root.setOnClickListener { onCafeClick(item) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CafeWithDistance>() {
            override fun areItemsTheSame(
                oldItem: CafeWithDistance,
                newItem: CafeWithDistance
            ): Boolean = oldItem.cafe.id == newItem.cafe.id

            override fun areContentsTheSame(
                oldItem: CafeWithDistance,
                newItem: CafeWithDistance
            ): Boolean = oldItem == newItem
        }
    }
}
