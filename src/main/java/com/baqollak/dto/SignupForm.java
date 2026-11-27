package com.baqollak.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SignupForm {

    @NotBlank(message = "What's your name?")
    @Size(max = 40, message = "Name is too long")
    private String name;

    @NotBlank(message = "Pick a username")
    @Pattern(regexp = "^[A-Za-z0-9_]{3,15}$", message = "Username: 3-15 letters, numbers or _")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "That email doesn't look right")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 72, message = "Password needs at least 6 characters")
    private String password;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
