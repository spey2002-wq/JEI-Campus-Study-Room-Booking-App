package com.jei.campusbooking.ui.mybookings

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jei.campusbooking.R
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.ReservationDetail
import com.jei.campusbooking.databinding.ItemBookingBinding

class BookingAdapter(
    private val onCancel: (ReservationDetail) -> Unit,
    private val onCheckOut: (ReservationDetail) -> Unit
) : ListAdapter<ReservationDetail, BookingAdapter.Holder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class Holder(private val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ReservationDetail) {
            val context = binding.root.context
            val booking = item.reservation
            binding.bookingRoom.text = item.roomName
            binding.bookingBuilding.text = item.building
            binding.bookingWhen.text = "${booking.reservationDate}    ${booking.startTime} – ${booking.endTime}"
            binding.bookingPurpose.text = context.getString(R.string.purpose_value, booking.purpose)
            binding.statusBadge.text = booking.status
            val color = when (booking.status) {
                Reservation.CONFIRMED -> R.color.jei_confirmed
                Reservation.COMPLETED -> R.color.jei_completed
                else -> R.color.jei_cancelled
            }
            ViewCompat.setBackgroundTintList(
                binding.statusBadge,
                ColorStateList.valueOf(ContextCompat.getColor(context, color))
            )
            val confirmed = booking.status == Reservation.CONFIRMED
            binding.actionRow.isVisible = confirmed
            binding.cancelButton.setOnClickListener { onCancel(item) }
            binding.checkOutButton.setOnClickListener { onCheckOut(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ReservationDetail>() {
            override fun areItemsTheSame(oldItem: ReservationDetail, newItem: ReservationDetail): Boolean {
                return oldItem.reservation.reservationId == newItem.reservation.reservationId
            }

            override fun areContentsTheSame(oldItem: ReservationDetail, newItem: ReservationDetail): Boolean {
                return oldItem == newItem
            }
        }
    }
}
