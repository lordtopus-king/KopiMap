package com.kopimap.app.ui.main

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.kopimap.app.R
import com.kopimap.app.data.local.CafeEntity
import com.kopimap.app.databinding.FragmentMapBinding
import com.kopimap.app.ui.detail.CafeDetailActivity
import com.kopimap.app.util.LocationUtils
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CafeViewModel by activityViewModels()
    private var selectedCafe: CafeEntity? = null
    private var selectedDistanceKm: Double? = null
    private var hasCenteredOnce = false

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchAndCenterUserLocation()
        } else {
            Toast.makeText(requireContext(), R.string.location_denied_info, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(12.5)
            controller.setCenter(GeoPoint(-6.2297, 106.8295))
        }

        binding.fabMyLocation.setOnClickListener {
            if (LocationUtils.hasLocationPermission(requireContext())) {
                fetchAndCenterUserLocation()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnOpenDetail.setOnClickListener {
            val cafe = selectedCafe ?: return@setOnClickListener
            val intent = Intent(requireContext(), CafeDetailActivity::class.java).apply {
                putExtra(CafeDetailActivity.EXTRA_CAFE_ID, cafe.id)
                selectedDistanceKm?.let {
                    putExtra(CafeDetailActivity.EXTRA_DISTANCE_KM, it)
                }
            }
            startActivity(intent)
        }

        viewModel.allCafes.observe(viewLifecycleOwner) { cafes ->
            renderMarkers(cafes, viewModel.currentUserLocation.value)
        }

        viewModel.currentUserLocation.observe(viewLifecycleOwner) { loc ->
            renderMarkers(viewModel.allCafes.value.orEmpty(), loc)
            if (loc != null && !hasCenteredOnce) {
                hasCenteredOnce = true
                binding.mapView.controller.animateTo(GeoPoint(loc.first, loc.second))
            }
        }
    }

    private fun renderMarkers(cafes: List<CafeEntity>, userLoc: Pair<Double, Double>?) {
        val map = binding.mapView
        map.overlays.clear()

        // Marker lokasi pengguna jika GPS aktif
        if (userLoc != null) {
            val userMarker = Marker(map).apply {
                position = GeoPoint(userLoc.first, userLoc.second)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = getString(R.string.map_my_location)
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_my_location)
            }
            map.overlays.add(userMarker)
        }

        // Marker untuk setiap kafe
        cafes.forEach { cafe ->
            val distance = userLoc?.let { (uLat, uLng) ->
                LocationUtils.calculateDistanceKm(uLat, uLng, cafe.latitude, cafe.longitude)
            }
            val marker = Marker(map).apply {
                position = GeoPoint(cafe.latitude, cafe.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = cafe.name
                snippet = cafe.category
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_location)
                setOnMarkerClickListener { _, _ ->
                    showSelectedCafe(cafe, distance)
                    map.controller.animateTo(position)
                    true
                }
            }
            map.overlays.add(marker)
        }

        if (!hasCenteredOnce && userLoc == null && cafes.isNotEmpty()) {
            hasCenteredOnce = true
            val first = cafes.first()
            map.controller.setCenter(GeoPoint(first.latitude, first.longitude))
        }

        map.invalidate()
    }

    private fun showSelectedCafe(cafe: CafeEntity, distanceKm: Double?) {
        selectedCafe = cafe
        selectedDistanceKm = distanceKm
        binding.tvMapHint.visibility = View.GONE
        binding.groupCafeInfo.visibility = View.VISIBLE
        binding.tvSelectedName.text = cafe.name
        val distText = distanceKm?.let { " • ${LocationUtils.formatDistance(it)}" }.orEmpty()
        binding.tvSelectedMeta.text = String.format(
            Locale.getDefault(),
            "%s • ★ %.1f%s",
            cafe.category,
            cafe.rating,
            distText
        )
        binding.tvSelectedAddress.text = cafe.address
    }

    @SuppressLint("MissingPermission")
    private fun fetchAndCenterUserLocation() {
        val ctx = context ?: return
        if (!LocationUtils.hasLocationPermission(ctx)) return
        val client = LocationServices.getFusedLocationProviderClient(ctx)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.updateUserLocation(location.latitude, location.longitude)
                    binding.mapView.controller.animateTo(
                        GeoPoint(location.latitude, location.longitude)
                    )
                    binding.mapView.controller.setZoom(14.5)
                } else {
                    Toast.makeText(ctx, R.string.msg_gps_failed, Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
