package com.assignmate.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assignmate.backend.model.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
  List<Submission> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
  List<Submission> findByAssignmentTeacherIdOrderBySubmittedAtDesc(Long teacherId);
  Optional<Submission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
}
