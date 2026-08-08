package com.example.coursems.repository;

import com.example.coursems.entities.Role;
import com.example.coursems.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByUsername(String username);
    @Query("SELECT u FROM User u WHERE " +
            "(:role IS NULL OR u.role = :role) AND " +
            "(:isActive IS NULL OR u.isActive = :isActive)")

    Page<User> findUsersWithFilters(
            @Param("role") Role role,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );


    @Query("SELECT u FROM User u WHERE (:isActive IS NULL OR u.isActive = :isActive)")
    Page<User> findUsersWithStatus(
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );




}
