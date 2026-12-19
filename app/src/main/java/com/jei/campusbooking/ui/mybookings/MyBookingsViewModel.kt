package com.jei.campusbooking.ui.mybookings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jei.campusbooking.JEIApplication
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.ReservationDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyBookingsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as JEIApplication
    private val userId = SessionManager(application).userId
    private val statusFilter = MutableStateFlow(FILTER_ALL)

    val bookings: StateFlow<List<ReservationDetail>> = combine(
        app.bookingRepository.observeMyBookings(userId),
        statusFilter
    ) { items, filter ->
        if (filter == FILTER_ALL) items else items.filter { it.reservation.status == filter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(status: String) {
        statusFilter.value = status
    }

    fun cancel(reservationId: Long) = update(reservationId, Reservation.CANCELLED)

    fun checkOut(reservationId: Long) = update(reservationId, Reservation.COMPLETED)

    private fun update(reservationId: Long, status: String) {
        viewModelScope.launch {
            app.bookingRepository.updateStatus(reservationId, status)
        }
    }

    companion object {
        const val FILTER_ALL = "ALL"
    }
}
