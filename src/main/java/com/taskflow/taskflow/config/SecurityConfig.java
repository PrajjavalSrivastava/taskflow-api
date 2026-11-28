package com.taskflow.taskflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable())
		.authorizeHttpRequests(auth -> auth
		        .requestMatchers(
		                "/swagger-ui/**",
		                "/v3/api-docs/**",
		                "/api/auth/register",
		                "/api/auth/login")
		        .permitAll()
		        .requestMatchers("/api/admin/**").hasRole("ADMIN")
		        .anyRequest().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2
				        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	private final TaskflowJwtAuthenticationConverter jwtAuthenticationConverter;

	public SecurityConfig(
	        TaskflowJwtAuthenticationConverter jwtAuthenticationConverter) {
	    this.jwtAuthenticationConverter = jwtAuthenticationConverter;
	}
}
