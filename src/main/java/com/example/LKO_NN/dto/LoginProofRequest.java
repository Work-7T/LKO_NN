package com.example.LKO_NN.dto;

public class LoginProofRequest {

private String username;
private String nonce;
private String passHash;
private String proof;

// Getter & Setter for username
public String getUsername() {
    return username;
}

public void setUsername(String username) {
    this.username = username;
}

// Getter & Setter for nonce
public String getNonce() {
    return nonce;
}

public void setNonce(String nonce) {
    this.nonce = nonce;
}

// Getter & Setter for passHash
public String getPassHash() {
    return passHash;
}

public void setPassHash(String passHash) {
    this.passHash = passHash;
}

// Getter & Setter for proof
public String getProof() {
    return proof;
}

public void setProof(String proof) {
    this.proof = proof;
}
}