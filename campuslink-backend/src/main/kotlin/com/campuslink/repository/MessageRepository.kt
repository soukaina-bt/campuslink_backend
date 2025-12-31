package com.campuslink.repository

import com.campuslink.model.Message
import com.campuslink.model.Personne
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface MessageRepository : JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE (m.expediteur = :user1 AND m.destinataire = :user2) OR (m.expediteur = :user2 AND m.destinataire = :user1) ORDER BY m.dateEnvoi")
    fun findConversation(user1: Personne, user2: Personne): List<Message>

    fun findByDestinataireOrderByDateEnvoiDesc(destinataire: Personne): List<Message>
}