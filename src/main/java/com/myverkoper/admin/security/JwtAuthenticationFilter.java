package com.myverkoper.admin.security;

import com.myverkoper.admin.user.User;
import com.myverkoper.admin.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UserRepository userRepository;

	public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
			String token = header.substring(7);
			try {
				String email = jwtService.extractSubject(token);
				userRepository.findByEmail(email).ifPresent(user -> setAuthentication(user, request));
			} catch (Exception ignored) {
				// token errors fall through to the entrypoint
			}
		}

		filterChain.doFilter(request, response);
	}

	private void setAuthentication(User user, HttpServletRequest request) {
		if (SecurityContextHolder.getContext().getAuthentication() != null) {
			return;
		}
		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
				user, null, Collections.emptyList()
		);
		auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		SecurityContextHolder.getContext().setAuthentication(auth);
	}
}

