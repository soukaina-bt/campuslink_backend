package com.campuslink.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "note")
data class Note(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_note")
    val idNote: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_etudiant", nullable = false)
    var etudiant: Etudiant,

    @ManyToOne
    @JoinColumn(name = "id_module", nullable = false)
    var module: Module,

    @Column(nullable = false, precision = 5, scale = 2)
    var valeur: BigDecimal,

    @Column(columnDefinition = "TEXT")
    var remarque: String? = null,

    @Column(name = "date_note")
    var dateNote: LocalDate? = null
)
