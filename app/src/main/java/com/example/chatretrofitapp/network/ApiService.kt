package com.example.chatretrofitapp.network

import com.example.chatretrofitapp.data.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("personas")
    suspend fun getPersonas(): List<PersonaDTO>

    @POST("personas")
    suspend fun createPersona(@Body body: PersonaRequest): PersonaDTO

    @GET("mensajes")
    suspend fun getMensajes(): List<MensajeDTO>

    @POST("mensajes")
    suspend fun sendMensaje(@Body body: MensajeRequest): MensajeDTO
}