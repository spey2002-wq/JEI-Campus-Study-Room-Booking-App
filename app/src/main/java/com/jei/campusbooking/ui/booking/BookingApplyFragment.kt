package com.jei.campusbooking.ui.booking

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.jei.campusbooking.R
import com.jei.campusbooking.databinding.FragmentBookingApplyBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingApplyFragment : Fragment() {
    private var _binding: FragmentBookingApplyBinding? = null
    private val binding get() = _binding!!
    private val args: BookingApplyFragmentArgs by navArgs()
    private val viewModel: BookingApplyViewModel by viewModels {
        BookingApplyViewModel.Factory(requireActivity().application, args.roomId, args.selectedDate)
    }
    private val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd (EEE)", Locale.ENGLISH)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingApplyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.cancelButton.setOnClickListener { findNavController().navigateUp() }
        binding.dateInput.setOnClickListener { pickDate() }
        binding.startInput.setOnClickListener { pickTime(viewModel.start.value) { viewModel.start.value = it } }
        binding.endInput.setOnClickListener { pickTime(viewModel.end.value) { viewModel.end.value = it } }
        binding.submitButton.setOnClickListener {
            binding.errorText.isVisible = false
            viewModel.submit(selectedPurpose())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.room.collect { room ->
                        binding.roomSummary.text = if (room == null) {
                            ""
                        } else {
                            getString(R.string.room_summary, room.roomName, room.building)
                        }
                    }
                }
                launch {
                    viewModel.date.collect { date ->
                        binding.dateInput.setText(date.format(dateFormat))
                    }
                }
                launch {
                    viewModel.start.collect { binding.startInput.setText(it.format(timeFormat)) }
                }
                launch {
                    viewModel.end.collect { binding.endInput.setText(it.format(timeFormat)) }
                }
                launch {
                    viewModel.slots.collect { slots ->
                        binding.bookedSummary.text = if (slots.isEmpty()) {
                            getString(R.string.no_slots_on_date)
                        } else {
                            slots.joinToString("\n") { "${it.startTime} – ${it.endTime}   ${it.purpose}" }
                        }
                    }
                }
                launch {
                    viewModel.submitting.collect { busy -> binding.submitButton.isEnabled = !busy }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            BookingEvent.Saved -> {
                                Snackbar.make(binding.root, R.string.booking_saved, Snackbar.LENGTH_LONG).show()
                                findNavController().navigate(
                                    BookingApplyFragmentDirections.actionBookingToMyBookings()
                                )
                            }
                            is BookingEvent.Error -> {
                                binding.errorText.text = event.message
                                binding.errorText.isVisible = true
                            }
                        }
                    }
                }
            }
        }
    }

    private fun selectedPurpose(): String {
        return when (binding.purposeGroup.checkedRadioButtonId) {
            R.id.purpose_presentation -> getString(R.string.purpose_presentation)
            R.id.purpose_self -> getString(R.string.purpose_self)
            R.id.purpose_other -> getString(R.string.purpose_other)
            R.id.purpose_group_study -> getString(R.string.purpose_group)
            else -> ""
        }
    }

    private fun pickDate() {
        val current = viewModel.date.value
        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                viewModel.date.value = LocalDate.of(year, month + 1, day)
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        )
        dialog.datePicker.minDate = System.currentTimeMillis() - 1_000
        dialog.show()
    }

    private fun pickTime(current: LocalTime, onPicked: (LocalTime) -> Unit) {
        TimePickerDialog(
            requireContext(),
            { _, hour, minute -> onPicked(LocalTime.of(hour, minute)) },
            current.hour,
            current.minute,
            true
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
