package com.neerfin.backend.security.session.repository;

import com.neerfin.backend.security.session.entity.RefreshToken;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM RefreshToken r
        JOIN FETCH r.user
        WHERE r.tokenHash = :hash
    """)
    Optional<RefreshToken> findByHashForUpdate(
            @Param("hash") String hash
    );

    @Modifying
    @Query("""
        UPDATE RefreshToken r
        SET r.revokedAt = CURRENT_TIMESTAMP
        WHERE r.familyId = :familyId
          AND r.revokedAt IS NULL
    """)
    int revokeFamily(@Param("familyId") UUID familyId);

    @Modifying
    @Query("""
        UPDATE RefreshToken r
        SET r.revokedAt = CURRENT_TIMESTAMP
        WHERE r.tokenHash = :hash
          AND r.revokedAt IS NULL
    """)
    int revokeByHash(@Param("hash") String hash);
}