package com.example.LKO_NN.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.LKO_NN.entity.User;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
/*public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    

    
    Optional<User> findByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE (u.username = :loginId OR u.email = :loginId) AND u.isActive = true")
    Optional<User> findByUsernameOrEmailAndIsActiveTrue(@Param("loginId") String loginId);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") LocalDateTime lastLogin);
    

}
*/

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    // FIXED: removed isActive filter (you must load locked users also)
    @Query("SELECT u FROM User u WHERE (u.username = :loginId OR u.email = :loginId)")
    Optional<User> findByUsernameOrEmail(@Param("loginId") String loginId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") LocalDateTime lastLogin);
}