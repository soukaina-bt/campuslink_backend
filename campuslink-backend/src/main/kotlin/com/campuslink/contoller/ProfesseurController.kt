package com.campuslink.controller

import com.campuslink.dto.NoteDTO
import com.campuslink.model.*
import com.campuslink.repository.*
import com.campuslink.service.UserDetailsImpl
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate

// ============================================================================
// DTOs pour Professeur
// ============================================================================
data class CreateNoteRequest(
    val idEtudiant: Long,
    val idModule: Long,
    val valeur: Double,
    val remarque: String?
)

data class UpdateNoteRequest(
    val valeur: Double,
    val remarque: String?
)

data class EtudiantInfoDTO(
    val idEtudiant: Long,
    val nom: String,
    val prenom: String,
    val email: String,
    val numeroEtudiant: String,
    val niveau: String?
)

// ============================================================================
// ProfesseurController
// ============================================================================
@RestController
@RequestMapping("/api/professeur")
@CrossOrigin(origins = ["*"])
@PreAuthorize("hasAnyRole('PROFESSEUR', 'ADMIN')")
class ProfesseurController(
    private val noteRepository: NoteRepository,
    private val etudiantRepository: EtudiantRepository,
    private val moduleRepository: ModuleRepository,
    private val coursRepository: CoursRepository,
    private val fichierRepository: FichierRepository,
    private val personneRepository: PersonneRepository,
    private val professeurRepository: ProfesseurRepository,
    private val devoirRepository: DevoirRepository
) {

    // ========================================================================
    // GESTION DES NOTES
    // ========================================================================

    @PostMapping("/notes")
    fun addNote(
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @RequestBody request: CreateNoteRequest
    ): ResponseEntity<NoteDTO> {
        val etudiant = etudiantRepository.findById(request.idEtudiant)
            .orElseThrow { Exception("Étudiant non trouvé") }

        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        val note = Note(
            etudiant = etudiant,
            module = module,
            valeur = BigDecimal.valueOf(request.valeur),
            remarque = request.remarque,
            dateNote = LocalDate.now()
        )

        val savedNote = noteRepository.save(note)

        return ResponseEntity.ok(NoteDTO(
            idNote = savedNote.idNote,
            moduleNom = module.nomModule,
            moduleCode = module.codeModule,
            valeur = savedNote.valeur,
            remarque = savedNote.remarque,
            dateNote = savedNote.dateNote
        ))
    }
    @GetMapping("/mes-modules")
    fun getMesModules(
        @AuthenticationPrincipal userDetails: UserDetailsImpl
    ): ResponseEntity<List<Module>> {

        val professeur = professeurRepository
            .findByIdPersonne(userDetails.id)
            ?: throw Exception("Professeur non trouvé")

        val modules = moduleRepository
            .findByProfesseurIdPersonne(professeur.idPersonne!!)

        return ResponseEntity.ok(modules)
    }

    @PutMapping("/notes/{id}")
    fun updateNote(
        @PathVariable id: Long,
        @RequestBody request: UpdateNoteRequest
    ): ResponseEntity<NoteDTO> {
        val note = noteRepository.findById(id)
            .orElseThrow { Exception("Note non trouvée") }

        note.valeur = BigDecimal.valueOf(request.valeur)
        note.remarque = request.remarque

        val updatedNote = noteRepository.save(note)

        return ResponseEntity.ok(NoteDTO(
            idNote = updatedNote.idNote,
            moduleNom = updatedNote.module.nomModule,
            moduleCode = updatedNote.module.codeModule,
            valeur = updatedNote.valeur,
            remarque = updatedNote.remarque,
            dateNote = updatedNote.dateNote
        ))
    }

    @DeleteMapping("/notes/{id}")
    fun deleteNote(@PathVariable id: Long): ResponseEntity<String> {
        if (!noteRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        noteRepository.deleteById(id)
        return ResponseEntity.ok("Note supprimée avec succès")
    }

    @GetMapping("/notes/module/{moduleId}")
    fun getNotesByModule(@PathVariable moduleId: Long): ResponseEntity<List<Map<String, Any?>>> {
        val module = moduleRepository.findById(moduleId)
            .orElseThrow { Exception("Module non trouvé") }

        val notes = noteRepository.findAll().filter { it.module.idModule == moduleId }

        val notesWithEtudiants = notes.map { note ->
            mapOf(
                "idNote" to note.idNote,
                "etudiantNom" to "${note.etudiant.prenom} ${note.etudiant.nom}",
                "numeroEtudiant" to note.etudiant.numeroEtudiant,
                "valeur" to note.valeur.toDouble(),
                "remarque" to note.remarque,
                "dateNote" to note.dateNote.toString()
            )
        }

        return ResponseEntity.ok(notesWithEtudiants)
    }

    // ========================================================================
    // GESTION DES ÉTUDIANTS
    // ========================================================================

    @GetMapping("/etudiants")
    fun getAllEtudiants(): ResponseEntity<List<EtudiantInfoDTO>> {
        val etudiants = etudiantRepository.findAll().map { etudiant ->
            EtudiantInfoDTO(
                idEtudiant = etudiant.idPersonne!!,
                nom = etudiant.nom,
                prenom = etudiant.prenom,
                email = etudiant.email,
                numeroEtudiant = etudiant.numeroEtudiant,
                niveau = etudiant.niveau
            )
        }
        return ResponseEntity.ok(etudiants)
    }

    @GetMapping("/etudiants/module/{moduleId}")
    fun getEtudiantsByModule(@PathVariable moduleId: Long): ResponseEntity<List<EtudiantInfoDTO>> {
        val module = moduleRepository.findById(moduleId)
            .orElseThrow { Exception("Module non trouvé") }

        // Étudiants qui ont le même niveau que le module
        val etudiants = etudiantRepository.findByNiveau(module.niveau).map { etudiant ->
            EtudiantInfoDTO(
                idEtudiant = etudiant.idPersonne!!,
                nom = etudiant.nom,
                prenom = etudiant.prenom,
                email = etudiant.email,
                numeroEtudiant = etudiant.numeroEtudiant,
                niveau = etudiant.niveau
            )
        }

        return ResponseEntity.ok(etudiants)
    }
    // ========================================================================
    // MES COURS
    // ========================================================================

    @GetMapping("/mes-cours")
    fun getMesCours(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<Map<String, Any?>>> {
        val professeur = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("Professeur non trouvé") }

        // Récupérer les fichiers uploadés par ce professeur
        val mesFichiers = fichierRepository.findAll().filter {
            it.uploader.idPersonne == userDetails.id
        }

        val fichiersDTOs = mesFichiers.map { fichier ->
            mapOf(
                "idFichier" to fichier.idFichier,
                "nomFichier" to fichier.nomFichier,
                "typeFichier" to fichier.typeFichier,
                "taille" to fichier.taille,
                "moduleNom" to (fichier.module?.nomModule ?: "Non associé"),
                "dateUpload" to fichier.dateUpload.toString()
            )
        }

        return ResponseEntity.ok(fichiersDTOs)
    }

    // ========================================================================
    // STATISTIQUES
    // ========================================================================

    @GetMapping("/stats")
    fun getStats(
        @AuthenticationPrincipal userDetails: UserDetailsImpl
    ): ResponseEntity<Map<String, Any>> {

        // 1️⃣ Récupérer le professeur
        val professeur = professeurRepository
            .findByIdPersonne(userDetails.id)
            ?: throw Exception("Professeur non trouvé")


        // 2️⃣ Récupérer les modules du prof
        val modules = moduleRepository
            .findByProfesseurIdPersonne(professeur.idPersonne!!)

        val statsParModule: Map<String, Map<String, Any>> =
            modules.associate { module ->

                val nbEtudiants = etudiantRepository.countByNiveau(module.niveau)

            val totalDevoirs = devoirRepository
                .countByProfesseur(professeur)

            val totalCoursUploades = fichierRepository
                .countByUploaderIdPersonne(professeur.idPersonne!!)

            module.nomModule to mapOf(
                "nbEtudiants" to nbEtudiants,
                "totalDevoirs" to totalDevoirs,
                "totalCoursUploadés" to totalCoursUploades
            )
        }


        // 4️⃣ Retour final
        return ResponseEntity.ok(statsParModule)
    }

}