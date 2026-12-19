package com.jei.campusbooking.ui.roomdetail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jei.campusbooking.JEIApplication
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.StudyRoom
import com.jei.campusbooking.data.entity.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class RoomDetailViewModel(application: Application, private val roomId: Long) : AndroidViewModel(application) {
    private val app = application as JEIApplication
    private val session = SessionManager(application)

    val selectedDate = MutableStateFlow(LocalDate.now())

    val room: StateFlow<StudyRoom?> = app.roomRepository.observeRoom(roomId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val slots: StateFlow<List<Reservation>> = selectedDate.flatMapLatest { date ->
        app.bookingRepository.observeSlots(roomId, date.toString())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentUser: StateFlow<User?> = flowOf(session.userId).flatMapLatest { id ->
        app.bookingRepository.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun shiftDate(days: Long) {
        selectedDate.value = selectedDate.value.plusDays(days)
    }

    fun setAvailability(available: Boolean) {
        viewModelScope.launch {
            app.roomRepository.setAvailability(roomId, available)
        }
    }

    class Factory(
        private val application: Application,
        private val roomId: Long
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            return RoomDetailViewModel(application, roomId) as T
        }
    }
}
