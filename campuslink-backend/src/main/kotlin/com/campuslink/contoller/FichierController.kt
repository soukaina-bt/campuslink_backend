package com.campuslink.contoller

import com.campuslink.model.Fichier
import com.campuslink.model.Module as ModuleEntity  // ✅ SOLUTION: Alias pour éviter le conflit
import com.campuslink.repository.FichierRepository
import com.campuslink.repository.ModuleRepository
import com.campuslink.repository.PersonneRepository
import com.campuslink.service.UserDetailsImpl
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import com.campuslink.model.TypeFichierAssociation

@RestController
@RequestMapping("/api/fichiers")
@CrossOrigin(origins = ["*"])
class FichierController(
    private val fichierRepository: FichierRepository,
    private val personneRepository: PersonneRepository,
    private val moduleRepository: ModuleRepository
) {

    @Value("\${file.upload-dir}")
    private lateinit var uploadDir: String

    @PostMapping("/upload")
    fun uploadFile(
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @RequestParam("file") file: MultipartFile,
        @RequestParam("moduleId", required = false) moduleId: Long?,
        @RequestParam("typeAssociation") typeAssociation: TypeFichierAssociation
    ): ResponseEntity<String> {
        try {
            val personne = personneRepository.findById(userDetails.id)
                .orElseThrow { Exception("User not found") }

            // Créer le répertoire si nécessaire
            val uploadPath = Paths.get(uploadDir)
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath)
            }

            // Sauvegarder le fichier
            val fileName = "${System.currentTimeMillis()}_${file.originalFilename}"
            val filePath = uploadPath.resolve(fileName)
            Files.copy(file.inputStream, filePath, StandardCopyOption.REPLACE_EXISTING)

            // Récupérer le module
            val module: ModuleEntity? = moduleId?.let {
                moduleRepository.findById(it).orElse(null)
            }

            // Créer l'entité Fichier
            val fichier = Fichier(
                nomFichier = file.originalFilename ?: fileName,
                cheminFichier = filePath.toString(),
                typeFichier = file.contentType,
                taille = file.size,
                uploader = personne,
                module = module,
                typeAssociation = typeAssociation
            )

            fichierRepository.save(fichier)
            return ResponseEntity.ok("File uploaded successfully: ${file.originalFilename}")
        } catch (e: Exception) {
            return ResponseEntity.badRequest().body("Upload failed: ${e.message}")
        }
    }

    @GetMapping("/{id}/download")
    fun downloadFile(@PathVariable id: Long): ResponseEntity<Resource> {
        val fichier = fichierRepository.findById(id)
            .orElseThrow { Exception("File not found") }

        val filePath = Paths.get(fichier.cheminFichier)
        val resource = UrlResource(filePath.toUri())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"${fichier.nomFichier}\"")
            .body(resource)
    }

    @GetMapping
    fun getAllFichiers(): ResponseEntity<List<Fichier>> {
        return ResponseEntity.ok(fichierRepository.findAll())
    }

    @GetMapping("/module/{moduleId}")
    fun getFichiersByModule(@PathVariable moduleId: Long): ResponseEntity<List<Fichier>> {
        val module: ModuleEntity = moduleRepository.findById(moduleId)
            .orElseThrow { Exception("Module not found") }

        val fichiers = fichierRepository.findByModule(module)
        return ResponseEntity.ok(fichiers)
    }
}