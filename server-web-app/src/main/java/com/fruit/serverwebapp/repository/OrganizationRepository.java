package com.fruit.serverwebapp.repository;

import com.fruit.serverwebapp.model.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    @Query("""
    SELECT o FROM Organization o
    WHERE (:isActive IS NULL OR o.isActive = :isActive)
    AND (:isPublic IS NULL OR o.isPublic = :isPublic)
    """)
    List<Organization> findFiltered(@Param("isActive") Boolean isActive,
                                    @Param("isPublic") Boolean isPublic);

    @Query("""
    SELECT o FROM Organization o
    WHERE o.isActive = false
      AND o.lastActivityAt < :threshold
    """)
    List<Organization> findExpiredDeactivated(@Param("threshold") LocalDateTime threshold);

    Optional<Organization> findByVerificationCodeHash(String hash);

    Optional<Organization> findByIdAndIsPublicIsTrue(Long id);

    boolean existsByVerificationCodeHash(String verificationCodeHash);

    boolean existsByIdAndCreatedById(Long id, Long userId);
}
