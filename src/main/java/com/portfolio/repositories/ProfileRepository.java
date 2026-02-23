package com.portfolio.repositories;


import com.portfolio.domain.entities.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    // Find profile by user's username (via bidirectional relationship)
    @Query("SELECT p FROM Profile p JOIN p.user u WHERE u.username = :username")
    Optional<Profile> findByUserUsername(@Param("username") String username);

    // Find profile by user's email (via bidirectional)
    @Query("SELECT p FROM Profile p JOIN p.user u WHERE u.email = :email")
    Optional<Profile> findByUserEmail(@Param("email") String email);

    // Find profiles updated after a specific date (for auditing/changes tracking)
    List<Profile> findByUpdatedAtAfter(LocalDateTime dateTime);

    // Check if a profile exists for a given user ID
    boolean existsByUserId(Long userId);

    // Find profiles with bio containing a keyword (case-insensitive)
    @Query("SELECT p FROM Profile p WHERE LOWER(p.bio) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Profile> findByBioContainingIgnoreCase(@Param("keyword") String keyword);

    // Find profiles with firstName or lastName matching (useful for search)
    List<Profile> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    // Optional: soft-delete simulation or archive old profiles (if you add deleted flag later)
    // @Modifying
    // @Query("UPDATE Profile p SET p.deleted = true WHERE p.id = :id")
    // void markAsDeleted(@Param("id") Long id);
}