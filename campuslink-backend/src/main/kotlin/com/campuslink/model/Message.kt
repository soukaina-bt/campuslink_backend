package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "message")
data class Message(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_message")
    val idMessage: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_expediteur", nullable = false)
    var expediteur: Personne,

    @ManyToOne
    @JoinColumn(name = "id_destinataire", nullable = false)
    var destinataire: Personne,

    @Column(columnDefinition = "TEXT", nullable = false)
    var contenu: String,

    @Column(name = "date_envoi")
    val dateEnvoi: LocalDateTime = LocalDateTime.now(),

    var lu: Boolean = false
)
