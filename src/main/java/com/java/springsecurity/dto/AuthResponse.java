package com.java.springsecurity.dto;

//AuthResponse is a DTO (Data Transfer Object) that groups the 
//access token and refresh token into a single response object.
public record AuthResponse(String accessToken, String refreshToken) {}

//AuthResponse is an immutable DTO used to return access and refresh tokens 
//in a structured JSON response after authentication.