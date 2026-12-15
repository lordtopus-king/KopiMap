package com.kopimap.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.kopimap.app.KopiMapApplication
import com.kopimap.app.R
import com.kopimap.app.databinding.FragmentProfileBinding
import com.kopimap.app.ui.auth.LoginActivity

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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
