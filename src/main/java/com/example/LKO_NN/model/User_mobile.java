package com.example.LKO_NN.model;
//
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.Table;
//import javax.persistence.UniqueConstraint;
//
//@Entity
//@Table(name = "users_mobile",  schema = "kanpur_nn", uniqueConstraints = @UniqueConstraint(columnNames = "mobileNo"))
//public class UserMobile {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String userName;
//
//    @Column(length = 10, unique = true, nullable = false)
//    private String mobileNo;
//
//    private String userId;
//
//    @Column(columnDefinition = "TEXT")
//    private String imageBase64;
//
//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public String getUserName() {
//		return userName;
//	}
//
//	public void setUserName(String userName) {
//		this.userName = userName;
//	}
//
//	public String getMobileNo() {
//		return mobileNo;
//	}
//
//	public void setMobileNo(String mobileNo) {
//		this.mobileNo = mobileNo;
//	}
//
//	public String getUserId() {
//		return userId;
//	}
//
//	public void setUserId(String userId) {
//		this.userId = userId;
//	}
//
//	public String getImageBase64() {
//		return imageBase64;
//	}
//
//	public void setImageBase64(String imageBase64) {
//		this.imageBase64 = imageBase64;
//	}
//
//
//
//    // Getters & Setters
//    
//    
//}
//


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;



@Entity
@Table(name = "users_mobile_credentials", schema = "public")

public class User_mobile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "nagar_nigam", nullable = false)
    private String nagarNigam;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getNagarNigam() {
		return nagarNigam;
	}

	public void setNagarNigam(String nagarNigam) {
		this.nagarNigam = nagarNigam;
	}
    
    
}



