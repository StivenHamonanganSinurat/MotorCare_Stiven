package com.motorcare.app.ui.service

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.data.local.entity.ServiceRecord
import com.motorcare.app.databinding.FragmentServiceHistoryBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.PreferenceManager
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class ServiceHistoryFragment : Fragment() {

    private var _binding: FragmentServiceHistoryBinding? = null
    private val binding get() = _binding!!

    private val prefManager: PreferenceManager by inject()
    private var motorId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiceHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            motorId = prefManager.selectedMotorId.first()
            if (motorId > 0) {
                setupHistory(motorId)
            } else {
                requireContext().showToast("Silakan pilih motor terlebih dahulu")
            }
        }
    }

    private fun setupHistory(motorId: Int) {
        val viewModel: ServiceHistoryViewModel by viewModel { parametersOf(motorId) }
        
        val adapter = ServiceHistoryAdapter(
            onItemClick = { record ->
                val intent = Intent(requireContext(), ServiceDetailActivity::class.java).apply {
                    putExtra(Constants.EXTRA_SERVICE_ID, record.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { record ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Riwayat")
                    .setMessage("Apakah Anda yakin ingin menghapus catatan servis ini?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteService(record)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvServices.adapter = adapter

        binding.fabAddService.setOnClickListener {
            val intent = Intent(requireContext(), AddServiceActivity::class.java).apply {
                putExtra(Constants.EXTRA_MOTOR_ID, motorId)
            }
            startActivity(intent)
        }

        collectFlow(viewModel.uiState) { state ->
            if (!state.isLoading) {
                adapter.submitList(state.services)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
