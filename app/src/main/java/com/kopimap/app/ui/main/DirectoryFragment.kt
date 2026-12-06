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
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.chip.Chip
import com.kopimap.app.R
import com.kopimap.app.databinding.FragmentDirectoryBinding
import com.kopimap.app.ui.detail.CafeDetailActivity
import com.kopimap.app.ui.form.CafeFormActivity
import com.kopimap.app.util.LocationUtils

class DirectoryFragment : Fragment() {

    private var _binding: FragmentDirectoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CafeViewModel by activityViewModels()
    private lateinit var adapter: CafeAdapter

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        } else {
            binding.tvLocationStatus.setText(R.string.location_inactive)
            Toast.makeText(requireContext(), R.string.location_denied_info, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDirectoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchAndFilters()
        setupLocationBanner()
        setupObservers()

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshData()
            if (LocationUtils.hasLocationPermission(requireContext())) {
                fetchCurrentLocation()
            }
        }

        binding.btnRetry.setOnClickListener {
            viewModel.refreshData()
        }

        binding.fabAddCafe.setOnClickListener {
            startActivity(Intent(requireContext(), CafeFormActivity::class.java))
        }

        if (LocationUtils.hasLocationPermission(requireContext())) {
            fetchCurrentLocation()
        } else {
            requestLocationPermission()
        }
    }

    private fun setupRecyclerView() {
        adapter = CafeAdapter { item ->
            val intent = Intent(requireContext(), CafeDetailActivity::class.java).apply {
                putExtra(CafeDetailActivity.EXTRA_CAFE_ID, item.cafe.id)
                item.distanceKm?.let {
                    putExtra(CafeDetailActivity.EXTRA_DISTANCE_KM, it)
                }
            }
            startActivity(intent)
        }
        binding.rvCafes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCafes.adapter = adapter
    }

    private fun setupSearchAndFilters() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query.orEmpty())
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })

        binding.chipGroupCategory.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId)
            viewModel.setCategory(chip?.text?.toString() ?: "Semua")
        }

        binding.chipGroupSort.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipSortNearest -> viewModel.setSortMode(CafeSortMode.NEAREST)
                R.id.chipSortRating -> viewModel.setSortMode(CafeSortMode.HIGHEST_RATING)
                R.id.chipSortLatest -> viewModel.setSortMode(CafeSortMode.LATEST)
            }
        }
    }

    private fun setupLocationBanner() {
        binding.cardLocationStatus.setOnClickListener {
            if (LocationUtils.hasLocationPermission(requireContext())) {
                fetchCurrentLocation()
            } else {
                requestLocationPermission()
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefresh.isRefreshing = loading
            binding.progressLoading.visibility =
                if (loading && adapter.currentList.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.filteredCafes.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val isEmpty = items.isEmpty() && viewModel.isLoading.value != true
            binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            if (items.isNotEmpty()) {
                binding.layoutError.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { err ->
            if (!err.isNullOrBlank()) {
                if (adapter.currentList.isEmpty()) {
                    binding.tvErrorMessage.text = err
                    binding.layoutError.visibility = View.VISIBLE
                } else {
                    Toast.makeText(requireContext(), err, Toast.LENGTH_LONG).show()
                }
                viewModel.clearError()
            }
        }

        viewModel.currentUserLocation.observe(viewLifecycleOwner) { loc ->
            binding.tvLocationStatus.setText(
                if (loc != null) R.string.location_active else R.string.location_inactive
            )
        }
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    @SuppressLint("MissingPermission")
    private fun fetchCurrentLocation() {
        val ctx = context ?: return
        if (!LocationUtils.hasLocationPermission(ctx)) return
        val client = LocationServices.getFusedLocationProviderClient(ctx)
        client.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                viewModel.updateUserLocation(location.latitude, location.longitude)
            } else {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                    .addOnSuccessListener { fresh ->
                        if (fresh != null) {
                            viewModel.updateUserLocation(fresh.latitude, fresh.longitude)
                        }
                    }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
