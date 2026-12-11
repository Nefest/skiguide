package com.skiguide.repository;

import com.skiguide.entity.User;
import com.skiguide.entity.enums.Role;
import com.skiguide.dto.PopularSlopeDto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    long countByRole(Role role);

    @Query("""
    SELECT u FROM User u
    WHERE (
        LOWER(u.username)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    AND (:role IS NULL OR u.role = :role)
    """)
    List<User> search(
            @Param("keyword") String keyword,
            @Param("role") Role role,
            Sort sort
    );

    @Query("""
    SELECT DISTINCT u FROM User u
    LEFT JOIN FETCH u.favorites
    WHERE u.username = :username
    """)
    Optional<User> findWithFavoritesByUsername(
            @Param("username") String username
    );

    @Query("""
    SELECT new com.skiguide.dto.PopularSlopeDto(
        s.id,
        s.name,
        COUNT(u.id)
    )
    FROM User u
    JOIN u.favorites s
    GROUP BY s.id, s.name
    ORDER BY COUNT(u.id) DESC, s.id ASC
    """)
    List<PopularSlopeDto> findPopularSlopes(
            Pageable pageable
    );
}