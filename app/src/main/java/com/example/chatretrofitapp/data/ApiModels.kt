package com.example.chatretrofitapp.data

data class PersonaDTO(
    val id: Long,
    val nombre: String
)

data class MensajeDTO(
    val id: Long,
    val persona_id: Long,
    val mensaje: String,
    val persona: PersonaDTO? = null
)

data class PersonaRequest(
    val nombre: String
)

data class MensajeRequest(
    val persona_id: Long,
    val mensaje: String
)