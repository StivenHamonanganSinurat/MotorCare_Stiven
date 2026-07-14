package com.motorcare.app.ui.motordata

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.TaxRecord
import com.motorcare.app.databinding.ItemTaxRecordBinding
import com.motorcare.app.util.CurrencyUtils.toRupiah
import com.motorcare.app.util.DateUtils.toDisplayDate
import com.motorcare.app.util.Constants

class TaxAdapter(
    private val onPayClick: (TaxRecord) -> Unit,
    private val onDeleteClick: (TaxRecord) -> Unit
) : ListAdapter<TaxRecord, TaxAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaxRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemTaxRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: TaxRecord) {
            binding.apply {
                tvTaxType.text = Constants.TAX_TYPES[record.taxType] ?: record.taxType
                tvDueDate.text = "Jatuh Tempo: ${record.dueDate.toDisplayDate()}"
                
                if (record.isPaid) {
                    tvStatus.text = "LUNAS (${record.paidDate?.toDisplayDate()})"
                    tvStatus.setTextColor(root.context.getColor(android.R.color.holo_green_dark))
                    btnPay.isEnabled = false
                } else {
                    tvStatus.text = "BELUM BAYAR"
                    tvStatus.setTextColor(root.context.getColor(android.R.color.holo_red_dark))
                    btnPay.isEnabled = true
                }

                tvAmount.text = record.amount?.toRupiah() ?: "Rp -"
                tvNotes.text = record.notes ?: ""

                btnPay.setOnClickListener { onPayClick(record) }
                btnDelete.setOnClickListener { onDeleteClick(record) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<TaxRecord>() {
        override fun areItemsTheSame(oldItem: TaxRecord, newItem: TaxRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: TaxRecord, newItem: TaxRecord) = oldItem == newItem
    }
}
