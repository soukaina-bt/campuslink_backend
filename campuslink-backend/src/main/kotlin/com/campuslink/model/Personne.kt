package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "personne")
@Inheritance(strategy = InheritanceType.JOINED)
open class Personne(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personne")
    open var idPersonne: Long? = null,

    @Column(nullable = false, length = 100)
    open var nom: String = "",

    @Column(nullable = false, length = 100)
    open var prenom: String = "",

    @Column(nullable = false, unique = true, length = 150)
    open var email: String = "",

    @Column(nullable = false, length = 255)
    open var password: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    open var role: Role = Role.ETUDIANT,

    @Column(name = "created_at")
    open var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    open var updatedAt: LocalDateTime = LocalDateTime.now()
)