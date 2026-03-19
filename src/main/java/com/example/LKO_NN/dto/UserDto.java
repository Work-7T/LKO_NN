// UserDto.java
package com.example.LKO_NN.dto;

import java.time.LocalDateTime;

import com.example.LKO_NN.entity.User;

public class UserDto {
    private Long id;
    private String username;
//    private String email;
    private User.Role role;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private String city; 
    
    public UserDto() {}
    
    public UserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
//        this.email = user.getEmail();
        this.role = user.getRole();
        this.createdAt = user.getCreatedAt();
        this.lastLogin = user.getLastLogin();
        this.city = user.getCity();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
//    public String getEmail() { return email; }
//    public void setEmail(String email) { this.email = email; }
    
    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}

