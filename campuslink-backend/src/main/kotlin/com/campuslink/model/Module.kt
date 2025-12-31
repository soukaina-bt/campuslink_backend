package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "module")
data class Module(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_module")
    val idModule: Long? = null,

    @Column(name = "nom_module", nullable = false, length = 150)
    var nomModule: String = "",

    @Column(name = "code_module", unique = true, nullable = false, length = 50)
    var codeModule: String = "",

    var semestre: Int? = null,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @ManyToOne
    @JoinColumn(name =  "id_personne")
    var professeur: Professeur?,
    @Column(name = "niveau", length = 50)
    var niveau: String = "2ITE-2"
)
