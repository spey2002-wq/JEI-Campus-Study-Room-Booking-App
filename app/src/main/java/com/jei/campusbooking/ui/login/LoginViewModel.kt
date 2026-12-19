package com.jei.campusbooking.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jei.campusbooking.JEIApplication
import com.jei.campusbooking.data.PasswordHasher
import com.jei.campusbooking.data.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as JEIApplication
    private val session = SessionManager(application)

    private val _busy = MutableStateFlow(false)
    val busy = _busy

    private val _error = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val error = _error.asSharedFlow()

    private val _success = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val success = _success.asSharedFlow()

    fun login(email: String, password: String) {
        if (_busy.value) return
        if (email.isBlank() || password.isBlank()) {
            _error.tryEmit("Enter the university email and password.")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val user = app.bookingRepository.login(email, PasswordHasher.sha256(password))
            _busy.value = false
            if (user == null) {
                _error.emit("Email or password does not match a campus account.")
            } else {
                session.userId = user.userId
                _success.emit(Unit)
            }
        }
    }
}
