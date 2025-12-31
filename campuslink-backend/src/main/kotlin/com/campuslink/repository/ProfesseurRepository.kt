package com.campuslink.repository
import com.campuslink.model.Professeur
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProfesseurRepository : JpaRepository<Professeur, Long>{
    fun findByIdPersonne(idPersonne: Long): Professeur?
}