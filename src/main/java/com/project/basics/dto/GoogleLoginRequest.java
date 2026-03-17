package com.project.basics.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class GoogleLoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    public GoogleLoginRequest() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
