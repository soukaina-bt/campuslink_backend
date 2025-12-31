package com.campuslink.repository

import com.campuslink.model.Devoir
import com.campuslink.model.Professeur
import com.campuslink.model.Module
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface DevoirRepository : JpaRepository<Devoir, Long> {
    fun findByModule(module: Module): List<Devoir>
    fun countByProfesseur(professeur: Professeur): Long
    fun countByProfesseurIdPersonne(idPersonne: Long): Long


}