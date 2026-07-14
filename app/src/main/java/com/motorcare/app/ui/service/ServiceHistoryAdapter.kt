package com.motorcare.app.ui.service

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.ServiceRecord
import com.motorcare.app.databinding.ItemServiceHistoryBinding
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.DateUtils.toDisplayDate

class ServiceHistoryAdapter(
    private val onItemClick: (ServiceRecord) -> Unit,
    private val onDeleteClick: (ServiceRecord) -> Unit
) : ListAdapter<ServiceRecord, ServiceHistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemServiceHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemServiceHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: ServiceRecord) {
            binding.apply {
                tvServiceDate.text = record.serviceDate.toDisplayDate()
                tvWorkshop.text = if (record.isSelfService) "Servis Sendiri"
                    else record.workshopName ?: "Bengkel tidak dicatat"
                tvOdometer.text = "${record.odometer} km"
                tvTotalCost.text = record.totalCost.toRupiah()
                tvNotes.text = record.notes ?: ""

                root.setOnClickListener { onItemClick(record) }
                btnDelete.setOnClickListener { onDeleteClick(record) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ServiceRecord>() {
        override fun areItemsTheSame(oldItem: ServiceRecord, newItem: ServiceRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ServiceRecord, newItem: ServiceRecord) = oldItem == newItem
    }
}
