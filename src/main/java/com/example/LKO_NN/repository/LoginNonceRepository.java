package com.example.LKO_NN.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.LKO_NN.entity.LoginNonce;

//public class LoginNonceRepository {
//
//}
public interface LoginNonceRepository extends JpaRepository<LoginNonce, Long> {
	Optional<LoginNonce> findByUsernameAndNonceAndUsedFalse(String username, String nonce);
}