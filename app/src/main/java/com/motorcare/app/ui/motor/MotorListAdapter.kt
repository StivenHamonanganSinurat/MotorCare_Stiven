package com.motorcare.app.ui.motor

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.motorcare.app.R
import com.motorcare.app.data.local.entity.Motor
import com.motorcare.app.databinding.ItemMotorCardBinding
import java.io.File

class MotorListAdapter(
    private val onMotorClick: (Motor) -> Unit,
    private val onEditClick: (Motor) -> Unit,
    private val onDeleteClick: (Motor) -> Unit
) : ListAdapter<Motor, MotorListAdapter.MotorViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MotorViewHolder {
        val binding = ItemMotorCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MotorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MotorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MotorViewHolder(
        private val binding: ItemMotorCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(motor: Motor) {
            binding.apply {
                tvMotorName.text = motor.name
                tvMotorBrand.text = "${motor.brand} ${motor.model}"
                tvPlateNumber.text = motor.plateNumber
                tvYear.text = motor.year.toString()
                tvOdometer.text = "${motor.odometer} km"
                tvFuelType.text = motor.fuelType

                // Load photo
                if (!motor.photoPath.isNullOrEmpty()) {
                    ivMotorPhoto.load(File(motor.photoPath)) {
                        crossfade(true)
                        placeholder(R.drawable.ic_motor_placeholder)
                        error(R.drawable.ic_motor_placeholder)
                        transformations(CircleCropTransformation())
                    }
                } else {
                    ivMotorPhoto.setImageResource(R.drawable.ic_motor_placeholder)
                }

                root.setOnClickListener { onMotorClick(motor) }
                btnEdit.setOnClickListener { onEditClick(motor) }
                btnDelete.setOnClickListener { onDeleteClick(motor) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Motor>() {
        override fun areItemsTheSame(oldItem: Motor, newItem: Motor) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Motor, newItem: Motor) = oldItem == newItem
    }
}
