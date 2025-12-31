package com.campuslink.repository


import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import com.campuslink.model.Module
@Repository
interface ModuleRepository : JpaRepository<Module, Long> {
    fun findByCodeModule(codeModule: String): Module?
    fun findByProfesseurIdPersonne(idPersonne: Long): List<Module>
    fun findByNiveau(niveau: String): List<Module>

}

