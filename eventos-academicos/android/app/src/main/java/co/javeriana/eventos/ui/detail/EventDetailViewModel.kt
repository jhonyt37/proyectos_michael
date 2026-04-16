package co.javeriana.eventos.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.javeriana.eventos.data.model.Event
import co.javeriana.eventos.data.model.Registration
import co.javeriana.eventos.data.repository.EventRepository
import co.javeriana.eventos.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _event = MutableLiveData<Event?>()
    val event: LiveData<Event?> = _event

    private val _registration = MutableLiveData<Registration?>()
    val registration: LiveData<Registration?> = _registration

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    fun loadEvent(eventId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getEventById(eventId)) {
                is Result.Success -> _event.value = result.data
                is Result.Error   -> _message.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun register(eventId: String, userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.register(eventId, userId)) {
                is Result.Success -> {
                    _registration.value = result.data
                    _message.value = when (result.data.status) {
                        "CONFIRMED"  -> "¡Inscripción confirmada!"
                        "WAITLISTED" -> "Estás en lista de espera"
                        "PENDING"    -> "Inscripción pendiente de pago"
                        else         -> "Inscripción registrada"
                    }
                }
                is Result.Error -> _message.value = result.message
            }
            _isLoading.value = false
        }
    }
}
