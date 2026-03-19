package com.example.LKO_NN.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.LKO_NN.dto.AuthResponse;
import com.example.LKO_NN.dto.LoginProofRequest;
import com.example.LKO_NN.dto.LoginRequest;
//import com.example.LKO_NN.dto.RegisterRequest;
import com.example.LKO_NN.dto.UserDto;
import com.example.LKO_NN.entity.ActiveToken;
import com.example.LKO_NN.entity.LoginNonce;
import com.example.LKO_NN.entity.User;
import com.example.LKO_NN.repository.ActiveTokenRepository;
import com.example.LKO_NN.repository.LoginNonceRepository;
import com.example.LKO_NN.repository.UserRepository;
import com.example.LKO_NN.util.JwtUtil;

import javax.transaction.Transactional;

import java.sql.Timestamp;
import java.time.Duration;
//import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ActiveTokenRepository activeTokenRepo;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private LoginNonceRepository loginNonceRepository;
    
  //-----------------------------------------added cookie -------------------------------------  
  /*  public AuthResponse login(LoginRequest loginRequest) {
        try {
            Optional<User> userOptional =
                    userRepository.findByUsernameOrEmail(loginRequest.getUsername());
            if (userOptional.isEmpty()) {
                return new AuthResponse(false, "Invalid credentials");
            }
            User user = userOptional.get();
            LocalDateTime now = LocalDateTime.now();
            // ======================================================
            // :lock: 1. CHECK IF USER IS LOCKED
            // ======================================================
            if (Boolean.FALSE.equals(user.getIsActive())) {
                long LOCK_DURATION_MS = 15 * 60 * 1000; // 15 minutes
                if (user.getLastFailedTime() != null) {
                    long elapsed = Duration.between(user.getLastFailedTime(), now).toMillis();
                    if (elapsed < LOCK_DURATION_MS) {
                        long minsLeft = (LOCK_DURATION_MS - elapsed) / 60000;
                        return new AuthResponse(false,
                                "Account locked. Try again after " + minsLeft + " minutes.");
                    } else {
                        // Auto-unlock
                        user.setIsActive(true);
                        user.setFailedAttempts(0);
                        user.setLastFailedTime(null);
                        userRepository.save(user);
                    }
                }
            }
            // ======================================================
            // :closed_lock_with_key: 2. VERIFY PASSWORD
            // ======================================================
            boolean valid =
                    passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            if (!valid) {
                int attempts = user.getFailedAttempts() + 1;
                user.setFailedAttempts(attempts);
                user.setLastFailedTime(now);
                if (attempts >= 5) {
                    user.setIsActive(false); // LOCK
                }
                userRepository.save(user);
                if (attempts >= 5) {
                    return new AuthResponse(false,
                            "Too many failed attempts. Account locked for 15 minutes.");
                }
                int remaining = 5 - attempts;
                return new AuthResponse(false,
                        "Invalid password. " + remaining + " attempts left.");
            }
            // ======================================================
            // :heavy_check_mark: 3. SUCCESS LOGIN
            // ======================================================
            user.setFailedAttempts(0);
            user.setIsActive(true);
            user.setLastFailedTime(null);
            user.setLastLogin(now);
            userRepository.save(user);
         // :broom: DELETE OLD INVALID TOKENS FOR THIS USER
         // ------------------------------------------------------
            activeTokenRepo.deleteOldTokens(user.getId());
           // ------------------------------------------------------
         // :new: NOW generate THE NEW TOKEN
         // ------------------------------------------------------
            String token = jwtUtil.generateToken(
                    user.getUsername(),
                    user.getId(),
                    user.getRole().name()
            );
            // :small_blue_diamond: 2. SAVE active token in DB (required for session expiration)
            ActiveToken t = new ActiveToken();
            t.setUserId(user.getId());
            t.setToken(token);
            t.setIsValid(true);
            t.setLastUsed(new Timestamp(System.currentTimeMillis()));
            activeTokenRepo.save(t);
            return new AuthResponse(true, "Login successful", token, new UserDto(user));
        } catch (Exception e) {
            e.printStackTrace();
            return new AuthResponse(false, "Error: " + e.getMessage());
        }
    }
    */
    
    
    
    public AuthResponse loginWithProof(LoginProofRequest request) {
        try {

            // 0) Find user
            Optional<User> userOptional =
                    userRepository.findByUsernameOrEmail(request.getUsername());

            if (userOptional.isEmpty()) {
                return new AuthResponse(false, "Invalid credentials");
            }

            User user = userOptional.get();
            LocalDateTime now = LocalDateTime.now();

            // 1) Check if account is locked
            if (Boolean.FALSE.equals(user.getIsActive())) {

                long LOCK_DURATION_MS = 15L * 60L * 1000L;

                if (user.getLastFailedTime() != null) {
                    long elapsed =
                            Duration.between(user.getLastFailedTime(), now).toMillis();

                    if (elapsed < LOCK_DURATION_MS) {
                        long minsLeft = (LOCK_DURATION_MS - elapsed) / 60000;

                        return new AuthResponse(
                                false,
                                "Account locked. Try again after " + minsLeft + " minutes."
                        );
                    } else {
                        // Auto unlock
                        user.setIsActive(true);
                        user.setFailedAttempts(0);
                        user.setLastFailedTime(null);
                        userRepository.save(user);
                    }
                }
            }

            // 2) Validate nonce
            Optional<LoginNonce> nonceOpt =
                    loginNonceRepository.findByUsernameAndNonceAndUsedFalse(
                            request.getUsername(),
                            request.getNonce()
                    );

            if (nonceOpt.isEmpty()) {
                return handleFailedAttempt(user, now, "Invalid nonce");
            }

            LoginNonce nonceRecord = nonceOpt.get();

            if (nonceRecord.getExpiresAt() == null ||
                    nonceRecord.getExpiresAt().isBefore(now)) {

                return handleFailedAttempt(user, now, "Nonce expired");
            }

            // 3) Verify passHash against bcrypt(passHash)
            boolean validPassHash =
                    passwordEncoder.matches(request.getPassHash(), user.getPassword());

            if (!validPassHash) {
                return handleFailedAttempt(user, now, "Invalid credentials");
            }

            // 4) Verify proof
            String expectedProof =
                    JwtUtil.sha256(request.getPassHash() + request.getNonce());

            if (request.getProof() == null ||
                    !expectedProof.equals(request.getProof())) {

                return handleFailedAttempt(user, now, "Proof mismatch");
            }

            // 5) Mark nonce used
            nonceRecord.setUsed(true);
            loginNonceRepository.save(nonceRecord);

            // 6) Successful login
            user.setFailedAttempts(0);
            user.setIsActive(true);
            user.setLastFailedTime(null);
            user.setLastLogin(now);
            userRepository.save(user);

            // Delete old tokens
            activeTokenRepo.deleteOldTokens(user.getId());

            // Generate new JWT
            String token =
                    jwtUtil.generateToken(
                            user.getUsername(),
                            user.getId(),
                            user.getRole().name()
                    );

            // Save active token
            ActiveToken t = new ActiveToken();
            t.setUserId(user.getId());
            t.setToken(token);
            t.setIsValid(true);
            t.setLastUsed(new Timestamp(System.currentTimeMillis()));
            activeTokenRepo.save(t);

            return new AuthResponse(
                    true,
                    "Login successful",
                    token,
                    new UserDto(user)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return new AuthResponse(false, "Error: " + e.getMessage());
        }
    }

    private AuthResponse handleFailedAttempt(
            User user,
            LocalDateTime now,
            String message) {

        int attempts =
                (user.getFailedAttempts() == null ? 0 : user.getFailedAttempts()) + 1;

        user.setFailedAttempts(attempts);
        user.setLastFailedTime(now);

        if (attempts >= 5) {
            user.setIsActive(false);
        }

        userRepository.save(user);

        if (attempts >= 5) {
            return new AuthResponse(
                    false,
                    "Too many failed attempts. Account locked for 15 minutes."
            );
        }

        int remaining = 5 - attempts;

        return new AuthResponse(
                false,
                message + ". " + remaining + " attempts left."
        );
    }
    
    
    public UserDto getUserProfile(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            return new UserDto(userOptional.get());
        }
        return null;
    }
}