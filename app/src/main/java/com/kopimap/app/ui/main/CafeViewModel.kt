package com.kopimap.app.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.kopimap.app.KopiMapApplication
import com.kopimap.app.data.local.CafeEntity
import com.kopimap.app.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class CafeSortMode {
    NEAREST,
    HIGHEST_RATING,
    LATEST
}

data class CafeWithDistance(
    val cafe: CafeEntity,
    val distanceKm: Double?
)

class CafeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as KopiMapApplication
    private val cafeRepository = app.cafeRepository

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow("Semua")
    private val sortMode = MutableStateFlow(CafeSortMode.NEAREST)
    private val userLocation = MutableStateFlow<Pair<Double, Double>?>(null)

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    val allCafes: LiveData<List<CafeEntity>> = cafeRepository.observeAllCafes().asLiveData()

    val currentUserLocation: LiveData<Pair<Double, Double>?> = userLocation.asLiveData()

    val filteredCafes: LiveData<List<CafeWithDistance>> = combine(
        cafeRepository.observeAllCafes(),
        searchQuery,
        selectedCategory,
        sortMode,
        userLocation
    ) { cafes, query, category, sort, loc ->
        val cleanQuery = query.trim().lowercase()
        val filtered = cafes.filter { cafe ->
            val matchesCategory = category == "Semua" || cafe.category.equals(category, ignoreCase = true)
            val matchesQuery = cleanQuery.isEmpty() ||
                cafe.name.lowercase().contains(cleanQuery) ||
                cafe.address.lowercase().contains(cleanQuery) ||
                cafe.category.lowercase().contains(cleanQuery) ||
                cafe.description.lowercase().contains(cleanQuery)
            matchesCategory && matchesQuery
        }.map { cafe ->
            val distance = loc?.let { (uLat, uLng) ->
                LocationUtils.calculateDistanceKm(uLat, uLng, cafe.latitude, cafe.longitude)
            }
            CafeWithDistance(cafe, distance)
        }

        when (sort) {
            CafeSortMode.NEAREST -> filtered.sortedWith(
                compareBy<CafeWithDistance> { it.distanceKm ?: Double.MAX_VALUE }
                    .thenByDescending { it.cafe.rating }
            )
            CafeSortMode.HIGHEST_RATING -> filtered.sortedByDescending { it.cafe.rating }
            CafeSortMode.LATEST -> filtered.sortedByDescending { it.cafe.updatedAt }
        }
    }.asLiveData()

    init {
        refreshData()
    }

    fun refreshData() {
        _isLoading.value = true
        _errorMessage.value = null
        viewModelScope.launch {
            val result = cafeRepository.syncFromCloud()
            _isLoading.value = false
            result.onFailure { err ->
                _errorMessage.value = err.message
            }
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setCategory(category: String) {
        selectedCategory.value = category
    }

    fun setSortMode(mode: CafeSortMode) {
        sortMode.value = mode
    }

    fun updateUserLocation(latitude: Double, longitude: Double) {
        userLocation.value = latitude to longitude
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
