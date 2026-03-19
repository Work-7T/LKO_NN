package com.example.LKO_NN.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.LKO_NN.entity.User;
import com.example.LKO_NN.model.User_mobile;

@Repository
public interface UserRepositoryMobile  extends JpaRepository<User_mobile, Long> {
	
//    Optional<UserMobile> findByMobileNo(String mobileNo);

	User_mobile findByUsername(String username);

}
