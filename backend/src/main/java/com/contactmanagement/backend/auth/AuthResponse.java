
package com.contactmanagement.backend.auth;

public class AuthResponse {

    private String message;
    private String token;
    private Long userId;
    private String fullName;

    public AuthResponse(String message, String token, Long userId, String fullName) {
        this.message = message;
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }
}
