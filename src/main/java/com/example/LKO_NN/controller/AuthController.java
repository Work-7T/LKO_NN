package com.example.LKO_NN.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
import com.example.LKO_NN.service.AuthService;
import com.example.LKO_NN.util.JwtUtil;
//import java.net.http.HttpHeaders;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
//@CrossOrigin(origins = "*", 
//allowedHeaders = "*", 
//methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})

//-------------------------------------------added cookie-------------------------------------------------------------
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private AuthService loginWithProof;

    @Autowired
    private ActiveTokenRepository activeTokenRepo;

    @Autowired
    private LoginNonceRepository loginNonceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // Handle preflight OPTIONS requests
    @RequestMapping(method = RequestMethod.OPTIONS)
    public ResponseEntity<?> handleOptions() {
        return ResponseEntity.ok().build();
    }

	// ------------------ LOGIN --------------------
	/*
	 * @PostMapping("/login") public ResponseEntity<AuthResponse> login(
	 * 
	 * @Valid @RequestBody LoginRequest loginRequest) { AuthResponse authResponse =
	 * authService.login(loginRequest); if (!authResponse.isSuccess()) { return
	 * ResponseEntity.badRequest().body(authResponse); } String token =
	 * authResponse.getToken(); // System.out.println("JWT Token: " + token); //
	 * DEBUG ResponseCookie cookie = ResponseCookie.from("token", token)
	 * .httpOnly(true) .secure(false) // HTTPS only -> true .sameSite("Lax") // or
	 * “None” if frontend on another origin .path("/") .maxAge(900) .build();
	 * 
	 * authResponse.setToken(null);
	 * 
	 * return ResponseEntity.ok() .header(HttpHeaders.SET_COOKIE, cookie.toString())
	 * .body(authResponse); }
	 */

    @PostMapping("/login-proof")
    public ResponseEntity<AuthResponse> loginProof(
            @RequestBody LoginProofRequest request) {

        AuthResponse authResponse = authService.loginWithProof(request);

        if (!authResponse.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(authResponse);
        }

        String token = authResponse.getToken();

        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(false)   // keep false only for local http
                .sameSite("Lax")
                .path("/")
                .maxAge(900)
                .build();

        authResponse.setToken(null); // hide token from JSON

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(authResponse);
    }



@GetMapping("/nonce")
  public ResponseEntity<?> generateNonce(@RequestParam String username) {

	   Optional<User> userOpt = userRepository.findByUsernameOrEmail(username);

	    if (userOpt.isEmpty()) {
	        return ResponseEntity.badRequest()
	                .body(java.util.Map.of("message", "User not found"));
	    }

	    String nonce = java.util.UUID.randomUUID()
	            .toString()
	            .replace("-", "");

	    LoginNonce ln = new LoginNonce();
	    ln.setUsername(username);
	    ln.setNonce(nonce);
	    ln.setExpiresAt(java.time.LocalDateTime.now().plusMinutes(5));
	    ln.setUsed(false);

	    loginNonceRepository.save(ln);

	    return ResponseEntity.ok(java.util.Map.of("nonce", nonce));
	}

	// ----------------------- PROFILE (Read token from COOKIE) --------------------
	@GetMapping("/profile")
	public ResponseEntity<?> getProfile(HttpServletRequest request) {
		String token = null;
		if (request.getCookies() != null) {
			for (Cookie c : request.getCookies()) {
				if ("token".equals(c.getName())) {
					token = c.getValue();
				}
			}
		}
		// 2. TRY HEADER (For Postman)
		if (token == null) {
			String header = request.getHeader("Authorization");
			if (header != null && header.startsWith("Bearer ")) {
				token = header.substring(7);
			}
		}
		if (token == null) {
			return ResponseEntity.status(401).body(new AuthResponse(false, "No authentication token found"));
		}
		if (!jwtUtil.validateToken(token)) {
			return ResponseEntity.status(401).body(new AuthResponse(false, "Invalid or expired token"));
		}
		Long userId = jwtUtil.getUserIdFromToken(token);
		UserDto userDto = authService.getUserProfile(userId);
		if (userDto == null) {
			return ResponseEntity.status(404).body(new AuthResponse(false, "User not found"));
		}
		return ResponseEntity.ok(new AuthResponse(true, "Profile retrieved", null, userDto));
	}

	// ---------------- LOGOUT (Clear cookie) --------------------
	@PostMapping("/logout")
	/*
	 * public ResponseEntity<?> logout(HttpServletResponse response) {
	 * ResponseCookie cookie = ResponseCookie.from("token", "") .httpOnly(true)
	 * .secure(false) // .sameSite("None") .sameSite("Lax") .path("/") .maxAge(0) //
	 * deletes cookie .build(); response.addHeader("Set-Cookie", cookie.toString());
	 * return ResponseEntity.ok( new AuthResponse(true, "Logged out successfully"));
	 * }
	 */

