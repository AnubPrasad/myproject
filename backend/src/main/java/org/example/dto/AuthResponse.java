package org.example.dto;

public class AuthResponse {
    private String fullname;
    private String email;
    private String token;
    private Long userId;

    public AuthResponse(String token,long Id,String email,String fullName) {
        this.fullname = fullName;
        this.email = email;
        this.token = token;
        this.userId = Id;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
