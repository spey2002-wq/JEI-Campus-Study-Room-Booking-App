package com.jei.campusbooking.ui.roomlist

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jei.campusbooking.R
import com.jei.campusbooking.data.entity.StudyRoom
import com.jei.campusbooking.databinding.ItemRoomBinding

class RoomAdapter(
    private val onRoomClick: (StudyRoom) -> Unit
) : ListAdapter<StudyRoom, RoomAdapter.Holder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class Holder(private val binding: ItemRoomBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(room: StudyRoom) {
            val context = binding.root.context
            binding.roomName.text = room.roomName
            binding.roomMeta.text = "${room.building}, ${room.floorLabel()}"
            binding.roomCapacity.text = context.getString(R.string.capacity_people, room.capacity)
            val open = room.isAvailable
            binding.statusBadge.setText(if (open) R.string.status_available else R.string.status_closed)
            val badge = if (open) R.color.jei_available else R.color.jei_closed
            ViewCompat.setBackgroundTintList(
                binding.statusBadge,
                ColorStateList.valueOf(ContextCompat.getColor(context, badge))
            )
            val accent = ContextCompat.getColor(context, accentFor(room.building))
            binding.accent.setBackgroundColor(accent)
            binding.root.setOnClickListener { onRoomClick(room) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<StudyRoom>() {
            override fun areItemsTheSame(oldItem: StudyRoom, newItem: StudyRoom): Boolean {
                return oldItem.roomId == newItem.roomId
            }

            override fun areContentsTheSame(oldItem: StudyRoom, newItem: StudyRoom): Boolean {
                return oldItem == newItem
            }
        }

        private fun accentFor(building: String): Int {
            return when (building) {
                "Main Library" -> R.color.accent_library
                "Student Center" -> R.color.accent_center
                "Engineering Hall" -> R.color.accent_engineering
                "Business Building" -> R.color.accent_business
                "Dormitory Hall" -> R.color.accent_dorm
                else -> R.color.accent_it
            }
        }
    }
}
