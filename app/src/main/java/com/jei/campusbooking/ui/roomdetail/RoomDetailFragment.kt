package com.jei.campusbooking.ui.roomdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.jei.campusbooking.R
import com.jei.campusbooking.databinding.FragmentRoomDetailBinding
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

class RoomDetailFragment : Fragment() {
    private var _binding: FragmentRoomDetailBinding? = null
    private val binding get() = _binding!!
    private val args: RoomDetailFragmentArgs by navArgs()
    private val viewModel: RoomDetailViewModel by viewModels {
        RoomDetailViewModel.Factory(requireActivity().application, args.roomId)
    }
    private val slotAdapter = TimeSlotAdapter()
    private val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd (EEE)", Locale.ENGLISH)
    private var ignoreSwitch = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoomDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.slotList.adapter = slotAdapter
        binding.previousDay.setOnClickListener { viewModel.shiftDate(-1) }
        binding.nextDay.setOnClickListener { viewModel.shiftDate(1) }
        binding.availabilitySwitch.setOnCheckedChangeListener { _, checked ->
            if (!ignoreSwitch) viewModel.setAvailability(checked)
        }
        binding.bookButton.setOnClickListener {
            val date = viewModel.selectedDate.value.toString()
            findNavController().navigate(
                RoomDetailFragmentDirections.actionDetailToBooking(args.roomId, date)
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.room.collect { room ->
                        if (room == null) return@collect
                        binding.toolbar.title = room.roomName
                        binding.buildingValue.text = room.building
                        binding.floorValue.text = room.floorLabel()
                        binding.capacityValue.text = getString(R.string.capacity_people, room.capacity)
                        binding.equipmentValue.text = room.equipmentLabel()
                        val open = room.isAvailable
                        binding.statusValue.setText(if (open) R.string.status_available else R.string.status_closed)
                        binding.statusValue.setTextColor(
                            ContextCompat.getColor(requireContext(), if (open) R.color.jei_available else R.color.jei_closed)
                        )
                        binding.bookButton.isEnabled = open
                        binding.closedHint.isVisible = !open
                        ignoreSwitch = true
                        binding.availabilitySwitch.isChecked = open
                        ignoreSwitch = false
                    }
                }
                launch {
                    viewModel.currentUser.collect { user ->
                        binding.adminRow.isVisible = user?.isAdmin() == true
                    }
                }
                launch {
                    viewModel.selectedDate.collect { date ->
                        binding.dateLabel.text = date.format(dateFormat)
                    }
                }
                launch {
                    viewModel.slots.collect { slots ->
                        slotAdapter.submitList(slots)
                        binding.emptySlots.isVisible = slots.isEmpty()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
