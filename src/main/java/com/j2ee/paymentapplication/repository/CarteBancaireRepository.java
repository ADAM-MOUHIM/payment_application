package com.j2ee.paymentapplication.repository;

import com.j2ee.paymentapplication.models.CarteBancaire;
import com.j2ee.paymentapplication.models.CompteBancaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarteBancaireRepository extends JpaRepository<CarteBancaire, Long> {
    List<CarteBancaire> findByUtilisateur_Id(Long id); // ✅ Nested field match
    @Modifying
    @Query("UPDATE CarteBancaire c SET c.principal = false WHERE c.utilisateur.id = :userId")
    void clearAllPrincipalFlags(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE CarteBancaire c SET c.principal = :flag WHERE c.id = :id")
    void setPrincipalFlag(@Param("id") Long id, @Param("flag") boolean flag);

}
