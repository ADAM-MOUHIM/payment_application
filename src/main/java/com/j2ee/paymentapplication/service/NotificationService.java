package com.j2ee.paymentapplication.service;

import com.j2ee.paymentapplication.enums.TypeNotif;
import com.j2ee.paymentapplication.models.Notification;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.NotificationRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;



@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Créer une nouvelle notification
    @Transactional
    public Notification createNotification(Notification notification) {
        notification.setDateEnvoi(LocalDateTime.now());
        notification.setEstLue(false);
        return notificationRepository.save(notification);
    }

    // Créer une notification avec les paramètres
    @Transactional
    public void createNotification(Utilisateur user, String message) {
        Notification notif = Notification.builder()
                .utilisateur(user)
                .message(message)
                .dateEnvoi(LocalDateTime.now())
                .build();
        notificationRepository.save(notif);
    }


    // Récupérer toutes les notifications
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    // Récupérer une notification par son ID
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
    }

    public List<Notification> getByUserId(Long userId) {
        return notificationRepository.findByUtilisateurId(userId);
    }


    // Marquer une notification comme lue
    @Transactional
    public Notification markAsRead(Long id) {
        Notification notification = getNotificationById(id);
        notification.setEstLue(true);
        return notificationRepository.save(notification);
    }

    // Marquer toutes les notifications d'un utilisateur comme lues
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository.findByUtilisateurIdAndEstLueFalse(userId);
        notifications.forEach(notification -> notification.setEstLue(true));
        notificationRepository.saveAll(notifications);
    }

    // Récupérer les notifications d'un utilisateur
    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUtilisateurId(userId);
    }

    // Récupérer les notifications non lues d'un utilisateur
    public List<Notification> getUnreadNotificationsByUser(Long userId) {
        return notificationRepository.findByUtilisateurIdAndEstLueFalse(userId);
    }

    // Récupérer les notifications par type
    public List<Notification> getNotificationsByType(TypeNotif type) {
        return notificationRepository.findByType(type);
    }

    // Supprimer une notification
    @Transactional
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    // Supprimer toutes les notifications d'un utilisateur
    @Transactional
    public void deleteAllUserNotifications(Long userId) {
        notificationRepository.deleteByUtilisateurId(userId);
    }
}
