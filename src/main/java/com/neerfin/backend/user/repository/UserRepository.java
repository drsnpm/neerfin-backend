
package com.neerfin.backend.user.repository;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByMobileNumber(String mobileNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByRole(UserRole role);

    boolean existsByMobileNumberAndIdNot(
            String mobileNumber,
            Long id
    );

    // Customer search and pagination

    @Query("""
        SELECT u
        FROM User u
        WHERE u.role = :role

        AND (:active IS NULL OR u.active = :active)

        AND (
            :name IS NULL
            OR LOWER(u.name) LIKE :name
        )

        AND (
            :mobileNumber IS NULL
            OR LOWER(u.mobileNumber) LIKE :mobileNumber
        )
        """)
    Page<User> searchCustomers(
            @Param("role") UserRole role,
            @Param("active") Boolean active,
            @Param("name") String name,
            @Param("mobileNumber") String mobileNumber,
            Pageable pageable
    );
}
