package com.campuslink.contoller

import com.campuslink.dto.CoursDTO
import com.campuslink.repository.CoursRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cours")
@CrossOrigin(origins = ["*"])
class CoursController(private val coursRepository: CoursRepository) {

    @GetMapping
    fun getAllCours(): ResponseEntity<List<CoursDTO>> {
        val cours = coursRepository.findAll()
        val coursDTOs = cours.map { c ->
            CoursDTO(
                idCours = c.idCours,
                moduleNom = c.module.nomModule,
                contenu = c.contenu,
                type = c.type,
                dateCours = c.dateCours
            )
        }
        return ResponseEntity.ok(coursDTOs)
    }

    @GetMapping("/module/{idModule}")
    fun getCoursByModule(@PathVariable idModule: Long): ResponseEntity<List<CoursDTO>> {
        val cours = coursRepository.findByModuleIdModule(idModule)
        val coursDTOs = cours.map { c ->
            CoursDTO(
                idCours = c.idCours,
                moduleNom = c.module.nomModule,
                contenu = c.contenu,
                type = c.type,
                dateCours = c.dateCours
            )
        }
        return ResponseEntity.ok(coursDTOs)
    }
}