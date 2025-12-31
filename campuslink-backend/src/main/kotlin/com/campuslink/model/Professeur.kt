package com.campuslink.model

import jakarta.persistence.*

@Entity
@Table(name = "professeur")
@DiscriminatorValue("PROFESSEUR")
class Professeur(

    @Column(name = "numero_apogee", unique = true, length = 50)
    var numeroApogee: String? = null,

    @Column(length = 100)
    var specialite: String? = null
) : Personne()