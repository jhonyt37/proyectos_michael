package co.javeriana.eventos.ui.catalog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.javeriana.eventos.data.model.Event
import co.javeriana.eventos.data.repository.EventRepository
import co.javeriana.eventos.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _events = MutableLiveData<List<Event>>()
    val events: LiveData<List<Event>> = _events

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentCategory: String? = null
    private var currentModality: String? = null

    init {
        loadEvents()
    }

    fun loadEvents(category: String? = currentCategory, modality: String? = currentModality) {
        currentCategory = category
        currentModality = modality
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = repository.getPublishedEvents(category, modality)) {
                is Result.Success -> _events.value = result.data
                is Result.Error   -> _error.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun filterByCategory(category: String?) = loadEvents(category = category)
    fun filterByModality(modality: String?) = loadEvents(modality = modality)
    fun clearFilters() = loadEvents(null, null)
}
