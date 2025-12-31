package com.campuslink.contoller

import com.campuslink.dto.NoteDTO
import com.campuslink.repository.NoteRepository
import com.campuslink.service.UserDetailsImpl
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/etudiant/notes")
@CrossOrigin(origins = ["*"])
class NoteController(private val noteRepository: NoteRepository) {

    @GetMapping
    fun getMesNotes(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<NoteDTO>> {
        val notes = noteRepository.findByEtudiantIdPersonne(userDetails.id)
        val noteDTOs = notes.map { note ->
            NoteDTO(
                idNote = note.idNote,
                moduleNom = note.module.nomModule,
                moduleCode = note.module.codeModule,
                valeur = note.valeur,
                remarque = note.remarque,
                dateNote = note.dateNote
            )
        }
        return ResponseEntity.ok(noteDTOs)
    }
}