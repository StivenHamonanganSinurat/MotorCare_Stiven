package com.motorcare.app.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.motorcare.app.R
import com.motorcare.app.databinding.FragmentDashboardBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.PreferenceManager
import com.motorcare.app.util.show
import com.motorcare.app.util.hide
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val prefManager: PreferenceManager by inject()
    private var activeMotorId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            activeMotorId = prefManager.selectedMotorId.first()
            if (activeMotorId <= 0) {
                // No motor selected -> Hide detailed sections & suggest choosing motor
                binding.cardMotorHeader.hide()
                binding.cardStats.hide()
                binding.gridActions.hide()
                binding.tvMenuHeader.text = "Silakan pilih motor terlebih dahulu di tab Garasi"
            } else {
                binding.cardMotorHeader.show()
                binding.cardStats.show()
                binding.gridActions.show()
                binding.tvMenuHeader.text = "Menu Utama"
                
                setupDashboard(activeMotorId)
            }
        }
    }

    private fun setupDashboard(motorId: Int) {
        val viewModel: DashboardViewModel by viewModel { parametersOf(motorId) }

        collectFlow(viewModel.uiState) { state ->
            if (!state.isLoading) {
                state.motor?.let {
                    binding.tvActiveMotorName.text = it.name
                    binding.tvActiveMotorDetails.text = "${it.brand} ${it.model} • ${it.plateNumber}"
                }
                binding.tvTotalServiceCost.text = state.totalServiceCost.toRupiah()
                binding.tvTotalFuelCost.text = state.totalFuelCost.toRupiah()
            }
        }

        binding.btnNavService.setOnClickListener {
            findNavController().navigate(R.id.navigation_services)
        }

        binding.btnNavFuel.setOnClickListener {
            findNavController().navigate(R.id.navigation_fuel)
        }

        binding.btnNavSchedule.setOnClickListener {
            findNavController().navigate(R.id.navigation_schedule)
        }

        binding.btnNavMotorData.setOnClickListener {
            findNavController().navigate(R.id.navigation_motor_data)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
