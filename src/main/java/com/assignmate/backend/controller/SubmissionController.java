package com.assignmate.backend.controller;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.assignmate.backend.dto.ApiResponse;
import com.assignmate.backend.dto.GradeRequest;
import com.assignmate.backend.exception.BadRequestException;
import com.assignmate.backend.exception.ResourceNotFoundException;
import com.assignmate.backend.model.Assignment;
import com.assignmate.backend.model.Submission;
import com.assignmate.backend.model.SubmissionStatus;
import com.assignmate.backend.model.User;
import com.assignmate.backend.model.UserRole;
import com.assignmate.backend.repository.AssignmentRepository;
import com.assignmate.backend.repository.SubmissionRepository;
import com.assignmate.backend.service.FileStorageService;
import com.assignmate.backend.service.SessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
  private final SubmissionRepository submissionRepository;
  private final AssignmentRepository assignmentRepository;
  private final SessionService sessionService;
  private final FileStorageService fileStorageService;

  public SubmissionController(SubmissionRepository submissionRepository, AssignmentRepository assignmentRepository,
      SessionService sessionService, FileStorageService fileStorageService) {
    this.submissionRepository = submissionRepository;
    this.assignmentRepository = assignmentRepository;
    this.sessionService = sessionService;
    this.fileStorageService = fileStorageService;
  }

  @GetMapping("/student")
  public ApiResponse<List<Map<String, Object>>> studentSubmissions(HttpSession session, HttpServletRequest request) {
    User student = sessionService.requireRole(session, UserRole.STUDENT);
    return new ApiResponse<>(true, "Submissions fetched.", submissionRepository.findByStudentIdOrderBySubmittedAtDesc(student.getId())
      .stream().map(item -> toMap(item, request)).toList());
  }

  @GetMapping("/teacher")
  public ApiResponse<List<Map<String, Object>>> teacherSubmissions(HttpSession session, HttpServletRequest request) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    return new ApiResponse<>(true, "Submissions fetched.", submissionRepository.findByAssignmentTeacherIdOrderBySubmittedAtDesc(teacher.getId())
      .stream().map(item -> toMap(item, request)).toList());
  }

  @PostMapping("/upload")
  public ApiResponse<Map<String, Object>> upload(HttpSession session, HttpServletRequest request,
      @RequestParam Long assignmentId, @RequestParam("file") MultipartFile file) {
    User student = sessionService.requireRole(session, UserRole.STUDENT);
    validatePdf(file);
    Assignment assignment = assignmentRepository.findById(assignmentId)
      .orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));

    Submission submission = submissionRepository.findByAssignmentIdAndStudentId(assignmentId, student.getId())
      .orElseGet(Submission::new);
    submission.setAssignment(assignment);
    submission.setStudent(student);
    submission.setAnswerPdfName(file.getOriginalFilename());
    submission.setAnswerPdfPath(fileStorageService.save(file, "submissions"));
    submission.setStatus(SubmissionStatus.SUBMITTED);
    submission.setGrade(null);
    submission.setFeedback(null);
    submission.setSubmittedAt(LocalDateTime.now());
    submissionRepository.save(submission);
    return new ApiResponse<>(true, "Submission uploaded.", toMap(submission, request));
  }

  @PutMapping("/{id}/grade")
  public ApiResponse<Map<String, Object>> grade(@PathVariable Long id, @Validated @org.springframework.web.bind.annotation.RequestBody GradeRequest request,
      HttpSession session, HttpServletRequest servletRequest) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    Submission submission = submissionRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Submission not found."));
    if (!submission.getAssignment().getTeacher().getId().equals(teacher.getId())) {
      throw new BadRequestException("You can grade only your students' submissions.");
    }
    submission.setStatus(SubmissionStatus.GRADED);
    submission.setGrade(request.getGrade());
    submission.setFeedback(request.getFeedback());
    submission.setGradedAt(LocalDateTime.now());
    submissionRepository.save(submission);
    return new ApiResponse<>(true, "Submission graded.", toMap(submission, servletRequest));
  }

  private void validatePdf(MultipartFile file) {
    if (file == null || file.isEmpty()) throw new BadRequestException("PDF file is required.");
    if (!"application/pdf".equalsIgnoreCase(file.getContentType())) throw new BadRequestException("Only PDF files are allowed.");
  }

  private Map<String, Object> toMap(Submission submission, HttpServletRequest request) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("id", submission.getId());
    map.put("assignmentId", submission.getAssignment().getId());
    map.put("assignmentTitle", submission.getAssignment().getTitle());
    map.put("teacherId", submission.getAssignment().getTeacher().getId());
    map.put("teacherUserId", submission.getAssignment().getTeacher().getUserId());
    map.put("teacherName", submission.getAssignment().getTeacher().getName());
    map.put("studentName", submission.getStudent().getName());
    map.put("studentId", submission.getStudent().getId());
    map.put("studentUserId", submission.getStudent().getUserId());
    map.put("status", submission.getStatus().name());
    map.put("grade", submission.getGrade());
    map.put("feedback", submission.getFeedback());
    map.put("submittedAt", submission.getSubmittedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    map.put("answerPdfUrl", buildFileUrl(request, submission.getAnswerPdfPath()));
    return map;
  }

  private String buildFileUrl(HttpServletRequest request, String storedPath) {
    return URI.create(request.getRequestURL().toString()).resolve(request.getContextPath() + "/uploads/" + storedPath).toString();
  }
}
