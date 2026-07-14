package com.motorcare.app.ui.motordata

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.InsuranceRecord
import com.motorcare.app.databinding.ItemInsuranceRecordBinding
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.DateUtils.toDisplayDate

class InsuranceAdapter(
    private val onDeleteClick: (InsuranceRecord) -> Unit
) : ListAdapter<InsuranceRecord, InsuranceAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInsuranceRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemInsuranceRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: InsuranceRecord) {
            binding.apply {
                tvCompanyName.text = record.companyName
                tvPolicyNumber.text = "Polis: ${record.policyNumber}"
                tvPeriod.text = "${record.startDate.toDisplayDate()} - ${record.endDate.toDisplayDate()}"
                
                val now = System.currentTimeMillis()
                if (record.endDate > now && record.isActive) {
                    tvStatus.text = "AKTIF"
                    tvStatus.setTextColor(root.context.getColor(android.R.color.holo_green_dark))
                } else {
                    tvStatus.text = "EXPIRED / NON-AKTIF"
                    tvStatus.setTextColor(root.context.getColor(android.R.color.holo_red_dark))
                }

                tvAmount.text = record.amount?.toRupiah() ?: "Rp -"
                tvNotes.text = record.notes ?: ""

                btnDelete.setOnClickListener { onDeleteClick(record) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<InsuranceRecord>() {
        override fun areItemsTheSame(oldItem: InsuranceRecord, newItem: InsuranceRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: InsuranceRecord, newItem: InsuranceRecord) = oldItem == newItem
    }
}
