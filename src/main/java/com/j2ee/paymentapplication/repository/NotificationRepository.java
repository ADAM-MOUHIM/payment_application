package com.j2ee.paymentapplication.repository;

import com.j2ee.paymentapplication.enums.TypeNotif;
import com.j2ee.paymentapplication.models.Notification;
import com.j2ee.paymentapplication.models.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUtilisateurId(Long userId);
    List<Notification> findByUtilisateurIdAndEstLueFalse(Long userId);
    List<Notification> findByType(TypeNotif type);


    void deleteByUtilisateurId(Long userId);
}
