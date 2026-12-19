package com.jei.campusbooking.ui.mybookings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jei.campusbooking.MainActivity
import com.jei.campusbooking.R
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.databinding.FragmentMyBookingsBinding
import kotlinx.coroutines.launch

class MyBookingsFragment : Fragment() {
    private var _binding: FragmentMyBookingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyBookingsViewModel by viewModels()
    private val adapter = BookingAdapter(
        onCancel = { item -> confirmCancel(item.reservation.reservationId, item.roomName) },
        onCheckOut = { item ->
            viewModel.checkOut(item.reservation.reservationId)
            Snackbar.make(binding.root, R.string.checked_out, Snackbar.LENGTH_SHORT).show()
        }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_session, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.action_logout) return false
                SessionManager(requireContext()).clear()
                (requireActivity() as MainActivity).restartAtLogin()
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.bookingList.adapter = adapter
        binding.statusChips.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chip_confirmed -> "CONFIRMED"
                R.id.chip_completed -> "COMPLETED"
                R.id.chip_cancelled -> "CANCELLED"
                else -> MyBookingsViewModel.FILTER_ALL
            }
            viewModel.setFilter(filter)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.bookings.collect { items ->
                    adapter.submitList(items)
                    binding.emptyText.isVisible = items.isEmpty()
                }
            }
        }
    }

    private fun confirmCancel(reservationId: Long, roomName: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.cancel_booking)
            .setMessage(getString(R.string.cancel_booking_message, roomName))
            .setNegativeButton(R.string.keep, null)
            .setPositiveButton(R.string.cancel_booking) { _, _ ->
                viewModel.cancel(reservationId)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
