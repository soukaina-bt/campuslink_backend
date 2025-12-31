package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "devoir")
data class Devoir(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devoir")
    val idDevoir: Long? = null,

    @Column(nullable = false, length = 200)
    var titre: String,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @ManyToOne
    @JoinColumn(name = "id_module", nullable = false)
    var module: Module,

    @Column(name = "date_limite")
    var dateLimite: LocalDate? = null,

    @Column(name = "fichier_rendu", length = 500)
    var fichierRendu: String? = null,

    @Column(name = "date_limite_time")
    var dateLimiteTime: LocalDateTime? = null,

    @ManyToOne
    @JoinColumn(name = "id_professeur")
    var professeur: Professeur? = null
)