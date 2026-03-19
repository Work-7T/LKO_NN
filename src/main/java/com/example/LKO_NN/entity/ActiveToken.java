package com.example.LKO_NN.entity;

import javax.persistence.*;
import java.sql.Timestamp;
@Entity
@Table(name = "active_tokens")
public class ActiveToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    @Column(columnDefinition = "TEXT")
    private String token;
    private Timestamp issuedAt;
    private Timestamp lastUsed;
    private Boolean isValid;
    public ActiveToken() {
    }
    public ActiveToken(Long userId, String token, Timestamp issuedAt, Timestamp lastUsed, Boolean isValid) {
        this.userId = userId;
        this.token = token;
        this.issuedAt = issuedAt;
        this.lastUsed = lastUsed;
        this.isValid = isValid;
    }
    // ---------------------- GETTERS -------------------------
    public Long getId() { return id;  }
    public Long getUserId() { return userId; }
    public String getToken() {  return token;  }
    public Timestamp getIssuedAt() { return issuedAt; }
    public Timestamp getLastUsed() { return lastUsed; }
    public Boolean getIsValid() { return isValid;  }
    // ------------------------- SETTERS ------------------------
    public void setId(Long id) {  this.id = id;  }
    public void setUserId(Long userId) { this.userId = userId;  }
    public void setToken(String token) {  this.token = token; }
    public void setIssuedAt(Timestamp issuedAt) {  this.issuedAt = issuedAt; }
    public void setLastUsed(Timestamp lastUsed) {  this.lastUsed = lastUsed;  }
    public void setIsValid(Boolean isValid) {  this.isValid = isValid;  }
}