package com.campuslink.repository

import com.campuslink.model.Notification
import com.campuslink.model.Personne
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findByDestinataireOrderByDateCreationDesc(destinataire: Personne): List<Notification>
    fun findByDestinataireAndLuFalse(destinataire: Personne): List<Notification>
}