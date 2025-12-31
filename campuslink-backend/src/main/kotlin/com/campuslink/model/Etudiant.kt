package com.campuslink.model

import jakarta.persistence.*

@Entity
@Table(name = "etudiant")
@DiscriminatorValue("ETUDIANT")
class Etudiant(

    @Column(name = "numero_etudiant", unique = true, nullable = false, length = 50)
    var numeroEtudiant: String = "",

    @Column(length = 50)
    var niveau: String? = null
) : Personne()