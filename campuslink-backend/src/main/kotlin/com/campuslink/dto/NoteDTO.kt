package com.campuslink.dto

import java.math.BigDecimal
import java.time.LocalDate

data class NoteDTO(
    val idNote: Long?,
    val moduleNom: String,
    val moduleCode: String,
    val valeur: BigDecimal,
    val remarque: String?,
    val dateNote: LocalDate?
)