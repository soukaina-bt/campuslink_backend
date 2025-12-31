package com.campuslink.contoller

import com.campuslink.dto.MessageDTO
import com.campuslink.dto.SendMessageRequest
import com.campuslink.model.Message
import com.campuslink.repository.MessageRepository
import com.campuslink.repository.PersonneRepository
import com.campuslink.service.UserDetailsImpl
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = ["*"])
class MessageController(
    private val messageRepository: MessageRepository,
    private val personneRepository: PersonneRepository
) {

    @GetMapping
    fun getMesMessages(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<MessageDTO>> {
        val personne = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("User not found") }

        val messages = messageRepository.findByDestinataireOrderByDateEnvoiDesc(personne)
        val messageDTOs = messages.map { m ->
            MessageDTO(
                idMessage = m.idMessage,
                expediteurId = m.expediteur.idPersonne!!,
                expediteurNom = "${m.expediteur.prenom} ${m.expediteur.nom}",
                destinataireId = m.destinataire.idPersonne!!,
                destinataireNom = "${m.destinataire.prenom} ${m.destinataire.nom}",
                contenu = m.contenu,
                dateEnvoi = m.dateEnvoi,
                lu = m.lu
            )
        }
        return ResponseEntity.ok(messageDTOs)
    }

    @PostMapping("/send")
    fun sendMessage(
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @RequestBody request: SendMessageRequest
    ): ResponseEntity<String> {
        val expediteur = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("User not found") }
        val destinataire = personneRepository.findById(request.destinataireId)
            .orElseThrow { Exception("Recipient not found") }

        val message = Message(
            expediteur = expediteur,
            destinataire = destinataire,
            contenu = request.contenu
        )
        messageRepository.save(message)

        return ResponseEntity.ok("Message sent successfully")
    }

    @GetMapping("/conversation/{userId}")
    fun getConversation(
        @AuthenticationPrincipal userDetails: UserDetailsImpl,
        @PathVariable userId: Long
    ): ResponseEntity<List<MessageDTO>> {
        val user1 = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("User not found") }
        val user2 = personneRepository.findById(userId)
            .orElseThrow { Exception("User not found") }

        val messages = messageRepository.findConversation(user1, user2)
        val messageDTOs = messages.map { m ->
            MessageDTO(
                idMessage = m.idMessage,
                expediteurId = m.expediteur.idPersonne!!,
                expediteurNom = "${m.expediteur.prenom} ${m.expediteur.nom}",
                destinataireId = m.destinataire.idPersonne!!,
                destinataireNom = "${m.destinataire.prenom} ${m.destinataire.nom}",
                contenu = m.contenu,
                dateEnvoi = m.dateEnvoi,
                lu = m.lu
            )
        }
        return ResponseEntity.ok(messageDTOs)
    }
}