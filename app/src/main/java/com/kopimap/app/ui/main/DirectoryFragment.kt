package com.kopimap.app.ui.main

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import com.kopimap.app.KopiMapApplication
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
    private lateinit var featuredAdapter: FeaturedCafeAdapter

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        } else {
            binding.tvLocationStatus.setText(R.string.location_inactive)
            Snackbar.make(binding.root, R.string.location_denied_info, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.fabAddCafe)
                .setAction(R.string.location_inactive) { requestLocationPermission() }
                .show()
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

        setupGreetingAndQuickBar()
        setupRecyclerViews()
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

    private fun setupGreetingAndQuickBar() {
        val app = requireActivity().application as KopiMapApplication
        val firstName = app.authRepository.getCurrentUser()?.name
            ?.trim()
            ?.substringBefore(" ")
            ?.ifBlank { getString(R.string.app_name) }
            ?: getString(R.string.app_name)
        binding.tvGreeting.text = getString(R.string.greeting_user, firstName)

        binding.btnQuickDirectory.setOnClickListener {
            binding.nestedScroll.smoothScrollTo(0, binding.tvSectionTitle.top)
        }
        binding.btnQuickMap.setOnClickListener {
            (activity as? MainActivity)?.openMapTab()
        }
        binding.btnQuickAdd.setOnClickListener {
            startActivity(Intent(requireContext(), CafeFormActivity::class.java))
        }
    }

    private fun setupRecyclerViews() {
        val openDetail: (CafeWithDistance) -> Unit = { item ->
            val intent = Intent(requireContext(), CafeDetailActivity::class.java).apply {
                putExtra(CafeDetailActivity.EXTRA_CAFE_ID, item.cafe.id)
                item.distanceKm?.let {
                    putExtra(CafeDetailActivity.EXTRA_DISTANCE_KM, it)
                }
            }
            startActivity(intent)
        }

        featuredAdapter = FeaturedCafeAdapter(openDetail)
        binding.rvFeatured.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvFeatured.adapter = featuredAdapter

        adapter = CafeAdapter(openDetail)
        binding.rvCafes.layoutManager = GridLayoutManager(requireContext(), 2)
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

        val categoryItems = listOf(
            Triple(binding.catAll, binding.ivCatAll to binding.tvCatAll, getString(R.string.filter_all)),
            Triple(binding.catCoffeeShop, binding.ivCatCoffeeShop to binding.tvCatCoffeeShop, getString(R.string.filter_coffee_shop)),
            Triple(binding.catRoastery, binding.ivCatRoastery to binding.tvCatRoastery, getString(R.string.filter_roastery)),
            Triple(binding.catCoworking, binding.ivCatCoworking to binding.tvCatCoworking, getString(R.string.filter_coworking)),
            Triple(binding.catBakery, binding.ivCatBakery to binding.tvCatBakery, getString(R.string.filter_bakery)),
            Triple(binding.catDessert, binding.ivCatDessert to binding.tvCatDessert, getString(R.string.filter_dessert))
        )

        fun updateCategorySelection(selectedCategory: String) {
            val activeIconColor = ContextCompat.getColor(requireContext(), R.color.kopi_on_secondary)
            val idleIconColor = MaterialColors.getColor(binding.root, com.google.android.material.R.attr.colorPrimary)
            val activeTextColor = MaterialColors.getColor(binding.root, com.google.android.material.R.attr.colorSecondary)
            val idleTextColor = MaterialColors.getColor(binding.root, com.google.android.material.R.attr.colorOnSurfaceVariant)

            categoryItems.forEach { (_, views, categoryName) ->
                val (iv, tv) = views
                val isSelected = categoryName == selectedCategory
                iv.setBackgroundResource(
                    if (isSelected) R.drawable.bg_cat_squircle_active else R.drawable.bg_cat_squircle_idle
                )
                ImageViewCompat.setImageTintList(
                    iv,
                    ColorStateList.valueOf(if (isSelected) activeIconColor else idleIconColor)
                )
                tv.setTextColor(if (isSelected) activeTextColor else idleTextColor)
                tv.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            }
        }

        categoryItems.forEach { (container, _, categoryName) ->
            container.setOnClickListener {
                viewModel.setCategory(categoryName)
                updateCategorySelection(categoryName)
            }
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
        viewModel.allCafes.observe(viewLifecycleOwner) { all ->
            binding.tvQuickTotal.text = getString(R.string.quick_total_value, all.size)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefresh.isRefreshing = loading
            binding.progressLoading.visibility =
                if (loading && adapter.currentList.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.filteredCafes.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val featured = items.sortedByDescending { it.cafe.rating }.take(4)
            featuredAdapter.submitList(featured)
            val showFeatured = featured.isNotEmpty()
            binding.tvFeaturedHeader.visibility = if (showFeatured) View.VISIBLE else View.GONE
            binding.rvFeatured.visibility = if (showFeatured) View.VISIBLE else View.GONE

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
                    Snackbar.make(binding.root, err, Snackbar.LENGTH_LONG)
                        .setAnchorView(binding.fabAddCafe)
                        .setAction(R.string.error_retry) { viewModel.refreshData() }
                        .show()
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
