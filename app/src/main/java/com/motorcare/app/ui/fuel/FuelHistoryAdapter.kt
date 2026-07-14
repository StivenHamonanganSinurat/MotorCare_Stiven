package com.motorcare.app.ui.fuel

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.FuelRecord
import com.motorcare.app.databinding.ItemFuelHistoryBinding
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.DateUtils.toDisplayDate

class FuelHistoryAdapter(
    private val onDeleteClick: (FuelRecord) -> Unit
) : ListAdapter<FuelRecord, FuelHistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFuelHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemFuelHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: FuelRecord) {
            binding.apply {
                tvFuelDate.text = record.date.toDisplayDate()
                tvOdometer.text = "${record.odometer} km"
                tvFuelDetails.text = "${record.liters} L • ${record.fuelType}"
                tvTotalCost.text = record.totalCost.toRupiah()
                tvNotes.text = record.notes ?: ""

                btnDelete.setOnClickListener { onDeleteClick(record) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<FuelRecord>() {
        override fun areItemsTheSame(oldItem: FuelRecord, newItem: FuelRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FuelRecord, newItem: FuelRecord) = oldItem == newItem
    }
}
