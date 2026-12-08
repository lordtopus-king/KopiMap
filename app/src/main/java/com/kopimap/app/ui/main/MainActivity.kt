package com.kopimap.app.ui.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.kopimap.app.R
import com.kopimap.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val cafeViewModel: CafeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pastikan ViewModel terinisialisasi agar data tetap terjaga saat rotasi layar
        cafeViewModel.allCafes

        if (savedInstanceState == null) {
            switchFragment(DirectoryFragment(), TAG_DIRECTORY)
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_directory -> {
                    switchFragment(DirectoryFragment(), TAG_DIRECTORY)
                    true
                }
                R.id.nav_map -> {
                    switchFragment(MapFragment(), TAG_MAP)
                    true
                }
                R.id.nav_profile -> {
                    switchFragment(ProfileFragment(), TAG_PROFILE)
                    true
                }
                else -> false
            }
        }
    }

    fun openMapTab() {
        binding.bottomNavigation.selectedItemId = R.id.nav_map
    }

    private fun switchFragment(newFragment: Fragment, tag: String) {
        val current = supportFragmentManager.findFragmentByTag(tag)
        if (current != null && current.isVisible) return

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, current ?: newFragment, tag)
            .commit()
    }

    companion object {
        private const val TAG_DIRECTORY = "tag_directory"
        private const val TAG_MAP = "tag_map"
        private const val TAG_PROFILE = "tag_profile"
    }
}
