package com.motorcare.app.ui.fuel

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.motorcare.app.data.local.entity.FuelRecord
import com.motorcare.app.databinding.ActivityAddFuelBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.*

class AddFuelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddFuelBinding
    private val viewModel: AddFuelViewModel by viewModel()
    private var motorId: Int = -1

    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFuelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        motorId = intent.getIntExtra(Constants.EXTRA_MOTOR_ID, -1)

        if (motorId <= 0) {
            showToast("Motor tidak valid")
            finish()
            return
        }

        setupDatePicker()
        setupFuelSpinner()
        setupAutomaticCostCalculation()

        binding.btnSave.setOnClickListener {
            saveFuelRecord()
        }

        collectFlow(viewModel.uiState) { state ->
            when (state) {
                is AddFuelState.Success -> {
                    showToast("BBM berhasil dicatat")
                    finish()
                }
                is AddFuelState.Error -> showToast(state.message)
                else -> {}
            }
        }
    }

    private fun setupDatePicker() {
        binding.etFuelDate.setText(dateFormat.format(calendar.time))
        val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)
            binding.etFuelDate.setText(dateFormat.format(calendar.time))
        }

        binding.etFuelDate.setOnClickListener {
            DatePickerDialog(
                this, dateListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupFuelSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.FUEL_TYPES)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFuelType.adapter = adapter
    }

    private fun setupAutomaticCostCalculation() {
        binding.etLiters.doAfterTextChanged { calculateTotal() }
        binding.etPricePerLiter.doAfterTextChanged { calculateTotal() }
    }

    private fun calculateTotal() {
        val liters = binding.etLiters.text.toString().toDoubleOrNull() ?: 0.0
        val price = binding.etPricePerLiter.text.toString().toDoubleOrNull() ?: 0.0
        if (liters > 0 && price > 0) {
            val total = liters * price
            binding.etTotalCost.setText(total.toLong().toString())
        }
    }

    private fun saveFuelRecord() {
        val odo = binding.etOdometer.text.toString().toIntOrNull() ?: 0
        val liters = binding.etLiters.text.toString().toDoubleOrNull() ?: 0.0
        val price = binding.etPricePerLiter.text.toString().toDoubleOrNull() ?: 0.0
        val total = binding.etTotalCost.text.toString().toDoubleOrNull() ?: 0.0
        val type = binding.spinnerFuelType.selectedItem.toString()
        val notes = binding.etNotes.text.toString().trim()

        if (odo <= 0 || liters <= 0 || price <= 0 || total <= 0) {
            showToast("Semua data harus diisi dengan benar")
            return
        }

        val record = FuelRecord(
            motorId = motorId,
            date = calendar.timeInMillis,
            odometer = odo,
            liters = liters,
            pricePerLiter = price,
            totalCost = total,
            fuelType = type,
            notes = notes.ifEmpty { null }
        )

        viewModel.saveFuelRecord(record)
    }
}
