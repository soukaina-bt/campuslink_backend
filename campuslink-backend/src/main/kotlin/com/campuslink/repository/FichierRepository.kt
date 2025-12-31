package com.campuslink.repository

import com.campuslink.model.Fichier
import com.campuslink.model.Module
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface FichierRepository : JpaRepository<Fichier, Long> {
    fun findByModule(module: Module): List<Fichier>
    fun countByUploaderIdPersonne(idPersonne: Long): Long

}