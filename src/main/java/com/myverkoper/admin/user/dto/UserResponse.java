package com.myverkoper.admin.user.dto;

import com.myverkoper.admin.user.User;
import java.time.Instant;

public class UserResponse {

	private Long id;
	private String email;
	private String name;
	private Instant createdAt;

	public UserResponse(Long id, String email, String name, Instant createdAt) {
		this.id = id;
		this.email = email;
		this.name = name;
		this.createdAt = createdAt;
	}

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getCreatedAt());
	}

	public Long getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public String getName() {
		return name;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}

