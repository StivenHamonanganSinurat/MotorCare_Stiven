package com.motorcare.app.ui.service

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.motorcare.app.data.local.entity.ServiceItem
import com.motorcare.app.databinding.ItemServiceItemInputBinding

class ServiceItemAdapter(
    private val onItemDeleted: (ServiceItem) -> Unit,
    private val onItemChanged: (Int, ServiceItem) -> Unit
) : ListAdapter<ServiceItem, ServiceItemAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemServiceItemInputBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class ViewHolder(
        private val binding: ItemServiceItemInputBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ServiceItem, position: Int) {
            binding.apply {
                etItemName.setText(item.itemName)
                etPrice.setText(if (item.price > 0) item.price.toLong().toString() else "")

                etItemName.doAfterTextChanged { text ->
                    val updatedItem = getItem(adapterPosition).copy(itemName = text.toString())
                    onItemChanged(adapterPosition, updatedItem)
                }

                etPrice.doAfterTextChanged { text ->
                    val priceVal = text.toString().toDoubleOrNull() ?: 0.0
                    val updatedItem = getItem(adapterPosition).copy(price = priceVal)
                    onItemChanged(adapterPosition, updatedItem)
                }

                btnDelete.setOnClickListener {
                    onItemDeleted(getItem(adapterPosition))
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ServiceItem>() {
        override fun areItemsTheSame(oldItem: ServiceItem, newItem: ServiceItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ServiceItem, newItem: ServiceItem) = oldItem == newItem
    }
}
