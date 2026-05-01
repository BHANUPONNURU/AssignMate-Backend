package com.assignmate.backend.service;

import org.springframework.stereotype.Service;

import com.assignmate.backend.exception.UnauthorizedException;
import com.assignmate.backend.model.User;
import com.assignmate.backend.model.UserRole;
import com.assignmate.backend.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {
  private final UserRepository userRepository;

  public SessionService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public User requireLoggedInUser(HttpSession session) {
    Object id = session.getAttribute("userDbId");
    if (id == null) throw new UnauthorizedException("Please log in first.");
    return userRepository.findById((Long) id).orElseThrow(() -> new UnauthorizedException("Session user not found."));
  }

  public User requireRole(HttpSession session, UserRole role) {
    User user = requireLoggedInUser(session);
    if (user.getRole() != role) throw new UnauthorizedException("You are not allowed to perform this action.");
    return user;
  }
}
