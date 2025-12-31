package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "refresh_token")
data class RefreshToken(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(unique = true, nullable = false, length = 500)
    var token: String,

    @ManyToOne
    @JoinColumn(name = "id_personne", nullable = false)
    var personne: Personne,

    @Column(name = "expiry_date", nullable = false)
    var expiryDate: LocalDateTime,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
)