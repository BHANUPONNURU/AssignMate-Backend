package com.assignmate.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthRequest {
  @NotBlank private String userId;
  @NotBlank private String password;
  @NotBlank private String role;
  public String getUserId() { return userId; }
  public void setUserId(String userId) { this.userId = userId; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
  public String getRole() { return role; }
  public void setRole(String role) { this.role = role; }
}
