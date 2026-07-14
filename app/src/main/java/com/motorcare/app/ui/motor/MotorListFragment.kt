package com.motorcare.app.ui.motor

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.motorcare.app.R
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.databinding.FragmentMotorListBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class MotorListFragment : Fragment() {

    private var _binding: FragmentMotorListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MotorListViewModel by viewModel()
    private lateinit var adapter: MotorListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMotorListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.fabAddMotor.setOnClickListener {
            val intent = Intent(requireContext(), AddEditMotorActivity::class.java)
            startActivity(intent)
        }

        collectFlow(viewModel.uiState) { state ->
            if (state.isLoading) {
                // Show loading
            } else {
                adapter.submitList(state.motors)
                
                // If there's only one motor or a motor was selected, we can navigate or highlight.
                if (state.error != null) {
                    requireContext().showToast(state.error)
                }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = MotorListAdapter(
            onMotorClick = { motor ->
                // Click motor -> save to preferences & navigate to dashboard directly
                viewModel.selectMotor(motor.id)
                findNavController().navigate(R.id.navigation_dashboard)
            },
            onEditClick = { motor ->
                val intent = Intent(requireContext(), AddEditMotorActivity::class.java).apply {
                    putExtra(Constants.EXTRA_MOTOR_ID, motor.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { motor ->
                showDeleteConfirmationDialog(motor)
            }
        )
        binding.rvMotors.adapter = adapter
    }

    private fun showDeleteConfirmationDialog(motor: Motor) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Motor")
            .setMessage("Apakah Anda yakin ingin menghapus ${motor.name}? Semua data servis, BBM, dan pajak akan ikut terhapus.")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteMotor(motor)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