//----------------session expired token ---------------------------
	public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
		String token = null;
		if (request.getCookies() != null) {
			for (Cookie c : request.getCookies()) {
				if ("token".equals(c.getName())) {
					token = c.getValue();
				}
			}
		}
		if (token != null) {
			ActiveToken t = activeTokenRepo.findByToken(token);
			if (t != null) {
				t.setIsValid(false); // :x: backend session expired
				activeTokenRepo.save(t);
			}
		}
		// clear browser cookie
		ResponseCookie cookie = ResponseCookie.from("token", "").path("/").httpOnly(true).secure(false).sameSite("Lax")
				.maxAge(0).build();
		response.addHeader("Set-Cookie", cookie.toString());
		return ResponseEntity.ok(new AuthResponse(true, "Logged out"));
	}
}

/*
 * public class AuthController {
 * 
 * @Autowired private AuthService authService;
 * 
 * @Autowired private JwtUtil jwtUtil;
 * 
 * // Handle preflight OPTIONS requests
 * 
 * @RequestMapping(method = RequestMethod.OPTIONS) public ResponseEntity<?>
 * handleOptions() { return ResponseEntity.ok().build(); }
 * 
 * @PostMapping("/login") public ResponseEntity<AuthResponse>
 * login(@Valid @RequestBody LoginRequest loginRequest) { AuthResponse response
 * = authService.login(loginRequest);
 * 
 * if (response.isSuccess()) { return ResponseEntity.ok(response); } else {
 * return ResponseEntity.badRequest().body(response); } } //
 * // @PostMapping("/register") // public ResponseEntity<AuthResponse>
 * register(@Valid @RequestBody RegisterRequest registerRequest) { //
 * AuthResponse response = authService.register(registerRequest); // // if
 * (response.isSuccess()) { // return ResponseEntity.ok(response); // } else {
 * // return ResponseEntity.badRequest().body(response); // } // }
 * 
 * @GetMapping("/profile") public ResponseEntity<?>
 * getProfile(@RequestHeader("Authorization") String authHeader) { try { String
 * token = authHeader.replace("Bearer ", "");
 * 
 * if (!jwtUtil.validateToken(token)) { return
 * ResponseEntity.status(401).body(new AuthResponse(false,
 * "Invalid or expired token")); }
 * 
 * Long userId = jwtUtil.getUserIdFromToken(token); UserDto user =
 * authService.getUserProfile(userId);
 * 
 * if (user != null) { return ResponseEntity.ok(new AuthResponse(true,
 * "Profile retrieved successfully", null, user)); } else { return
 * ResponseEntity.status(404).body(new AuthResponse(false, "User not found")); }
 * 
 * } catch (Exception e) { return ResponseEntity.status(401).body(new
 * AuthResponse(false, "Invalid authorization header")); } }
 * 
 * @PostMapping("/logout") public ResponseEntity<AuthResponse> logout() { return
 * ResponseEntity.ok(new AuthResponse(true, "Logged out successfully")); } }
 */
