package com.campuslink.contoller

import com.campuslink.model.Module
import com.campuslink.repository.ModuleRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/modules")
@CrossOrigin(origins = ["*"])
class ModuleController(private val moduleRepository: ModuleRepository) {

    @GetMapping
    fun getAllModules(): ResponseEntity<List<Module>> {
        return ResponseEntity.ok(moduleRepository.findAll())
    }

    @GetMapping("/{id}")
    fun getModuleById(@PathVariable id: Long): ResponseEntity<Module> {
        val module = moduleRepository.findById(id)
            .orElseThrow { Exception("Module not found") }
        return ResponseEntity.ok(module)
    }
}
