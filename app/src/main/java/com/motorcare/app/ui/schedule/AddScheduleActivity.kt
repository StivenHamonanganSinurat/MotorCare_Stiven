package com.motorcare.app.ui.schedule

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.motorcare.app.data.local.entity.ServiceSchedule
import com.motorcare.app.databinding.ActivityAddScheduleBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.*

class AddScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddScheduleBinding
    private val viewModel: AddScheduleViewModel by viewModel()
    private var motorId: Int = -1

    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    private var lastServiceDate: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        motorId = intent.getIntExtra(Constants.EXTRA_MOTOR_ID, -1)

        if (motorId <= 0) {
            showToast("Motor tidak valid")
            finish()
            return
        }

        setupDatePicker()

        binding.btnSave.setOnClickListener {
            saveSchedule()
        }

        collectFlow(viewModel.saved) { saved ->
            if (saved) {
                showToast("Jadwal servis berhasil ditambah")
                finish()
            }
        }
    }

    private fun setupDatePicker() {
        val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)
            lastServiceDate = calendar.timeInMillis
            binding.etLastServiceDate.setText(dateFormat.format(calendar.time))
        }

        binding.etLastServiceDate.setOnClickListener {
            DatePickerDialog(
                this, dateListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveSchedule() {
        val name = binding.etItemName.text.toString().trim()
        val intervalVal = binding.etIntervalValue.text.toString().toIntOrNull() ?: 0
        val lastOdo = binding.etLastServiceOdo.text.toString().toIntOrNull()

        if (name.isEmpty() || intervalVal <= 0) {
            showToast("Nama item dan nilai interval harus diisi")
            return
        }

        val type = if (binding.rbIntervalKm.isChecked) "km" else "month"

        // Calculate next dues
        var nextOdo: Int? = null
        var nextDate: Long? = null

        if (type == "km") {
            if (lastOdo != null) {
                nextOdo = lastOdo + intervalVal
            }
        } else {
            if (lastServiceDate != null) {
                val cal = Calendar.getInstance()
                cal.timeInMillis = lastServiceDate!!
                cal.add(Calendar.MONTH, intervalVal)
                nextDate = cal.timeInMillis
            }
        }

        val schedule = ServiceSchedule(
            motorId = motorId,
            itemName = name,
            intervalType = type,
            intervalValue = intervalVal,
            lastServiceOdometer = lastOdo,
            lastServiceDate = lastServiceDate,
            nextDueOdometer = nextOdo,
            nextDueDate = nextDate
        )

        viewModel.saveSchedule(schedule)
    }
}
