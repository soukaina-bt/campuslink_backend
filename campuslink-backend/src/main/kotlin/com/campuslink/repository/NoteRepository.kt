package com.campuslink.repository

import com.campuslink.model.Note
import com.campuslink.model.Etudiant
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NoteRepository : JpaRepository<Note, Long> {
    fun findByEtudiant(etudiant: Etudiant): List<Note>
    fun findByEtudiantIdPersonne(idPersonne: Long): List<Note>
}