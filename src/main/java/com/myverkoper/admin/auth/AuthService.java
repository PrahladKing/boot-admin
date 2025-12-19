package com.myverkoper.admin.auth;

import com.myverkoper.admin.auth.dto.AuthResponse;
import com.myverkoper.admin.auth.dto.SigninRequest;
import com.myverkoper.admin.auth.dto.SignupRequest;
import com.myverkoper.admin.exception.ApiException;
import com.myverkoper.admin.security.JwtService;
import com.myverkoper.admin.user.User;
import com.myverkoper.admin.user.UserRepository;
import com.myverkoper.admin.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse signup(SignupRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
		}

		User user = new User();
		user.setEmail(request.getEmail().toLowerCase());
		user.setName(request.getName());
		user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
		userRepository.save(user);

		String token = jwtService.generateToken(user.getEmail());
		return new AuthResponse(token, UserResponse.from(user));
	}

	public AuthResponse signin(SigninRequest request) {
		User user = userRepository.findByEmail(request.getEmail().toLowerCase())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email not registered"));

		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong password");
		}

		String token = jwtService.generateToken(user.getEmail());
		return new AuthResponse(token, UserResponse.from(user));
	}
}

