package com.campuslink.repository

import com.campuslink.model.Cours
import com.campuslink.model.Module
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CoursRepository : JpaRepository<Cours, Long> {
    fun findByModule(module: Module): List<Cours>
    fun findByModuleIdModule(idModule: Long): List<Cours>
}