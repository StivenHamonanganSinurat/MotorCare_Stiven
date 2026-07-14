package com.motorcare.app.ui.service

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.motorcare.app.data.local.entity.ServiceItem
import com.motorcare.app.databinding.ActivityAddServiceBinding
import com.motorcare.app.util.collectFlow
import com.motorcare.app.util.Constants
import com.motorcare.app.util.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.*

class AddServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddServiceBinding
    private var motorId: Int = -1
    private lateinit var adapter: ServiceItemAdapter
    
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        motorId = intent.getIntExtra(Constants.EXTRA_MOTOR_ID, -1)

        if (motorId <= 0) {
            showToast("Motor tidak valid")
            finish()
            return
        }

        val viewModel: AddServiceViewModel by viewModel { parametersOf(motorId) }

        setupDatePicker()
        setupItemsRecyclerView(viewModel)

        binding.btnAddItem.setOnClickListener {
            viewModel.addItem(ServiceItem(serviceRecordId = 0, itemName = "", price = 0.0))
        }

        binding.btnSave.setOnClickListener {
            val odometer = binding.etOdometer.text.toString().toIntOrNull() ?: 0
            val workshop = binding.etWorkshopName.text.toString().trim()
            val notes = binding.etNotes.text.toString().trim()
            val isSelf = binding.cbSelfService.isChecked

            if (odometer <= 0) {
                showToast("Odometer harus diisi dengan benar")
                return@setOnClickListener
            }

            viewModel.saveService(
                serviceDate = calendar.timeInMillis,
                odometer = odometer,
                workshopName = workshop.ifEmpty { null },
                isSelfService = isSelf,
                notes = notes.ifEmpty { null },
                receiptPhotoPath = null,
                motorPhotoPath = null
            )
        }

        collectFlow(viewModel.uiState) { state ->
            if (state.isSaved) {
                showToast("Servis berhasil dicatat")
                finish()
            }
            state.error?.let { showToast(it) }
        }
    }

    private fun setupDatePicker() {
        binding.etServiceDate.setText(dateFormat.format(calendar.time))
        val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)
            binding.etServiceDate.setText(dateFormat.format(calendar.time))
        }

        binding.etServiceDate.setOnClickListener {
            DatePickerDialog(
                this, dateListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupItemsRecyclerView(viewModel: AddServiceViewModel) {
        adapter = ServiceItemAdapter(
            onItemDeleted = { item ->
                viewModel.removeItem(item)
            },
            onItemChanged = { index, item ->
                viewModel.updateItem(index, item)
            }
        )
        binding.rvServiceItems.adapter = adapter

        collectFlow(viewModel.serviceItems) { items ->
            adapter.submitList(items)
        }
    }
}
