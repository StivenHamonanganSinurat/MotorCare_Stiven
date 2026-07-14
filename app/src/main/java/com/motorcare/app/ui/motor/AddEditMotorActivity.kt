package com.motorcare.app.ui.motor

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.databinding.ActivityAddEditMotorBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class AddEditMotorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditMotorBinding
    private val viewModel: AddEditMotorViewModel by viewModel()
    private var motorId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditMotorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        motorId = intent.getIntExtra(Constants.EXTRA_MOTOR_ID, -1)

        setupSpinner()
        
        if (motorId > 0) {
            binding.tvTitle.text = "Edit Motor"
            viewModel.loadMotor(motorId)
        }

        binding.btnSave.setOnClickListener {
            saveMotor()
        }

        collectFlow(viewModel.uiState) { state ->
            if (state.isSaved) {
                showToast("Motor berhasil disimpan")
                finish()
            }
            state.motor?.let { populateFields(it) }
            state.error?.let { showToast(it) }
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.MOTOR_TYPES)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMotorType.adapter = adapter
    }

    private fun populateFields(motor: Motor) {
        binding.apply {
            etMotorName.setText(motor.name)
            etBrand.setText(motor.brand)
            etModel.setText(motor.model)
            etYear.setText(motor.year.toString())
            etColor.setText(motor.color)
            etPlateNumber.setText(motor.plateNumber)
            etChassisNumber.setText(motor.chassisNumber)
            etEngineNumber.setText(motor.engineNumber)
            etOdometer.setText(motor.odometer.toString())
            etTankCapacity.setText(motor.tankCapacity.toString())
            
            val index = Constants.MOTOR_TYPES.indexOf(motor.type)
            if (index >= 0) spinnerMotorType.setSelection(index)
        }
    }

    private fun saveMotor() {
        val name = binding.etMotorName.text.toString().trim()
        val brand = binding.etBrand.text.toString().trim()
        val model = binding.etModel.text.toString().trim()
        val year = binding.etYear.text.toString().toIntOrNull() ?: 0
        val color = binding.etColor.text.toString().trim()
        val plate = binding.etPlateNumber.text.toString().trim()
        val chassis = binding.etChassisNumber.text.toString().trim()
        val engine = binding.etEngineNumber.text.toString().trim()
        val odometer = binding.etOdometer.text.toString().toIntOrNull() ?: 0
        val capacity = binding.etTankCapacity.text.toString().toDoubleOrNull() ?: 4.0
        val type = binding.spinnerMotorType.selectedItem.toString()

        if (name.isEmpty() || brand.isEmpty() || model.isEmpty()) {
            showToast("Nama, Merk, dan Model harus diisi")
            return
        }

        val motor = Motor(
            id = if (motorId > 0) motorId else 0,
            name = name,
            brand = brand,
            model = model,
            year = year,
            color = color,
            plateNumber = plate,
            chassisNumber = chassis,
            engineNumber = engine,
            odometer = odometer,
            tankCapacity = capacity,
            type = type
        )

        viewModel.saveMotor(motor)
    }
}
