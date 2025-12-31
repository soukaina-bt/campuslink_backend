package com.campuslink.dto

import java.time.LocalDateTime

data class MessageDTO(
    val idMessage: Long?,
    val expediteurId: Long,
    val expediteurNom: String,
    val destinataireId: Long,
    val destinataireNom: String,
    val contenu: String,
    val dateEnvoi: LocalDateTime,
    val lu: Boolean
)

data class SendMessageRequest(
    val destinataireId: Long,
    val contenu: String
)