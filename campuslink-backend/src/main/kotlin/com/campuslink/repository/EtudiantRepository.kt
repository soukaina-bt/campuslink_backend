package com.campuslink.repository

import com.campuslink.model.Etudiant
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface EtudiantRepository : JpaRepository<Etudiant, Long> {
    fun findByNumeroEtudiant(numeroEtudiant: String): Etudiant?
    fun findByNiveau(niveau: String): List<Etudiant>
    fun countByNiveau(niveau: String): Long
    // Ajouter cette méthode pour récupérer l'étudiant connecté
    fun findByEmail(email: String): java.util.Optional<Etudiant>
}