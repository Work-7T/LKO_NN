package com.example.LKO_NN.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.example.LKO_NN.entity.ActiveToken;
@Repository
public interface ActiveTokenRepository extends JpaRepository<ActiveToken, Long> {
    ActiveToken findByToken(String token);
    @Modifying
    @Transactional
    @Query("DELETE FROM ActiveToken t WHERE t.userId = :userId AND t.isValid = false")
    void deleteOldTokens(@Param("userId") Long userId);
}