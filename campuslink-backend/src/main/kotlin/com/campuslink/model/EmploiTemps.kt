package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalTime

@Entity
@Table(name = "emploi_temps")
data class EmploiTemps(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_emploi")
    val idEmploi: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_module", nullable = false)
    var module: Module,

    @ManyToOne
    @JoinColumn(name = "id_professeur")
    var professeur: Professeur? = null,

    @Column(name = "jour_semaine", nullable = false, length = 20)
    var jourSemaine: String,
    @Column(name = "classe", nullable = false, length = 20)
    val classe: String,

    @Column(name = "heure_debut", nullable = false)
    var heureDebut: LocalTime,

    @Column(name = "heure_fin", nullable = false)
    var heureFin: LocalTime,

    @Column(length = 50)
    var salle: String? = null,

    @Column(name = "type_seance", length = 50)
    var typeSeance: String? = null
)
