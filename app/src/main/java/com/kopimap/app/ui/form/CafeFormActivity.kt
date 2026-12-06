package com.kopimap.app.ui.form

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.kopimap.app.KopiMapApplication
import com.kopimap.app.R
import com.kopimap.app.data.local.CafeEntity
import com.kopimap.app.databinding.ActivityCafeFormBinding
import com.kopimap.app.util.LocationUtils
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class CafeFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCafeFormBinding
    private var editingCafe: CafeEntity? = null
    private var selectedPhotoUri: String = ""

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            selectedPhotoUri = uri.toString()
            Glide.with(this).load(uri).centerCrop().into(binding.ivPreviewPhoto)
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fillCurrentGps()
        } else {
            Toast.makeText(this, R.string.location_denied_info, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCafeFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDropdowns()

        val cafeId = intent.getStringExtra(EXTRA_CAFE_ID)
        if (!cafeId.isNullOrBlank()) {
            loadCafeForEdit(cafeId)
        } else {
            binding.etRating.setText("4.5")
            binding.etOpenHours.setText("08:00 - 22:00")
        }

        binding.btnPickPhoto.setOnClickListener {
            pickPhotoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.btnUseGps.setOnClickListener {
            if (LocationUtils.hasLocationPermission(this)) {
                fillCurrentGps()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDropdowns() {
        val categories = listOf(
            getString(R.string.filter_coffee_shop),
            getString(R.string.filter_roastery),
            getString(R.string.filter_coworking),
            getString(R.string.filter_bakery),
            getString(R.string.filter_dessert)
        )
        val priceRanges = listOf(
            "$ (< 25rb)",
            "$$ (25rb - 50rb)",
            "$$$ (> 50rb)"
        )

        binding.actvCategory.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        )
        binding.actvPrice.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, priceRanges)
        )
        binding.actvCategory.setText(categories.first(), false)
        binding.actvPrice.setText(priceRanges[1], false)
    }

    private fun loadCafeForEdit(cafeId: String) {
        val repo = (application as KopiMapApplication).cafeRepository
        lifecycleScope.launch {
            val cafe = repo.getCafeById(cafeId) ?: return@launch
            editingCafe = cafe
            binding.toolbar.setTitle(R.string.form_title_edit)
            binding.btnSave.setText(R.string.btn_update_cafe)

            binding.etName.setText(cafe.name)
            binding.actvCategory.setText(cafe.category, false)
            binding.etAddress.setText(cafe.address)
            binding.etOpenHours.setText(cafe.openHours)
            binding.actvPrice.setText(cafe.priceRange, false)
            binding.etRating.setText(String.format(Locale.US, "%.1f", cafe.rating))
            binding.etLat.setText(cafe.latitude.toString())
            binding.etLng.setText(cafe.longitude.toString())
            binding.switchWifi.isChecked = cafe.hasWifi
            binding.etDesc.setText(cafe.description)

            selectedPhotoUri = cafe.photoUri
            if (cafe.photoUri.isNotBlank()) {
                val model: Any = if (cafe.photoUri.startsWith("http")) {
                    cafe.photoUri
                } else {
                    Uri.parse(cafe.photoUri)
                }
                Glide.with(this@CafeFormActivity)
                    .load(model)
                    .centerCrop()
                    .into(binding.ivPreviewPhoto)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fillCurrentGps() {
        val client = LocationServices.getFusedLocationProviderClient(this)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    binding.etLat.setText(String.format(Locale.US, "%.6f", location.latitude))
                    binding.etLng.setText(String.format(Locale.US, "%.6f", location.longitude))
                    Toast.makeText(this, R.string.msg_gps_filled, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.msg_gps_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, R.string.msg_gps_failed, Toast.LENGTH_SHORT).show()
            }
    }

    private fun validateAndSave() {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val category = binding.actvCategory.text?.toString()?.trim().orEmpty()
        val address = binding.etAddress.text?.toString()?.trim().orEmpty()
        val openHours = binding.etOpenHours.text?.toString()?.trim().orEmpty()
        val priceRange = binding.actvPrice.text?.toString()?.trim().orEmpty()
        val ratingStr = binding.etRating.text?.toString()?.trim().orEmpty()
        val latStr = binding.etLat.text?.toString()?.trim().orEmpty()
        val lngStr = binding.etLng.text?.toString()?.trim().orEmpty()
        val desc = binding.etDesc.text?.toString()?.trim().orEmpty()

        listOf(
            binding.tilName, binding.tilCategory, binding.tilAddress,
            binding.tilOpenHours, binding.tilPrice, binding.tilRating,
            binding.tilLat, binding.tilLng, binding.tilDesc
        ).forEach { it.error = null }

        var valid = true
        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.err_field_required)
            valid = false
        }
        if (category.isEmpty()) {
            binding.tilCategory.error = getString(R.string.err_field_required)
            valid = false
        }
        if (address.isEmpty()) {
            binding.tilAddress.error = getString(R.string.err_field_required)
            valid = false
        }
        if (openHours.isEmpty()) {
            binding.tilOpenHours.error = getString(R.string.err_field_required)
            valid = false
        }
        if (priceRange.isEmpty()) {
            binding.tilPrice.error = getString(R.string.err_field_required)
            valid = false
        }

        val rating = ratingStr.toFloatOrNull()
        if (rating == null || rating < 1.0f || rating > 5.0f) {
            binding.tilRating.error = getString(R.string.err_rating_invalid)
            valid = false
        }

        val lat = latStr.toDoubleOrNull()
        if (lat == null || lat < -90.0 || lat > 90.0) {
            binding.tilLat.error = getString(R.string.err_lat_invalid)
            valid = false
        }

        val lng = lngStr.toDoubleOrNull()
        if (lng == null || lng < -180.0 || lng > 180.0) {
            binding.tilLng.error = getString(R.string.err_lng_invalid)
            valid = false
        }

        if (desc.isEmpty()) {
            binding.tilDesc.error = getString(R.string.err_field_required)
            valid = false
        }

        if (!valid) return

        val app = application as KopiMapApplication
        val currentEmail = app.authRepository.getCurrentUser()?.email.orEmpty()
        val cafe = CafeEntity(
            id = editingCafe?.id ?: UUID.randomUUID().toString(),
            name = name,
            category = category,
            address = address,
            latitude = lat!!,
            longitude = lng!!,
            openHours = openHours,
            priceRange = priceRange,
            rating = rating!!,
            hasWifi = binding.switchWifi.isChecked,
            description = desc,
            photoUri = selectedPhotoUri,
            createdBy = editingCafe?.createdBy ?: currentEmail,
            updatedAt = System.currentTimeMillis()
        )

        binding.btnSave.isEnabled = false
        lifecycleScope.launch {
            val result = app.cafeRepository.saveCafe(cafe)
            binding.btnSave.isEnabled = true
            result.onSuccess {
                Toast.makeText(this@CafeFormActivity, R.string.msg_cafe_saved, Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { err ->
                Toast.makeText(this@CafeFormActivity, err.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        const val EXTRA_CAFE_ID = "extra_cafe_id"
    }
}
