package co.javeriana.eventos.data.repository

import co.javeriana.eventos.data.api.EventosApiService
import co.javeriana.eventos.data.model.CreateEventRequest
import co.javeriana.eventos.data.model.Event
import co.javeriana.eventos.data.model.RegisterRequest
import co.javeriana.eventos.data.model.Registration
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

@Singleton
class EventRepository @Inject constructor(
    private val api: EventosApiService
) {
    suspend fun getPublishedEvents(
        category: String? = null,
        modality: String? = null
    ): Result<List<Event>> = try {
        val response = api.getPublishedEvents(category, modality)
        if (response.isSuccessful) Result.Success(response.body()!!)
        else Result.Error("Error ${response.code()}: ${response.message()}")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error de conexión")
    }

    suspend fun getEventById(id: String): Result<Event> = try {
        val response = api.getEventById(id)
        if (response.isSuccessful) Result.Success(response.body()!!)
        else Result.Error("Evento no encontrado")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error de conexión")
    }

    suspend fun createEvent(request: CreateEventRequest): Result<Event> = try {
        val response = api.createEvent(request)
        if (response.isSuccessful) Result.Success(response.body()!!)
        else Result.Error("Error al crear evento: ${response.message()}")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error de conexión")
    }

    suspend fun register(eventId: String, userId: String): Result<Registration> = try {
        val response = api.register(RegisterRequest(eventId, userId))
        if (response.isSuccessful) Result.Success(response.body()!!)
        else Result.Error("Error al inscribirse: ${response.message()}")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error de conexión")
    }

    suspend fun getMyRegistrations(userId: String): Result<List<Registration>> = try {
        val response = api.getMyRegistrations(userId)
        if (response.isSuccessful) Result.Success(response.body()!!)
        else Result.Error("Error al obtener inscripciones")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error de conexión")
    }
}
