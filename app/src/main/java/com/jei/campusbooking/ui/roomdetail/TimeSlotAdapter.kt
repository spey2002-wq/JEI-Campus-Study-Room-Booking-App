package com.jei.campusbooking.ui.roomdetail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.databinding.ItemTimeSlotBinding

class TimeSlotAdapter : ListAdapter<Reservation, TimeSlotAdapter.Holder>(DIFF) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemTimeSlotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.binding.slotTime.text = "${item.startTime} – ${item.endTime}"
        holder.binding.slotPurpose.text = item.purpose
    }

    class Holder(val binding: ItemTimeSlotBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Reservation>() {
            override fun areItemsTheSame(oldItem: Reservation, newItem: Reservation): Boolean {
                return oldItem.reservationId == newItem.reservationId
            }

            override fun areContentsTheSame(oldItem: Reservation, newItem: Reservation): Boolean {
                return oldItem == newItem
            }
        }
    }
}
