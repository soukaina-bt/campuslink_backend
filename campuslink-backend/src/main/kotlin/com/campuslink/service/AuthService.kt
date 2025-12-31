package com.campuslink.service

import com.campuslink.dto.*
import com.campuslink.model.*
import com.campuslink.repository.*
import com.campuslink.security.JwtUtils
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val authenticationManager: AuthenticationManager,
    private val personneRepository: PersonneRepository,
    private val etudiantRepository: EtudiantRepository,
    private val professeurRepository: ProfesseurRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtils: JwtUtils
) {

    fun login(loginRequest: LoginRequest): AuthResponse {
        try {
            // Vérifier que l'utilisateur existe
            val personne = personneRepository.findByEmail(loginRequest.email)
                .orElseThrow {
                    println("❌ Utilisateur non trouvé: ${loginRequest.email}")
                    Exception("Email ou mot de passe incorrect")
                }

            println("✅ Utilisateur trouvé: ${personne.email}, Role: ${personne.role}")
            println("🔑 Hash du mot de passe en DB: ${personne.password.take(30)}...")

            // Authentifier
            val authentication = try {
                authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken(
                        loginRequest.email,
                        loginRequest.password
                    )
                )
            } catch (e: BadCredentialsException) {
                println("❌ Mauvais identifiants pour: ${loginRequest.email}")
                println("❌ Erreur: ${e.message}")
                throw Exception("Email ou mot de passe incorrect")
            }

            println("✅ Authentification réussie!")

            SecurityContextHolder.getContext().authentication = authentication
            val jwt = jwtUtils.generateToken(authentication)

            println("✅ Token JWT généré: ${jwt.take(30)}...")

            return AuthResponse(
                token = jwt,
                refreshToken = "refresh-token-placeholder",
                id = personne.idPersonne!!,
                email = personne.email,
                nom = personne.nom,
                prenom = personne.prenom,
                role = personne.role.name
            )
        } catch (e: Exception) {
            println("❌ Erreur lors du login: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    fun signup(signupRequest: SignupRequest): String {
        // Vérifier si l'email existe déjà
        if (personneRepository.existsByEmail(signupRequest.email)) {
            throw Exception("Cet email est déjà utilisé")
        }

        println("📝 Inscription de: ${signupRequest.email} avec le rôle: ${signupRequest.role}")

        val encodedPassword = passwordEncoder.encode(signupRequest.password)
        println("🔐 Mot de passe encodé: ${encodedPassword.take(30)}...")

        when (signupRequest.role.uppercase()) {
            "ETUDIANT" -> {
                val etudiant = Etudiant(
                    numeroEtudiant = signupRequest.numeroEtudiant ?: throw Exception("Numéro étudiant requis"),
                    niveau = signupRequest.niveau
                ).apply {
                    nom = signupRequest.nom
                    prenom = signupRequest.prenom
                    email = signupRequest.email
                    password = encodedPassword
                    role = Role.ETUDIANT
                }
                etudiantRepository.save(etudiant)
                println("✅ Étudiant créé avec succès!")
            }

            "PROFESSEUR" -> {
                val professeur = Professeur(
                    numeroApogee = signupRequest.numeroApogee,
                    specialite = signupRequest.specialite
                ).apply {
                    nom = signupRequest.nom
                    prenom = signupRequest.prenom
                    email = signupRequest.email
                    password = encodedPassword
                    role = Role.PROFESSEUR
                }
                professeurRepository.save(professeur)
                println("✅ Professeur créé avec succès!")
            }

            "ADMIN" -> {
                val admin = Admin(
                    departement = signupRequest.departement
                ).apply {
                    nom = signupRequest.nom
                    prenom = signupRequest.prenom
                    email = signupRequest.email
                    password = encodedPassword
                    role = Role.ADMIN
                }
                val adminRepository = personneRepository as? com.campuslink.repository.AdminRepository
                    ?: throw Exception("AdminRepository non disponible")
                // Note: Vous devrez créer AdminRepository si ce n'est pas déjà fait
                throw Exception("Création d'admin non implémentée - contactez un administrateur")
            }

            else -> throw Exception("Rôle invalide: ${signupRequest.role}")
        }

        return "Utilisateur inscrit avec succès"
    }
}