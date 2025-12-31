package com.campuslink.controller

import com.campuslink.dto.SignupRequest
import com.campuslink.model.*
import com.campuslink.repository.*
import org.springframework.http.ResponseEntity

import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import java.time.LocalTime

// ============================================================================
// DTOs pour Admin
// ============================================================================
data class CreateModuleRequest(
    val nomModule: String,
    val codeModule: String,
    val semestre: Int?,
    val description: String?,
    val idProfesseur: Long,
    val niveau: String = "2ITE-2"

)

data class CreateEmploiTempsRequest(
    val jourSemaine: String,
    val classe: String,
    val heureDebut: String, // "08:30"
    val heureFin: String,   // "10:00"
    val salle: String?,
    val typeSeance: String?,
    val idModule: Long,
    val idProfesseur : Long
)

data class BroadcastNotificationRequest(
    val titre: String,
    val message: String,
    val type: String?
)
data class SendNotificationRequest(
    val titre: String,
    val message: String,
    val type: String?,
    val userIds: List<Long>? // null = broadcast
)
// ============================================================================
// AdminController - CRUD Complet
// ============================================================================
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = ["*"])
@PreAuthorize("hasRole('ADMIN')")
class AdminController(
    private val personneRepository: PersonneRepository,
    private val etudiantRepository: EtudiantRepository,
    private val professeurRepository: ProfesseurRepository,
    private val moduleRepository: ModuleRepository,
    private val emploiTempsRepository: EmploiTempsRepository,
    private val notificationRepository: NotificationRepository,
    private val passwordEncoder: PasswordEncoder
) {

    // ========================================================================
    // GESTION DES UTILISATEURS
    // ========================================================================

    @GetMapping("/users")
    fun getAllUsers(): ResponseEntity<List<Map<String, Any?>>> {
        val users = personneRepository.findAll().map { personne ->
            mapOf(
                "id" to personne.idPersonne,
                "nom" to personne.nom,
                "prenom" to personne.prenom,
                "email" to personne.email,
                "role" to personne.role.name,
                "createdAt" to personne.createdAt.toString()
            )
        }
        return ResponseEntity.ok(users)
    }

    @GetMapping("/users/{id}")
    fun getUserById(@PathVariable id: Long): ResponseEntity<Map<String, Any?>> {
        val personne = personneRepository.findById(id)
            .orElseThrow { Exception("Utilisateur non trouvé") }

        val userInfo = mutableMapOf<String, Any?>(
            "id" to personne.idPersonne,
            "nom" to personne.nom,
            "prenom" to personne.prenom,
            "email" to personne.email,
            "role" to personne.role.name,
            "createdAt" to personne.createdAt.toString()
        )

        // Ajouter les infos spécifiques selon le rôle
        when (personne) {
            is Etudiant -> {
                userInfo["numeroEtudiant"] = personne.numeroEtudiant
                userInfo["niveau"] = personne.niveau
            }
            is Professeur -> {
                userInfo["numeroApogee"] = personne.numeroApogee
                userInfo["specialite"] = personne.specialite
            }
            is Admin -> {
                userInfo["departement"] = personne.departement
            }
        }

        return ResponseEntity.ok(userInfo)
    }

    @PostMapping("/create-etudiant")
    fun createEtudiant(@RequestBody request: SignupRequest): ResponseEntity<String> {
        if (personneRepository.existsByEmail(request.email)) {
            return ResponseEntity.badRequest().body("Email déjà utilisé")
        }

        val etudiant = Etudiant(
            numeroEtudiant = request.numeroEtudiant ?: return ResponseEntity.badRequest()
                .body("Numéro étudiant requis"),
            niveau = request.niveau
        ).apply {
            nom = request.nom
            prenom = request.prenom
            email = request.email
            password = passwordEncoder.encode(request.password)
            role = Role.ETUDIANT
        }

        etudiantRepository.save(etudiant)
        return ResponseEntity.ok("Étudiant créé: ${etudiant.email}")
    }
    @GetMapping("/professeurs")
    fun getAllProfesseurs(): ResponseEntity<List<Map<String, Any?>>> {
        val professeurs = professeurRepository.findAll().map { professeur ->
            mapOf(
                "idProfesseur" to professeur.idPersonne,
                "nom" to professeur.nom,
                "prenom" to professeur.prenom,
                "email" to professeur.email,
                "numeroApogee" to professeur.numeroApogee,
                "specialite" to professeur.specialite
            )
        }
        return ResponseEntity.ok(professeurs)
    }

    @PostMapping("/create-professeur")
    fun createProfesseur(@RequestBody request: SignupRequest): ResponseEntity<String> {
        if (personneRepository.existsByEmail(request.email)) {
            return ResponseEntity.badRequest().body("Email déjà utilisé")
        }

        val professeur = Professeur(
            numeroApogee = request.numeroApogee,
            specialite = request.specialite
        ).apply {
            nom = request.nom
            prenom = request.prenom
            email = request.email
            password = passwordEncoder.encode(request.password)
            role = Role.PROFESSEUR
        }

        professeurRepository.save(professeur)
        return ResponseEntity.ok("Professeur créé: ${professeur.email}")
    }

    @PutMapping("/users/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody request: SignupRequest
    ): ResponseEntity<String> {
        val personne = personneRepository.findById(id)
            .orElseThrow { Exception("Utilisateur non trouvé") }

        // Vérifier si l'email est déjà utilisé par un autre utilisateur
        if (request.email != personne.email && personneRepository.existsByEmail(request.email)) {
            return ResponseEntity.badRequest().body("Email déjà utilisé")
        }

        personne.nom = request.nom
        personne.prenom = request.prenom
        personne.email = request.email

        // Mettre à jour le mot de passe seulement s'il est fourni
        if (request.password.isNotBlank()) {
            personne.password = passwordEncoder.encode(request.password)
        }

        // Mettre à jour les champs spécifiques
        when (personne) {
            is Etudiant -> {
                personne.numeroEtudiant = request.numeroEtudiant ?: personne.numeroEtudiant
                personne.niveau = request.niveau
            }
            is Professeur -> {
                personne.numeroApogee = request.numeroApogee
                personne.specialite = request.specialite
            }
        }

        personneRepository.save(personne)
        return ResponseEntity.ok("Utilisateur mis à jour: ${personne.email}")
    }

    @DeleteMapping("/users/{id}")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<String> {
        if (!personneRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        personneRepository.deleteById(id)
        return ResponseEntity.ok("Utilisateur supprimé avec succès")
    }

    @PutMapping("/reset-password/{userId}")
    fun resetPassword(
        @PathVariable userId: Long,
        @RequestBody request: Map<String, String>
    ): ResponseEntity<String> {
        val newPassword = request["newPassword"]
            ?: return ResponseEntity.badRequest().body("Nouveau mot de passe requis")

        val personne = personneRepository.findById(userId)
            .orElseThrow { Exception("Utilisateur non trouvé") }

        personne.password = passwordEncoder.encode(newPassword)
        personneRepository.save(personne)

        return ResponseEntity.ok("Mot de passe réinitialisé pour: ${personne.email}")
    }

    // ========================================================================
    // GESTION DES MODULES
    // ========================================================================

    @PostMapping("/modules")
    fun createModule(@RequestBody request: CreateModuleRequest): ResponseEntity<Module> {
        // Vérifier si le code module existe déjà
        if (moduleRepository.findByCodeModule(request.codeModule) != null) {
            throw Exception("Le code module existe déjà")
        }

        val module = Module(
            nomModule = request.nomModule,
            codeModule = request.codeModule,
            semestre = request.semestre,
            description = request.description,
            professeur=professeurRepository
            .findById(request.idProfesseur)
            .orElse(null),
            niveau = request.niveau // prendra "2ITE-2" par défaut
        )

        val savedModule = moduleRepository.save(module)
        return ResponseEntity.ok(savedModule)
    }

    @PutMapping("/modules/{id}")
    fun updateModule(
        @PathVariable id: Long,
        @RequestBody request: CreateModuleRequest
    ): ResponseEntity<Module> {
        val module = moduleRepository.findById(id)
            .orElseThrow { Exception("Module non trouvé") }

        // Vérifier si le nouveau code module existe déjà (sauf pour ce module)
        if (request.codeModule != module.codeModule) {
            val existingModule = moduleRepository.findByCodeModule(request.codeModule)
            if (existingModule != null && existingModule.idModule != id) {
                throw Exception("Le code module existe déjà")
            }
        }

        module.nomModule = request.nomModule
        module.codeModule = request.codeModule
        module.semestre = request.semestre
        module.description = request.description
        module.professeur=professeurRepository
            .findById(id)
            .orElse(null)
        module.niveau=request.niveau

        val updatedModule = moduleRepository.save(module)
        return ResponseEntity.ok(updatedModule)
    }

    @DeleteMapping("/modules/{id}")
    fun deleteModule(@PathVariable id: Long): ResponseEntity<String> {
        if (!moduleRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        moduleRepository.deleteById(id)
        return ResponseEntity.ok("Module supprimé avec succès")
    }

    // ========================================================================
    // GESTION DE L'EMPLOI DU TEMPS
    // ========================================================================

    @PostMapping("/emploi-temps")
    fun createEmploiTemps(@RequestBody request: CreateEmploiTempsRequest): ResponseEntity<EmploiTemps> {
        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        val professeur = request.idProfesseur?.let {
            professeurRepository.findById(it).orElse(null)
        }

        val emploiTemps = EmploiTemps(
            module = module,
            professeur = professeur,
            jourSemaine = request.jourSemaine,
            classe=request.classe,
            heureDebut = LocalTime.parse(request.heureDebut),
            heureFin = LocalTime.parse(request.heureFin),
            salle = request.salle,
            typeSeance = request.typeSeance
        )

        val savedEmploi = emploiTempsRepository.save(emploiTemps)
        return ResponseEntity.ok(savedEmploi)
    }

    @PutMapping("/emploi-temps/{id}")
    fun updateEmploiTemps(
        @PathVariable id: Long,
        @RequestBody request: CreateEmploiTempsRequest
    ): ResponseEntity<EmploiTemps> {
        val emploiTemps = emploiTempsRepository.findById(id)
            .orElseThrow { Exception("Emploi du temps non trouvé") }

        val module = moduleRepository.findById(request.idModule)
            .orElseThrow { Exception("Module non trouvé") }

        val professeur = request.idProfesseur?.let {
            professeurRepository.findById(it).orElse(null)
        }

        emploiTemps.module = module
        emploiTemps.professeur = professeur
        emploiTemps.jourSemaine = request.jourSemaine
        emploiTemps.heureDebut = LocalTime.parse(request.heureDebut)
        emploiTemps.heureFin = LocalTime.parse(request.heureFin)
        emploiTemps.salle = request.salle
        emploiTemps.typeSeance = request.typeSeance

        val updatedEmploi = emploiTempsRepository.save(emploiTemps)
        return ResponseEntity.ok(updatedEmploi)
    }

    @DeleteMapping("/emploi-temps/{id}")
    fun deleteEmploiTemps(@PathVariable id: Long): ResponseEntity<String> {
        if (!emploiTempsRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }

        emploiTempsRepository.deleteById(id)
        return ResponseEntity.ok("Emploi du temps supprimé avec succès")
    }

    // ========================================================================
    // NOTIFICATIONS BROADCAST
    // ========================================================================

    @PostMapping("/notifications/broadcast")
    fun broadcastNotification(@RequestBody request: BroadcastNotificationRequest): ResponseEntity<String> {
        val allUsers = personneRepository.findAll()

        allUsers.forEach { personne ->
            val notification = Notification(
                destinataire = personne,
                titre = request.titre,
                message = request.message,
                type = request.type,
                lu = false
            )
            notificationRepository.save(notification)
        }

        return ResponseEntity.ok("Notification envoyée à ${allUsers.size} utilisateurs")
    }

    @PostMapping("/notifications/role/{role}")
    fun sendNotificationByRole(
        @PathVariable role: String,
        @RequestBody request: BroadcastNotificationRequest
    ): ResponseEntity<String> {
        val users = personneRepository.findAll().filter {
            it.role.name == role.uppercase()
        }

        users.forEach { personne ->
            val notification = Notification(
                destinataire = personne,
                titre = request.titre,
                message = request.message,
                type = request.type,
                lu = false
            )
            notificationRepository.save(notification)
        }

        return ResponseEntity.ok("Notification envoyée à ${users.size} utilisateurs avec le rôle $role")
    }

    // ========================================================================
    // STATISTIQUES
    // ========================================================================

    @GetMapping("/stats")
    fun getStatistics(): ResponseEntity<Map<String, Any>> {
        val totalUsers = personneRepository.count()
        val totalEtudiants = personneRepository.findAll().count { it.role == Role.ETUDIANT }
        val totalProfesseurs = personneRepository.findAll().count { it.role == Role.PROFESSEUR }
        val totalAdmins = personneRepository.findAll().count { it.role == Role.ADMIN }
        val totalModules = moduleRepository.count()
        val totalEmploiTemps = emploiTempsRepository.count()

        val stats = mapOf(
            "totalUsers" to totalUsers,
            "totalEtudiants" to totalEtudiants,
            "totalProfesseurs" to totalProfesseurs,
            "totalAdmins" to totalAdmins,
            "totalModules" to totalModules,
            "totalEmploiTemps" to totalEmploiTemps
        )

        return ResponseEntity.ok(stats)
    }

    // ========================================================================
    // INITIALISATION (À supprimer en production!)
    // ========================================================================

    @PostMapping("/init-admin")
    fun initAdmin(): ResponseEntity<String> {
        // Vérifier si un admin existe déjà
        val existingAdmin = personneRepository.findByEmail("admin@campuslink.com")
        if (existingAdmin.isPresent) {
            return ResponseEntity.badRequest().body("Admin existe déjà")
        }

        // Créer l'admin
        val admin = Admin(
            departement = "Administration"
        ).apply {
            nom = "Admin"
            prenom = "System"
            email = "admin@campuslink.com"
            password = passwordEncoder.encode("password123")
            role = Role.ADMIN
        }

        personneRepository.save(admin)
        return ResponseEntity.ok("Admin créé! Email: admin@campuslink.com, Password: password123")
    }
}