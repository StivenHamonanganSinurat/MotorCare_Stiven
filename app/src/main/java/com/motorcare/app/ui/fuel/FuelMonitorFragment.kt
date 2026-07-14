package com.motorcare.app.ui.fuel

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.databinding.FragmentFuelMonitorBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.PreferenceManager
import com.motorcare.app.util.Constants
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class FuelMonitorFragment : Fragment() {

    private var _binding: FragmentFuelMonitorBinding? = null
    private val binding get() = _binding!!

    private val prefManager: PreferenceManager by inject()
    private var motorId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFuelMonitorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            motorId = prefManager.selectedMotorId.first()
            if (motorId > 0) {
                setupFuelMonitor(motorId)
            } else {
                requireContext().showToast("Silakan pilih motor terlebih dahulu")
            }
        }
    }

    private fun setupFuelMonitor(motorId: Int) {
        val viewModel: FuelMonitorViewModel by viewModel { parametersOf(motorId) }

        val adapter = FuelHistoryAdapter { record ->
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus BBM")
                .setMessage("Apakah Anda yakin ingin menghapus catatan pengisian BBM ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    viewModel.deleteFuelRecord(record)
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.rvFuelHistory.adapter = adapter

        binding.fabAddFuel.setOnClickListener {
            val intent = Intent(requireContext(), AddFuelActivity::class.java).apply {
                putExtra(Constants.EXTRA_MOTOR_ID, motorId)
            }
            startActivity(intent)
        }

        collectFlow(viewModel.uiState) { state ->
            if (!state.isLoading) {
                binding.apply {
                    tvTotalLiters.text = "${state.totalLiters} L"
                    tvTotalFuelCost.text = state.totalCost.toRupiah()
                    tvAvgConsumption.text = "%.1f km/L".format(state.averageConsumption)
                }
                adapter.submitList(state.fuelRecords)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
