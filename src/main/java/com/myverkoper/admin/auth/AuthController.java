package com.myverkoper.admin.auth;

import com.myverkoper.admin.auth.dto.AuthResponse;
import com.myverkoper.admin.auth.dto.SigninRequest;
import com.myverkoper.admin.auth.dto.SignupRequest;
import com.myverkoper.admin.user.User;
import com.myverkoper.admin.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
		return ResponseEntity.ok(authService.signup(request));
	}

	@PostMapping("/signin")
	public ResponseEntity<AuthResponse> signin(@Valid @RequestBody SigninRequest request) {
		return ResponseEntity.ok(authService.signin(request));
	}

	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(@AuthenticationPrincipal User user) {
		return ResponseEntity.ok(UserResponse.from(user));
	}
}

