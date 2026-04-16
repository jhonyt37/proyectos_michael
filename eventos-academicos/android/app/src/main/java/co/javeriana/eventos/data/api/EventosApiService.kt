package co.javeriana.eventos.data.api

import co.javeriana.eventos.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface EventosApiService {

    // ── Eventos ────────────────────────────────────────────────────────────────

    @GET("events/published")
    suspend fun getPublishedEvents(
        @Query("category") category: String? = null,
        @Query("modality") modality: String? = null
    ): Response<List<Event>>

    @GET("events/{id}")
    suspend fun getEventById(@Path("id") id: String): Response<Event>

    @POST("events")
    suspend fun createEvent(@Body request: CreateEventRequest): Response<Event>

    @POST("events/{id}/publish")
    suspend fun publishEvent(@Path("id") id: String): Response<Event>

    @POST("events/{id}/cancel")
    suspend fun cancelEvent(@Path("id") id: String): Response<Event>

    // ── Inscripciones ──────────────────────────────────────────────────────────

    @POST("registrations")
    suspend fun register(@Body request: RegisterRequest): Response<Registration>

    @POST("registrations/{id}/cancel")
    suspend fun cancelRegistration(@Path("id") id: String): Response<Registration>

    @GET("registrations/user/{userId}")
    suspend fun getMyRegistrations(@Path("userId") userId: String): Response<List<Registration>>

    @GET("registrations/event/{eventId}")
    suspend fun getEventRegistrations(@Path("eventId") eventId: String): Response<List<Registration>>
}
