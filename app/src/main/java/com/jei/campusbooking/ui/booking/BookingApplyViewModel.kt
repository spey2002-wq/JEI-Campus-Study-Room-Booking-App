package com.jei.campusbooking.ui.booking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jei.campusbooking.JEIApplication
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.StudyRoom
import com.jei.campusbooking.data.repository.CreateBookingResult
import com.jei.campusbooking.domain.BookingRules
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class BookingApplyViewModel(
    application: Application,
    private val roomId: Long,
    initialDate: LocalDate
) : AndroidViewModel(application) {
    private val app = application as JEIApplication
    private val session = SessionManager(application)

    val date = MutableStateFlow(
        if (initialDate.isBefore(LocalDate.now())) LocalDate.now() else initialDate
    )
    val start = MutableStateFlow(LocalTime.of(14, 0))
    val end = MutableStateFlow(LocalTime.of(16, 0))

    val room: StateFlow<StudyRoom?> = app.roomRepository.observeRoom(roomId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val slots: StateFlow<List<Reservation>> = date.flatMapLatest { selected ->
        app.bookingRepository.observeSlots(roomId, selected.toString())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _events = MutableSharedFlow<BookingEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    private val _submitting = MutableStateFlow(false)
    val submitting: StateFlow<Boolean> = _submitting

    fun submit(purpose: String) {
        if (_submitting.value) return
        val error = BookingRules.validate(date.value, start.value, end.value, purpose, LocalDate.now())
        if (error != null) {
            _events.tryEmit(BookingEvent.Error(error))
            return
        }
        viewModelScope.launch {
            _submitting.value = true
            val result = app.bookingRepository.createBooking(
                userId = session.userId,
                roomId = roomId,
                date = date.value.toString(),
                start = start.value.toString().take(5),
                end = end.value.toString().take(5),
                purpose = purpose
            )
            _submitting.value = false
            when (result) {
                is CreateBookingResult.Success -> _events.emit(BookingEvent.Saved)
                CreateBookingResult.Conflict -> _events.emit(BookingEvent.Error("This time slot is already booked."))
                CreateBookingResult.RoomClosed -> _events.emit(BookingEvent.Error("This room is closed and cannot be booked."))
                CreateBookingResult.RoomMissing -> _events.emit(BookingEvent.Error("This room could not be found."))
            }
        }
    }

    class Factory(
        private val application: Application,
        private val roomId: Long,
        private val initialDate: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val date = runCatching { LocalDate.parse(initialDate) }.getOrElse { LocalDate.now() }
            return BookingApplyViewModel(application, roomId, date) as T
        }
    }
}

sealed class BookingEvent {
    data object Saved : BookingEvent()
    data class Error(val message: String) : BookingEvent()
}
