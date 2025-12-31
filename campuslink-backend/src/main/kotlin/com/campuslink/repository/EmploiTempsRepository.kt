package com.campuslink.repository

import com.campuslink.model.EmploiTemps
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface EmploiTempsRepository : JpaRepository<EmploiTemps, Long> {
    fun findByJourSemaine(jourSemaine: String): List<EmploiTemps>
}