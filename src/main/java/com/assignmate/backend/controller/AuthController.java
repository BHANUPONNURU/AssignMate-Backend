package com.assignmate.backend.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.assignmate.backend.dto.ApiResponse;
import com.assignmate.backend.dto.AuthRequest;
import com.assignmate.backend.dto.RegisterRequest;
import com.assignmate.backend.exception.BadRequestException;
import com.assignmate.backend.exception.UnauthorizedException;
import com.assignmate.backend.model.User;
import com.assignmate.backend.model.UserRole;
import com.assignmate.backend.repository.UserRepository;
import com.assignmate.backend.service.SessionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository userRepository;
  private final SessionService sessionService;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthController(UserRepository userRepository, SessionService sessionService) {
    this.userRepository = userRepository;
    this.sessionService = sessionService;
  }

  @PostMapping("/register")
  public ApiResponse<Map<String, Object>> register(@Validated @RequestBody RegisterRequest request) {
    if (userRepository.findByUserId(request.getUserId().trim()).isPresent()) {
      throw new BadRequestException("User ID already exists.");
    }
    if (userRepository.findByEmail(request.getEmail().trim()).isPresent()) {
      throw new BadRequestException("Email already exists.");
    }

    UserRole role = UserRole.valueOf(request.getRole().trim().toUpperCase());
    if (role == UserRole.TEACHER && (request.getSubject() == null || request.getSubject().isBlank())) {
      throw new BadRequestException("Teacher subject is required.");
    }

    User user = new User();
    user.setName(request.getName().trim());
    user.setEmail(request.getEmail().trim());
    user.setUserId(request.getUserId().trim());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setRole(role);
    user.setSubject(role == UserRole.TEACHER ? request.getSubject().trim() : null);
    userRepository.save(user);

    return new ApiResponse<>(true, "Registered successfully.", toUserMap(user));
  }

  @PostMapping("/login")
  public ApiResponse<Map<String, Object>> login(@Validated @RequestBody AuthRequest request, HttpSession session) {
    User user = userRepository.findByUserId(request.getUserId().trim())
      .orElseThrow(() -> new UnauthorizedException("Invalid credentials."));

    if (user.getRole() != UserRole.valueOf(request.getRole().trim().toUpperCase())) {
      throw new UnauthorizedException("Please log in with the correct role.");
    }
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new UnauthorizedException("Invalid credentials.");
    }

    session.setAttribute("userDbId", user.getId());
    session.setAttribute("role", user.getRole().name());
    return new ApiResponse<>(true, "Login successful.", toUserMap(user));
  }

  @GetMapping("/me")
  public ApiResponse<Map<String, Object>> me(HttpSession session) {
    return new ApiResponse<>(true, "Session active.", toUserMap(sessionService.requireLoggedInUser(session)));
  }

  @PostMapping("/logout")
  public ApiResponse<Object> logout(HttpSession session) {
    session.invalidate();
    return new ApiResponse<>(true, "Logged out successfully.", null);
  }

  private Map<String, Object> toUserMap(User user) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("id", user.getId());
    map.put("userId", user.getUserId());
    map.put("name", user.getName());
    map.put("email", user.getEmail());
    map.put("role", user.getRole().name());
    map.put("subject", user.getSubject());
    return map;
  }
}
