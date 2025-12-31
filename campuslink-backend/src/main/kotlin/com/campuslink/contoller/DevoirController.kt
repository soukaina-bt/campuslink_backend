package com.campuslink.controller

import com.campuslink.model.*
import com.campuslink.repository.*
import com.campuslink.service.UserDetailsImpl
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.time.LocalDate
import java.time.LocalDateTime

// ============================================================================
// DTOs pour Devoirs
// ============================================================================
data class CreateDevoirRequest(
    val titre: String,
    val description: String?,
    val idModule: Long,
    val dateLimite: String // Format: "YYYY-MM-DD"
)

data class DevoirDTO(
    val idDevoir: Long?,
    val titre: String,
    val description: String?,
    val moduleNom: String,
    val moduleCode: String,
    val dateLimite: String?,
    val professeurNom: String?,
    val estRendu: Boolean = false,
    val fichierRendu: String? = null
)

data class DevoirSubmissionDTO(
    val idDevoir: Long,
    val idEtudiant: Long,
    val fichierPath: String,
    val dateSubmission: LocalDateTime
)

// ============================================================================
// DevoirController
// ============================================================================
@RestController
@RequestMapping("/api/devoirs")
@CrossOrigin(origins = ["*"])
class DevoirController(
    private val devoirRepository: DevoirRepository,
    private val moduleRepository: ModuleRepository,
    private val personneRepository: PersonneRepository,
    private val fichierRepository: FichierRepository
) {

    @Value("\${file.upload-dir}")
    private lateinit var uploadDir: String

    // ========================================================================
    // ENDPOINTS POUR TOUS (Authentifiés)
    // ========================================================================

    @GetMapping
    fun getAllDevoirs(): ResponseEntity<List<DevoirDTO>> {
        val devoirs = devoirRepository.findAll().map { devoir ->
            DevoirDTO(
                idDevoir = devoir.idDevoir,
                titre = devoir.titre,
                description = devoir.description,
                moduleNom = devoir.module.nomModule,
                moduleCode = devoir.module.codeModule,
                dateLimite = devoir.dateLimite?.toString(),
                professeurNom = devoir.professeur?.let { "${it.prenom} ${it.nom}" }
            )
        }
        return ResponseEntity.ok(devoirs)
    }

    @GetMapping("/{id}")
    fun getDevoirById(@PathVariable id: Long): ResponseEntity<DevoirDTO> {
        val devoir = devoirRepository.findById(id)
            .orElseThrow { Exception("Devoir non trouvé") }

        val devoirDTO = DevoirDTO(
            idDevoir = devoir.idDevoir,
            titre = devoir.titre,
            description = devoir.description,
            moduleNom = devoir.module.nomModule,
            moduleCode = devoir.module.codeModule,
            dateLimite = devoir.dateLimite?.toString(),
            professeurNom = devoir.professeur?.let { "${it.prenom} ${it.nom}" }
        )

        return ResponseEntity.ok(devoirDTO)
    }

    @GetMapping("/module/{moduleId}")
    fun getDevoirsByModule(@PathVariable moduleId: Long): ResponseEntity<List<DevoirDTO>> {
        val module = moduleRepository.findById(moduleId)
            .orElseThrow { Exception("Module non trouvé") }

        val devoirs = devoirRepository.findByModule(module).map { devoir ->
            DevoirDTO(
                idDevoir = devoir.idDevoir,
                titre = devoir.titre,
                description = devoir.description,
                moduleNom = devoir.module.nomModule,
                moduleCode = devoir.module.codeModule,
                dateLimite = devoir.dateLimite?.toString(),
                professeurNom = devoir.professeur?.let { "${it.prenom} ${it.nom}" }
            )
        }

        return ResponseEntity.ok(devoirs)
    }

    // ========================================================================
    // ENDPOINTS PROFESSEUR
    // ========================================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESSEUR', 'ADMIN')")
    fun createDevoir(
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @RequestBody request: CreateDevoirRequest
    ): ResponseEntity<DevoirDTO> {
        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        val professeur = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("Professeur non trouvé") }

        val devoir = Devoir(
            titre = request.titre,
            description = request.description,
            module = module,
            dateLimite = LocalDate.parse(request.dateLimite),
            professeur = if (professeur is Professeur) professeur else null
        )

        val savedDevoir = devoirRepository.save(devoir)

        return ResponseEntity.ok(DevoirDTO(
            idDevoir = savedDevoir.idDevoir,
            titre = savedDevoir.titre,
            description = savedDevoir.description,
            moduleNom = module.nomModule,
            moduleCode = module.codeModule,
            dateLimite = savedDevoir.dateLimite?.toString(),
            professeurNom = "${professeur.prenom} ${professeur.nom}"
        ))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSEUR', 'ADMIN')")
    fun updateDevoir(
        @PathVariable id: Long,
        @RequestBody request: CreateDevoirRequest
    ): ResponseEntity<DevoirDTO> {
        val devoir = devoirRepository.findById(id)
            .orElseThrow { Exception("Devoir non trouvé") }

        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        devoir.titre = request.titre
        devoir.description = request.description
        devoir.module = module
        devoir.dateLimite = LocalDate.parse(request.dateLimite)

        val updatedDevoir = devoirRepository.save(devoir)

        return ResponseEntity.ok(DevoirDTO(
            idDevoir = updatedDevoir.idDevoir,
            titre = updatedDevoir.titre,
            description = updatedDevoir.description,
            moduleNom = module.nomModule,
            moduleCode = module.codeModule,
            dateLimite = updatedDevoir.dateLimite?.toString(),
            professeurNom = updatedDevoir.professeur?.let { "${it.prenom} ${it.nom}" }
        ))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSEUR', 'ADMIN')")
    fun deleteDevoir(@PathVariable id: Long): ResponseEntity<String> {
        if (!devoirRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        devoirRepository.deleteById(id)
        return ResponseEntity.ok("Devoir supprimé avec succès")
    }

    // ========================================================================
    // ENDPOINTS ÉTUDIANT - SOUMISSION DE DEVOIRS
    // ========================================================================

    @GetMapping("/etudiant/mes-devoirs")
    @PreAuthorize("hasRole('ETUDIANT')")
    fun getMesDevoirs(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<DevoirDTO>> {
        // Récupérer tous les devoirs
        val devoirs = devoirRepository.findAll().map { devoir ->
            // Vérifier si l'étudiant a déjà rendu ce devoir
            val fichierRendu = fichierRepository.findAll().find { fichier ->
                fichier.uploader.idPersonne == userDetails.id &&
                        fichier.nomFichier.contains("devoir_${devoir.idDevoir}")
            }

            DevoirDTO(
                idDevoir = devoir.idDevoir,
                titre = devoir.titre,
                description = devoir.description,
                moduleNom = devoir.module.nomModule,
                moduleCode = devoir.module.codeModule,
                dateLimite = devoir.dateLimite?.toString(),
                professeurNom = devoir.professeur?.let { "${it.prenom} ${it.nom}" },
                estRendu = fichierRendu != null,
                fichierRendu = fichierRendu?.nomFichier
            )
        }

        return ResponseEntity.ok(devoirs)
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('ETUDIANT')")
    fun submitDevoir(
        @PathVariable id: Long,
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<String> {
        try {
            val devoir = devoirRepository.findById(id)
                .orElseThrow { Exception("Devoir non trouvé") }

            val etudiant = personneRepository.findById(userDetails.id)
                .orElseThrow { Exception("Étudiant non trouvé") }

            // Vérifier la date limite
            if (devoir.dateLimite != null && LocalDate.now().isAfter(devoir.dateLimite)) {
                return ResponseEntity.badRequest().body("La date limite est dépassée")
            }

            // Créer le dossier de devoirs
            val devoirsPath = Paths.get(uploadDir, "devoirs")
            if (!Files.exists(devoirsPath)) {
                Files.createDirectories(devoirsPath)
            }

            // Sauvegarder le fichier
            val fileName = "devoir_${id}_etudiant_${userDetails.id}_${file.originalFilename}"
            val filePath = devoirsPath.resolve(fileName)
            Files.copy(file.inputStream, filePath, StandardCopyOption.REPLACE_EXISTING)

            // Enregistrer dans la table fichier
            val fichier = Fichier(
                nomFichier = fileName,
                cheminFichier = filePath.toString(),
                typeFichier = file.contentType,
                taille = file.size,
                uploader = etudiant,
                module = devoir.module
            )
            fichierRepository.save(fichier)

            // Mettre à jour le devoir
            devoir.fichierRendu = filePath.toString()
            devoirRepository.save(devoir)

            return ResponseEntity.ok("Devoir soumis avec succès")
        } catch (e: Exception) {
            return ResponseEntity.badRequest().body("Erreur lors de la soumission: ${e.message}")
        }
    }

    @GetMapping("/{id}/status")
    @PreAuthorize("hasRole('ETUDIANT')")
    fun getDevoirStatus(
        @PathVariable id: Long,
        @AuthenticationPrincipal userDetails: UserDetailsImpl
    ): ResponseEntity<Map<String, Any>> {
        val devoir = devoirRepository.findById(id)
            .orElseThrow { Exception("Devoir non trouvé") }

        val fichierRendu = fichierRepository.findAll().find { fichier ->
            fichier.uploader.idPersonne == userDetails.id &&
                    fichier.nomFichier.contains("devoir_${id}")
        }

        val status = mapOf(
            "estRendu" to (fichierRendu != null),
            "fichierNom" to (fichierRendu?.nomFichier ?: ""),
            "dateSubmission" to (fichierRendu?.dateUpload?.toString() ?: ""),
            "dateLimite" to (devoir.dateLimite?.toString() ?: ""),
            "estEnRetard" to (devoir.dateLimite != null && LocalDate.now().isAfter(devoir.dateLimite))
        )

        return ResponseEntity.ok(status)
    }

    // ========================================================================
    // TÉLÉCHARGEMENT
    // ========================================================================

    @GetMapping("/download/{fichierNom}")
    fun downloadDevoir(@PathVariable fichierNom: String): ResponseEntity<Resource> {
        try {
            val filePath = Paths.get(uploadDir, "devoirs", fichierNom)
            val resource = UrlResource(filePath.toUri())

            if (resource.exists() && resource.isReadable) {
                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fichierNom\"")
                    .body(resource)
            } else {
                return ResponseEntity.notFound().build()
            }
        } catch (e: Exception) {
            return ResponseEntity.badRequest().build()
        }
    }
}