package com.campuslink.model

import jakarta.persistence.*

@Entity
@DiscriminatorValue("ADMIN")

@Table(name = "admin")
class Admin(

    @Column(length = 100)
    var departement: String? = null
) : Personne()