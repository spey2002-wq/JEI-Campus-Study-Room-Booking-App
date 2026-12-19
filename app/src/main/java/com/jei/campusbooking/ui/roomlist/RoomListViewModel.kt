package com.jei.campusbooking.ui.roomlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jei.campusbooking.JEIApplication
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.data.entity.StudyRoom
import com.jei.campusbooking.data.entity.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class RoomListViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as JEIApplication
    private val session = SessionManager(application)

    private val query = MutableStateFlow("")
    private val minCapacity = MutableStateFlow(0)

    val currentUser: StateFlow<User?> = flowOf(session.userId).flatMapLatest { id ->
        app.bookingRepository.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val rooms: StateFlow<List<StudyRoom>> = combine(
        app.roomRepository.observeAll(),
        query,
        minCapacity
    ) { rooms, text, capacity ->
        rooms.filter { room ->
            val matchesText = text.isBlank() ||
                room.roomName.contains(text, ignoreCase = true) ||
                room.building.contains(text, ignoreCase = true)
            room.capacity >= capacity && matchesText
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setMinCapacity(value: Int) {
        minCapacity.value = value
    }
}
