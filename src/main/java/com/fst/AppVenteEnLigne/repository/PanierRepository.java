package com.fst.AppVenteEnLigne.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.fst.AppVenteEnLigne.entities.Panier;

@Repository
public interface PanierRepository extends JpaRepository<Panier, Long> {

    List<Panier> findByUserId(Long userId);

    Optional<Panier> findByUserIdAndProductId(Long userId, Long productId);

    @Modifying
    @Query("DELETE FROM Panier p WHERE p.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
    
    boolean existsByUserIdAndProductId(Long userId, Long productId);
}