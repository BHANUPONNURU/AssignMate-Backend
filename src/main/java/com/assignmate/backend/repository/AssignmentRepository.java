package com.assignmate.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assignmate.backend.model.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  List<Assignment> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
  List<Assignment> findAllByOrderByCreatedAtDesc();
}
