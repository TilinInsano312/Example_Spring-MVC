package com.example.supermarket.auth.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}
