package com.technova.shop.dto;

import java.util.Set;

public record AuthResponse(String tokenType, String accessToken, long expiresInMs, Set<String> roles) {
}
