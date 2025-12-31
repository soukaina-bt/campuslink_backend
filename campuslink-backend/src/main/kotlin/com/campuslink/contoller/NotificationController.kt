package com.campuslink.contoller

import com.campuslink.model.Notification
import com.campuslink.repository.NotificationRepository
import com.campuslink.repository.PersonneRepository
import com.campuslink.service.UserDetailsImpl
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
data class SendNotificationRequest(
    val titre: String,
    val message: String,
    val type: String?,
    val userIds: List<Long>? // null = broadcast
)
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = ["*"])
class NotificationController(
    private val notificationRepository: NotificationRepository,
    private val personneRepository: PersonneRepository
) {

    @GetMapping
    fun getMesNotifications(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<Notification>> {
        val personne = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("User not found") }

        val notifications = notificationRepository.findByDestinataireOrderByDateCreationDesc(personne)
        return ResponseEntity.ok(notifications)
    }

    @GetMapping("/non-lues")
    fun getNotificationsNonLues(@AuthenticationPrincipal userDetails: UserDetailsImpl): ResponseEntity<List<Notification>> {
        val personne = personneRepository.findById(userDetails.id)
            .orElseThrow { Exception("User not found") }

        val notifications = notificationRepository.findByDestinataireAndLuFalse(personne)
        return ResponseEntity.ok(notifications)
    }

    @PutMapping("/{id}/marquer-lu")
    fun marquerCommeLu(@PathVariable id: Long): ResponseEntity<String> {
        val notification = notificationRepository.findById(id)
            .orElseThrow { Exception("Notification not found") }

        notification.lu = true
        notificationRepository.save(notification)

        return ResponseEntity.ok("Notification marked as read")
    }
    @PostMapping("/send")
    fun sendNotification(
        @RequestBody request: SendNotificationRequest
    ): ResponseEntity<String> {

        val users = when {
            request.userIds == null -> {
                // broadcast
                personneRepository.findAll()
            }
            request.userIds.isEmpty() -> {
                return ResponseEntity.badRequest()
                    .body("La liste des utilisateurs est vide")
            }
            else -> {
                personneRepository.findAllById(request.userIds)
            }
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

        return ResponseEntity.ok(
            "Notification envoyée à ${users.size} utilisateur(s)"
        )
    }

}