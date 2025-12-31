package com.campuslink.contoller

import com.campuslink.dto.EmploiTempsDTO
import com.campuslink.repository.EmploiTempsRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.security.access.prepost.PreAuthorize
import com.campuslink.controller.CreateEmploiTempsRequest
import org.springframework.security.core.annotation.AuthenticationPrincipal
import com.campuslink.service.UserDetailsImpl
import com.campuslink.repository.PersonneRepository
import com.campuslink.repository.ModuleRepository
import java.time.LocalTime
import com.campuslink.model.Professeur
import com.campuslink.model.EmploiTemps
@RestController
@RequestMapping("/api/emploi-temps")
@CrossOrigin(origins = ["*"])
class EmploiTempsController(
    private val emploiTempsRepository: EmploiTempsRepository,
    private val moduleRepository: ModuleRepository,
    private val personneRepository: PersonneRepository
) {

    @GetMapping
    fun getAllEmploiTemps(): ResponseEntity<List<EmploiTempsDTO>> {
        val emplois = emploiTempsRepository.findAll()
        val emploiDTOs = emplois.map { e ->
            EmploiTempsDTO(
                idEmploi = e.idEmploi,
                moduleNom = e.module.nomModule,
                moduleCode = e.module.codeModule,
                professeurNom = e.professeur?.let { "${it.prenom} ${it.nom}" },
                classe= e.classe,
                jourSemaine = e.jourSemaine,
                heureDebut = e.heureDebut,
                heureFin = e.heureFin,
                salle = e.salle,
                typeSeance = e.typeSeance
            )
        }
        return ResponseEntity.ok(emploiDTOs)
    }

    // ✅ AJOUT ICI
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSEUR')")
    fun deleteEmploiTemps(@PathVariable id: Long): ResponseEntity<String> {
        if (!emploiTempsRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        emploiTempsRepository.deleteById(id)
        return ResponseEntity.ok("Emploi du temps supprimé avec succès")
    }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createEmploiTemps(
        @RequestBody request: CreateEmploiTempsRequest,
        @AuthenticationPrincipal userDetails: UserDetailsImpl
    ): ResponseEntity<EmploiTempsDTO> {

        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        val professeur = personneRepository.findById(userDetails.id)
            .orElse(null) as? Professeur

        val emploiTemps = EmploiTemps(
            module = module,
            professeur = professeur,
            jourSemaine = request.jourSemaine,
            classe = request.classe,
            heureDebut = LocalTime.parse(request.heureDebut),
            heureFin = LocalTime.parse(request.heureFin),
            salle = request.salle,
            typeSeance = request.typeSeance
        )

        val saved = emploiTempsRepository.save(emploiTemps)

        return ResponseEntity.ok(saved.toDto())
    }
    fun EmploiTemps.toDto() = EmploiTempsDTO(
        idEmploi = idEmploi,
        moduleNom = module.nomModule,
        moduleCode = module.codeModule,
        professeurNom = professeur?.let { "${it.prenom} ${it.nom}" },
        classe = classe,
        jourSemaine = jourSemaine,
        heureDebut = heureDebut,
        heureFin = heureFin,
        salle = salle,
        typeSeance = typeSeance
    )


}
