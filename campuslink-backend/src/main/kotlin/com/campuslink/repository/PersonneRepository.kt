package com.campuslink.repository

import com.campuslink.model.Personne
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface PersonneRepository : JpaRepository<Personne, Long> {
    fun findByEmail(email: String): Optional<Personne>
    fun existsByEmail(email: String): Boolean
}