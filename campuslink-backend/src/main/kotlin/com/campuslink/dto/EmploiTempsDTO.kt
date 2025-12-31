package com.campuslink.dto

import java.time.LocalTime

data class EmploiTempsDTO(
    val idEmploi: Long?,
    val moduleNom: String,
    val moduleCode: String,
    val professeurNom: String?,
    val classe: String? ,
    val jourSemaine: String,
    val heureDebut: LocalTime,
    val heureFin: LocalTime,
    val salle: String?,
    val typeSeance: String?

)
