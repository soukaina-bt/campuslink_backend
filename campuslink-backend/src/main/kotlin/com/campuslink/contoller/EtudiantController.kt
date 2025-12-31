package com.campuslink.controller

import com.campuslink.dto.SignupRequest
import com.campuslink.model.*
import com.campuslink.repository.*
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import com.campuslink.service.UserDetailsImpl

import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import java.time.LocalTime
data class ModuleEtudiantDTO(
    val idModule:Long?,
    val nomModule: String,
    val codeModule: String,
    val semestre: Int?,
    val nomProf: String?,
    val prenomProf: String?
)
@RestController
@RequestMapping("/api/etudiant")
@CrossOrigin(origins = ["*"])
@PreAuthorize("hasRole('ETUDIANT')")
class EtudiantController(
    private val etudiantRepository: EtudiantRepository,
    private val moduleRepository: ModuleRepository
) {

    @GetMapping("/modules")
    fun getModulesForConnectedStudent(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<ModuleEtudiantDTO>> {
        val etudiant = etudiantRepository.findByEmail(userDetails.getUsername())
            .orElseThrow { Exception("Étudiant non trouvé") }

        val modules = moduleRepository.findByNiveau(etudiant.niveau ?: "")
            .map { module ->
                ModuleEtudiantDTO(
                    idModule=module.idModule,
                    nomModule = module.nomModule,
                    codeModule = module.codeModule,
                    semestre = module.semestre,
                    nomProf = module.professeur?.nom,
                    prenomProf = module.professeur?.prenom
                )
            }

        return ResponseEntity.ok(modules)
    }

}