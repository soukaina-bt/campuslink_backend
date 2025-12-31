package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "notification")
data class Notification(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notification")
    val idNotification: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_destinataire", nullable = false)
    var destinataire: Personne,

    @Column(nullable = false, length = 200)
    var titre: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var message: String,

    @Column(length = 50)
    var type: String? = null,

    var lu: Boolean = false,

    @Column(name = "date_creation")
    val dateCreation: LocalDateTime = LocalDateTime.now()
)
