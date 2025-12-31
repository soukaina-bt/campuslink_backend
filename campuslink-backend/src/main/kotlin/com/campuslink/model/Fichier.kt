package com.campuslink.model

import jakarta.persistence.*
import java.time.LocalDateTime
enum class TypeFichierAssociation {
    COURS,
    DEVOIR
}
@Entity
@Table(name = "fichier")
data class Fichier(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fichier")
    val idFichier: Long? = null,

    @Column(name = "nom_fichier", nullable = false, length = 255)
    var nomFichier: String,

    @Column(name = "chemin_fichier", nullable = false, length = 500)
    var cheminFichier: String,

    @Column(name = "type_fichier", length = 50)
    var typeFichier: String? = null, // MIME type

    var taille: Long? = null,

    @ManyToOne
    @JoinColumn(name = "id_uploader", nullable = false)
    var uploader: Personne,

    @ManyToOne
    @JoinColumn(name = "id_module")
    var module: Module? = null,

    @Column(name = "date_upload")
    val dateUpload: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "type_association")
    var typeAssociation: TypeFichierAssociation? = null // COURS ou DEVOIR

)
