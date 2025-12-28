package com.java.springsecurity.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.java.springsecurity.service.JwtService;
import com.java.springsecurity.service.MyUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter{
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	//used for get details of a bean
	ApplicationContext context;

	@Override
	//This is where every request passes through
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		//below is the login token
		//Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJBbWl0IiwiaWF0IjoxNzY1ODk4NTI3LCJleHAiOjE3NjU4OTg2MzV9
		//.REjQkr0bpPBJY6bvw9PuOT8TyxlPE1idUjf2loX80KM
		
		String authHeader = request.getHeader("Authorization");
		String token = null;
		String username = null;
		
		if(authHeader != null && authHeader.startsWith("Bearer ") ) {
			//extract token from 7th position, substring(7) removes "Bearer "
			token = authHeader.substring(7);
			//extract username from token
			username = jwtService.extractUserName(token);
		}
		//check username is not null and authentication should not be done for that user
		if(username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			//get username from DB and store in userDetails
			UserDetails userDetails = context.getBean(MyUserDetailsService.class).loadUserByUsername(username);
			//
			if(jwtService.validateToken(token, userDetails)) {
				UsernamePasswordAuthenticationToken authToken = 
						//principal → username, credentials → null(JWT already proves identity), authorities → roles
						new UsernamePasswordAuthenticationToken(username, null,  userDetails.getAuthorities());
				//Adds:IP address and IP address
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				//Spring treats the user as logged in and start working and adding token in the chain
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}
		//continue with next filter
		filterChain.doFilter(request, response);
	}

}
