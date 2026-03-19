// LoginRequest.java
package com.example.LKO_NN.dto;

import javax.validation.constraints.NotBlank;

//public class LoginRequest {
//    @NotBlank(message = "Username or email is required")
//    private String username;
//    
//    @NotBlank(message = "Password is required")
//    private String password;
//    
//    public LoginRequest() {}
//    
//    public String getUsername() { return username; }
//    public void setUsername(String username) { this.username = username; }
//    
//    public String getPassword() { return password; }
//    public void setPassword(String password) { this.password = password; }
//}


public class LoginRequest {
    private String username;
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}