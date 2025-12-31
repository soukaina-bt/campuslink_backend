package com.campuslink.dto

import java.time.LocalDate

data class CoursDTO(
    val idCours: Long?,
    val moduleNom: String,
    val contenu: String?,
    val type: String?,
    val dateCours: LocalDate?
)
