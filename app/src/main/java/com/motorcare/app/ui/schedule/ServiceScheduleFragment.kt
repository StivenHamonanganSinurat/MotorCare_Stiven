package com.motorcare.app.ui.schedule

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.databinding.FragmentServiceScheduleBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.PreferenceManager
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class ServiceScheduleFragment : Fragment() {

    private var _binding: FragmentServiceScheduleBinding? = null
    private val binding get() = _binding!!

    private val prefManager: PreferenceManager by inject()
    private var motorId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiceScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            motorId = prefManager.selectedMotorId.first()
            if (motorId > 0) {
                setupSchedules(motorId)
            } else {
                requireContext().showToast("Silakan pilih motor terlebih dahulu")
            }
        }
    }

    private fun setupSchedules(motorId: Int) {
        val viewModel: ServiceScheduleViewModel by viewModel { parametersOf(motorId) }

        val adapter = ScheduleAdapter(
            onToggleActive = { schedule ->
                viewModel.toggleScheduleActive(schedule)
            },
            onDelete = { schedule ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Jadwal")
                    .setMessage("Apakah Anda yakin ingin menghapus jadwal ini?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteSchedule(schedule)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvSchedules.adapter = adapter

        binding.fabAddSchedule.setOnClickListener {
            val intent = Intent(requireContext(), AddScheduleActivity::class.java).apply {
                putExtra(Constants.EXTRA_MOTOR_ID, motorId)
            }
            startActivity(intent)
        }

        collectFlow(viewModel.uiState) { state ->
            if (!state.isLoading) {
                adapter.submitList(state.schedules)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
