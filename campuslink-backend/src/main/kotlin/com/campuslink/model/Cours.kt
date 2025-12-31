package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "cours")
data class Cours(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cours")
    val idCours: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_module", nullable = false)
    var module: Module,

    @Column(columnDefinition = "TEXT")
    var contenu: String? = null,

    @Column(length = 50)
    var type: String? = null,

    @Column(name = "date_cours")
    var dateCours: LocalDate? = null,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
)