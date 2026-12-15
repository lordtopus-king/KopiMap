package com.kopimap.app.ui.main

import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.kopimap.app.KopiMapApplication
import com.kopimap.app.R
import com.kopimap.app.data.local.CafeEntity
import com.kopimap.app.databinding.FragmentProfileBinding
import com.kopimap.app.ui.auth.LoginActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CafeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as KopiMapApplication
        val user = app.authRepository.getCurrentUser()

        binding.tvUserName.text = user?.name?.ifBlank { "Pengguna KopiMap" } ?: "Pengguna KopiMap"
        binding.tvUserEmail.text = user?.email.orEmpty()
        binding.tvStorageMode.setText(
            if (app.cafeRepository.isCloudSyncEnabled()) {
                R.string.auth_mode_cloud
            } else {
                R.string.auth_mode_local
            }
        )

        viewModel.allCafes.observe(viewLifecycleOwner) { cafes ->
            binding.tvTotalCafes.text = cafes.size.toString()
        }

        binding.switchDarkMode.isChecked = app.sessionManager.isDarkModeEnabled()
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            app.sessionManager.setDarkModeEnabled(isChecked)
        }

        binding.btnSync.setOnClickListener {
            viewModel.refreshData()
            Snackbar.make(binding.root, R.string.msg_sync_done, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnDownloadCsv.setOnClickListener {
            val cafes = viewModel.allCafes.value.orEmpty()
            downloadCafesAsCsv(cafes)
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.profile_logout) { _, _ ->
                    app.authRepository.logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                }
                .show()
        }
    }

    private fun downloadCafesAsCsv(cafes: List<CafeEntity>) {
        if (cafes.isEmpty()) {
            Snackbar.make(binding.root, R.string.empty_cafe_title, Snackbar.LENGTH_SHORT).show()
            return
        }
        val fileName = "KopiMap_Direktori_Kafe.csv"
        viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = buildString {
                        appendLine("Nama,Kategori,Alamat,Latitude,Longitude,Jam Buka,Kisaran Harga,Rating,WiFi")
                        cafes.forEach { c ->
                            fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
                            appendLine(
                                "${esc(c.name)},${esc(c.category)},${esc(c.address)},${c.latitude},${c.longitude},${esc(c.openHours)},${esc(c.priceRange)},${c.rating},${if (c.hasWifi) "Ya" else "Tidak"}"
                            )
                        }
                    }
                    val ctx = requireContext()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                            put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        }
                        val uri = ctx.contentResolver.insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            values
                        ) ?: throw IllegalStateException("Gagal membuat file di Downloads")
                        ctx.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    } else {
                        val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: ctx.filesDir
                        File(dir, fileName).writeText(csv, Charsets.UTF_8)
                    }
                }
            }
            if (_binding == null) return@launch
            result.onSuccess {
                Snackbar.make(
                    binding.root,
                    getString(R.string.msg_download_saved, fileName),
                    Snackbar.LENGTH_LONG
                ).show()
            }.onFailure { err ->
                Snackbar.make(
                    binding.root,
                    getString(R.string.msg_download_failed, err.localizedMessage ?: "Error"),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
