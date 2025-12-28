package com.java.springsecurity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.java.springsecurity.dto.AuthResponse;
import com.java.springsecurity.dto.RefreshRequest;
import com.java.springsecurity.model.Users;
import com.java.springsecurity.service.JwtService;
import com.java.springsecurity.service.MyUserDetailsService;
import com.java.springsecurity.service.UserService;


@RestController
public class UserController {
	
	@Autowired
	private UserService service;
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private MyUserDetailsService userDetailsService;
	
	@PostMapping("/auth/register")
	public Users registerUser(@RequestBody Users users) {
		return service.register(users);
	}
	
	@PostMapping("/auth/login")
	public AuthResponse login(@RequestBody Users users) {

	    Authentication auth = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(
	                    users.getUsername(),
	                    users.getPassword()
	            )
	    );

	    UserDetails userDetails = (UserDetails) auth.getPrincipal();

	    return new AuthResponse(
	            jwtService.generateAccessToken(userDetails),
	            jwtService.generateRefreshToken(userDetails)
	    );
	}
	
	@PostMapping("/refresh")
	public AuthResponse refresh(@RequestBody RefreshRequest request) {

	    String refreshToken = request.refreshToken();
	

	    if (!jwtService.isRefreshToken(refreshToken)) {
	        throw new RuntimeException("Invalid refresh token");
	    }

	    String username = jwtService.extractUserName(refreshToken);

	    UserDetails userDetails =
	            userDetailsService.loadUserByUsername(username);

	    return new AuthResponse(
	            jwtService.generateAccessToken(userDetails),
	            refreshToken
	    );
	}




}
