package com.kopimap.app.ui.detail

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.kopimap.app.KopiMapApplication
import com.kopimap.app.R
import com.kopimap.app.data.local.CafeEntity
import com.kopimap.app.databinding.ActivityCafeDetailBinding
import com.kopimap.app.ui.form.CafeFormActivity
import com.kopimap.app.util.LocationUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class CafeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCafeDetailBinding
    private var currentCafe: CafeEntity? = null
    private var distanceKm: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCafeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val cafeId = intent.getStringExtra(EXTRA_CAFE_ID)
        if (cafeId.isNullOrBlank()) {
            finish()
            return
        }
        if (intent.hasExtra(EXTRA_DISTANCE_KM)) {
            distanceKm = intent.getDoubleExtra(EXTRA_DISTANCE_KM, -1.0).takeIf { it >= 0.0 }
        }

        setupToolbar()
        observeCafe(cafeId)

        binding.btnOpenMaps.setOnClickListener {
            val cafe = currentCafe ?: return@setOnClickListener
            openDirectionsInMaps(cafe)
        }

        binding.btnDownloadCafe.setOnClickListener {
            val cafe = currentCafe ?: return@setOnClickListener
            downloadCafePhoto(cafe)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.inflateMenu(R.menu.menu_cafe_detail)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            val cafe = currentCafe ?: return@setOnMenuItemClickListener false
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    val intent = Intent(this, CafeFormActivity::class.java).apply {
                        putExtra(CafeFormActivity.EXTRA_CAFE_ID, cafe.id)
                    }
                    startActivity(intent)
                    true
                }
                R.id.action_delete -> {
                    showDeleteConfirmation(cafe)
                    true
                }
                else -> false
            }
        }
    }

    private fun observeCafe(cafeId: String) {
        val repo = (application as KopiMapApplication).cafeRepository
        lifecycleScope.launch {
            repo.observeCafeById(cafeId).collectLatest { cafe ->
                if (cafe == null) {
                    finish()
                    return@collectLatest
                }
                currentCafe = cafe
                bindCafe(cafe)
            }
        }
    }

    private fun bindCafe(cafe: CafeEntity) {
        binding.tvDetailCategory.text = cafe.category
        binding.tvDetailWifi.setText(
            if (cafe.hasWifi) R.string.wifi_available else R.string.wifi_unavailable
        )
        binding.tvDetailRating.text = String.format(Locale.getDefault(), "★ %.1f", cafe.rating)
        binding.tvDetailName.text = cafe.name
        binding.tvDetailDistance.text = distanceKm?.let {
            LocationUtils.formatDistance(it)
        } ?: getString(R.string.distance_unknown)
        binding.tvDetailAddress.text = cafe.address
        binding.tvDetailHours.text = cafe.openHours
        binding.tvDetailPrice.text = cafe.priceRange
        binding.tvDetailCoords.text = String.format(
            Locale.getDefault(),
            "%.5f, %.5f",
            cafe.latitude,
            cafe.longitude
        )
        binding.tvDetailDesc.text = cafe.description

        if (cafe.photoUri.isNotBlank()) {
            binding.ivDetailPlaceholder.visibility = View.GONE
            val model: Any = if (cafe.photoUri.startsWith("http")) {
                cafe.photoUri
            } else {
                Uri.parse(cafe.photoUri)
            }
            Glide.with(this)
                .load(model)
                .centerCrop()
                .into(binding.ivDetailPhoto)
        } else {
            Glide.with(this).clear(binding.ivDetailPhoto)
            binding.ivDetailPhoto.setImageDrawable(null)
            binding.ivDetailPlaceholder.visibility = View.VISIBLE
        }
    }

    private fun showDeleteConfirmation(cafe: CafeEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_message, cafe.name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                deleteCafe(cafe.id)
            }
            .show()
    }

    private fun deleteCafe(cafeId: String) {
        val repo = (application as KopiMapApplication).cafeRepository
        lifecycleScope.launch {
            val result = repo.deleteCafe(cafeId)
            result.onSuccess {
                Toast.makeText(this@CafeDetailActivity, R.string.msg_cafe_deleted, Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { err ->
                Toast.makeText(this@CafeDetailActivity, err.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openDirectionsInMaps(cafe: CafeEntity) {
        val uri = Uri.parse(
            "geo:${cafe.latitude},${cafe.longitude}?q=${cafe.latitude},${cafe.longitude}(${Uri.encode(cafe.name)})"
        )
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val webUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${cafe.latitude},${cafe.longitude}"
            )
            try {
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
                Toast.makeText(this, R.string.msg_no_maps_app, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun downloadCafePhoto(cafe: CafeEntity) {
        if (cafe.photoUri.startsWith("http://") || cafe.photoUri.startsWith("https://")) {
            try {
                val safeName = cafe.name.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val request = DownloadManager.Request(Uri.parse(cafe.photoUri))
                    .setTitle(cafe.name)
                    .setDescription(getString(R.string.detail_download_photo))
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        "KopiMap_${safeName}.jpg"
                    )
                val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(request)
                Snackbar.make(binding.root, R.string.msg_download_started, Snackbar.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    getString(R.string.msg_download_failed, e.localizedMessage ?: "Error"),
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                this,
                getString(R.string.msg_download_failed, "Foto kafe belum tersedia secara online"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    companion object {
        const val EXTRA_CAFE_ID = "extra_cafe_id"
        const val EXTRA_DISTANCE_KM = "extra_distance_km"
    }
}
