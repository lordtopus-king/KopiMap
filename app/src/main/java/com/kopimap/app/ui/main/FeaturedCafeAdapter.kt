package com.kopimap.app.ui.main

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kopimap.app.databinding.ItemCafeFeaturedBinding
import com.kopimap.app.util.LocationUtils
import java.util.Locale

class FeaturedCafeAdapter(
    private val onCafeClick: (CafeWithDistance) -> Unit
) : ListAdapter<CafeWithDistance, FeaturedCafeAdapter.FeaturedViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val binding = ItemCafeFeaturedBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FeaturedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FeaturedViewHolder(
        private val binding: ItemCafeFeaturedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CafeWithDistance) {
            val cafe = item.cafe
            val context = binding.root.context

            binding.tvFeaturedCategory.text = cafe.category
            binding.tvFeaturedRating.text = String.format(Locale.getDefault(), "%.1f", cafe.rating)
            binding.tvFeaturedName.text = cafe.name
            val dist = item.distanceKm?.let { "${LocationUtils.formatDistance(it)}  •  " }.orEmpty()
            binding.tvFeaturedMeta.text = "$dist${cafe.priceRange}  •  ${cafe.openHours}"

            if (cafe.photoUri.isNotBlank()) {
                val model: Any = if (cafe.photoUri.startsWith("http")) {
                    cafe.photoUri
                } else {
                    Uri.parse(cafe.photoUri)
                }
                Glide.with(context)
                    .load(model)
                    .centerCrop()
                    .into(binding.ivFeaturedPhoto)
            } else {
                Glide.with(context).clear(binding.ivFeaturedPhoto)
                binding.ivFeaturedPhoto.setImageDrawable(null)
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
