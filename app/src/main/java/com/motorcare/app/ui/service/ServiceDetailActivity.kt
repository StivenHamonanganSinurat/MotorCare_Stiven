package com.motorcare.app.ui.service

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.motorcare.app.data.local.entity.ServiceItem
import com.motorcare.app.databinding.ActivityServiceDetailBinding
import com.motorcare.app.databinding.ItemServiceItemBinding
import com.motorcare.app.data.repository.ServiceRepository
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.DateUtils.toDisplayDate
import com.motorcare.app.util.Constants
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class ServiceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceDetailBinding
    private val serviceRepository: ServiceRepository by inject()
    private var serviceId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        serviceId = intent.getIntExtra(Constants.EXTRA_SERVICE_ID, -1)

        if (serviceId > 0) {
            loadServiceDetails()
        }
    }

    private fun loadServiceDetails() {
        lifecycleScope.launch {
            val record = serviceRepository.getServiceById(serviceId) ?: return@launch
            val items = serviceRepository.getItemsByServiceRecord(serviceId).first()

            binding.apply {
                tvTitle.text = "Detail Servis"
                tvServiceDate.text = record.serviceDate.toDisplayDate()
                tvOdometer.text = "${record.odometer} km"
                tvWorkshop.text = if (record.isSelfService) "Servis Sendiri (DIY)" else record.workshopName ?: "-"
                tvTotalCost.text = record.totalCost.toRupiah()
                tvNotes.text = record.notes ?: "-"

                // Populate items inside simple vertical container dynamically
                layoutItemsContainer.removeAllViews()
                items.forEach { item ->
                    val itemView = layoutInflater.inflate(com.motorcare.app.R.layout.item_service_item, layoutItemsContainer, false)
                    itemView.findViewById<TextView>(com.motorcare.app.R.id.tvItemName).text = item.itemName
                    itemView.findViewById<TextView>(com.motorcare.app.R.id.tvPrice).text = item.price.toRupiah()
                    layoutItemsContainer.addView(itemView)
                }
            }
        }
    }
}
