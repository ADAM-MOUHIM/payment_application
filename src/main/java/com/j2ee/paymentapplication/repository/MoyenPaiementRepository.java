// src/main/java/com/j2ee/paymentapplication/repository/MoyenPaiementRepository.java
package com.j2ee.paymentapplication.repository;

import com.j2ee.paymentapplication.enums.TypeMoyenPaiement;
import com.j2ee.paymentapplication.models.CarteBancaire;
import com.j2ee.paymentapplication.models.CompteBancaire;
import com.j2ee.paymentapplication.models.MoyenPaiement;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MoyenPaiementRepository extends CrudRepository<MoyenPaiement, Long> {

    List<MoyenPaiement> findByUtilisateur_Id(Long id);

    @Modifying
    @Transactional
    @Query("UPDATE MoyenPaiement mp SET mp.Principal = false WHERE mp.utilisateur.id = :userId")
    void clearAllPrincipalFlags(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE MoyenPaiement mp SET mp.Principal = :flag WHERE mp.id = :moyenPaiementId")
    void setPrincipalFlag(Long moyenPaiementId, boolean flag);

    List<CarteBancaire> findByUtilisateurIdAndType(Long userId, TypeMoyenPaiement typeMoyenPaiement);
}