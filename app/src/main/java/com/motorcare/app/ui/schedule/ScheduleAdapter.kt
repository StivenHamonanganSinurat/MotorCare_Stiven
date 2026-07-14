package com.motorcare.app.ui.schedule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.ServiceSchedule
import com.motorcare.app.databinding.ItemScheduleBinding
import com.motorcare.app.util.DateUtils.toDisplayDate

class ScheduleAdapter(
    private val onToggleActive: (ServiceSchedule) -> Unit,
    private val onDelete: (ServiceSchedule) -> Unit
) : ListAdapter<ServiceSchedule, ScheduleAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemScheduleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(schedule: ServiceSchedule) {
            binding.apply {
                tvItemName.text = schedule.itemName
                
                val intervalText = if (schedule.intervalType == "km") {
                    "Setiap ${schedule.intervalValue} km"
                } else {
                    "Setiap ${schedule.intervalValue} Bulan"
                }
                tvInterval.text = intervalText

                val dueText = if (schedule.intervalType == "km") {
                    "Jatuh tempo pada: ${schedule.nextDueOdometer ?: "-"} km"
                } else {
                    "Jatuh tempo pada: ${schedule.nextDueDate?.toDisplayDate() ?: "-"}"
                }
                tvDueInfo.text = dueText

                switchActive.isChecked = schedule.isActive

                switchActive.setOnClickListener {
                    onToggleActive(schedule)
                }

                btnDelete.setOnClickListener {
                    onDelete(schedule)
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ServiceSchedule>() {
        override fun areItemsTheSame(oldItem: ServiceSchedule, newItem: ServiceSchedule) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ServiceSchedule, newItem: ServiceSchedule) = oldItem == newItem
    }
}
