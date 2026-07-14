package com.motorcare.app.ui.motordata

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.R
import com.motorcare.app.data.local.entity.InsuranceRecord
import com.motorcare.app.data.local.entity.TaxRecord
import com.motorcare.app.databinding.FragmentMotorDataBinding
import com.motorcare.app.data.repository.TaxInsuranceRepository
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.PreferenceManager
import com.motorcare.app.util.showToast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.*

class MotorDataFragment : Fragment() {

    private var _binding: FragmentMotorDataBinding? = null
    private val binding get() = _binding!!

    private val prefManager: PreferenceManager by inject()
    private val taxInsuranceRepository: TaxInsuranceRepository by inject()
    private var motorId: Int = -1

    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMotorDataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            motorId = prefManager.selectedMotorId.first()
            if (motorId > 0) {
                setupMotorData(motorId)
            } else {
                requireContext().showToast("Silakan pilih motor terlebih dahulu")
            }
        }
    }

    private fun setupMotorData(motorId: Int) {
        val viewModel: MotorDataViewModel by viewModel { parametersOf(motorId) }

        // Adapters
        val taxAdapter = TaxAdapter(
            onPayClick = { record ->
                viewModel.markTaxAsPaid(record)
            },
            onDeleteClick = { record ->
                viewModel.deleteTaxRecord(record)
            }
        )
        binding.rvTaxRecords.adapter = taxAdapter

        val insuranceAdapter = InsuranceAdapter { record ->
            viewModel.deleteInsurance(record)
        }
        binding.rvInsuranceRecords.adapter = insuranceAdapter

        // Collect flows
        collectFlow(viewModel.uiState) { state ->
            if (!state.isLoading) {
                taxAdapter.submitList(state.taxRecords)
                insuranceAdapter.submitList(state.insuranceRecords)
            }
        }

        binding.btnAddTax.setOnClickListener {
            showAddTaxDialog(motorId)
        }

        binding.btnAddInsurance.setOnClickListener {
            showAddInsuranceDialog(motorId)
        }
    }

    private fun showAddTaxDialog(motorId: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_tax, null)
        val spinnerTaxType = dialogView.findViewById<Spinner>(R.id.spinnerTaxType)
        val etDueDate = dialogView.findViewById<EditText>(R.id.etDueDate)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)

        // Set spinner data
        val types = listOf("Tahunan (yearly)", "5 Tahunan (fiveYear)")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTaxType.adapter = spinnerAdapter

        // Date picker for due date
        var chosenDueDate = System.currentTimeMillis()
        etDueDate.setText(dateFormat.format(Date(chosenDueDate)))
        etDueDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                chosenDueDate = calendar.timeInMillis
                etDueDate.setText(dateFormat.format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Tagihan Pajak")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val typeKey = if (spinnerTaxType.selectedItemPosition == 0) "yearly" else "fiveYear"
                val amount = etAmount.text.toString().toDoubleOrNull()
                val notes = etNotes.text.toString().trim()

                lifecycleScope.launch {
                    taxInsuranceRepository.insertTaxRecord(
                        TaxRecord(
                            motorId = motorId,
                            taxType = typeKey,
                            dueDate = chosenDueDate,
                            amount = amount,
                            notes = notes.ifEmpty { null }
                        )
                    )
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddInsuranceDialog(motorId: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_insurance, null)
        val etCompany = dialogView.findViewById<EditText>(R.id.etCompany)
        val etPolicyNum = dialogView.findViewById<EditText>(R.id.etPolicyNum)
        val etStartDate = dialogView.findViewById<EditText>(R.id.etStartDate)
        val etEndDate = dialogView.findViewById<EditText>(R.id.etEndDate)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)

        var chosenStartDate = System.currentTimeMillis()
        var chosenEndDate = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000)

        etStartDate.setText(dateFormat.format(Date(chosenStartDate)))
        etEndDate.setText(dateFormat.format(Date(chosenEndDate)))

        etStartDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                chosenStartDate = calendar.timeInMillis
                etStartDate.setText(dateFormat.format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        etEndDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                chosenEndDate = calendar.timeInMillis
                etEndDate.setText(dateFormat.format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Polis Asuransi")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val company = etCompany.text.toString().trim()
                val policyNum = etPolicyNum.text.toString().trim()
                val amount = etAmount.text.toString().toDoubleOrNull()

                if (company.isEmpty() || policyNum.isEmpty()) {
                    requireContext().showToast("Perusahaan & No Polis wajib diisi")
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    taxInsuranceRepository.insertInsuranceRecord(
                        InsuranceRecord(
                            motorId = motorId,
                            companyName = company,
                            policyNumber = policyNum,
                            startDate = chosenStartDate,
                            endDate = chosenEndDate,
                            amount = amount
                        )
                    )
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
