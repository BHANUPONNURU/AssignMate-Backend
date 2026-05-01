package com.assignmate.backend.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.assignmate.backend.dto.ApiResponse;
import com.assignmate.backend.dto.AssignmentUpdateRequest;
import com.assignmate.backend.exception.BadRequestException;
import com.assignmate.backend.exception.ResourceNotFoundException;
import com.assignmate.backend.model.Assignment;
import com.assignmate.backend.model.User;
import com.assignmate.backend.model.UserRole;
import com.assignmate.backend.repository.AssignmentRepository;
import com.assignmate.backend.repository.SubmissionRepository;
import com.assignmate.backend.service.FileStorageService;
import com.assignmate.backend.service.SessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
  private final AssignmentRepository assignmentRepository;
  private final SubmissionRepository submissionRepository;
  private final SessionService sessionService;
  private final FileStorageService fileStorageService;

  public AssignmentController(AssignmentRepository assignmentRepository, SubmissionRepository submissionRepository,
      SessionService sessionService, FileStorageService fileStorageService) {
    this.assignmentRepository = assignmentRepository;
    this.submissionRepository = submissionRepository;
    this.sessionService = sessionService;
    this.fileStorageService = fileStorageService;
  }

  @GetMapping
  public ApiResponse<List<Map<String, Object>>> all(HttpServletRequest request) {
    return new ApiResponse<>(true, "Assignments fetched.", assignmentRepository.findAllByOrderByCreatedAtDesc()
      .stream().map(item -> toMap(item, request)).toList());
  }

  @GetMapping("/mine")
  public ApiResponse<List<Map<String, Object>>> mine(HttpSession session, HttpServletRequest request) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    return new ApiResponse<>(true, "Assignments fetched.", assignmentRepository.findByTeacherIdOrderByCreatedAtDesc(teacher.getId())
      .stream().map(item -> toMap(item, request)).toList());
  }

  @PostMapping
  public ApiResponse<Map<String, Object>> create(HttpSession session, HttpServletRequest request,
      @RequestParam String title, @RequestParam(required = false) String description, @RequestParam String dueDate,
      @RequestParam Integer points, @RequestParam("file") MultipartFile file) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    validatePdf(file);
    Assignment assignment = new Assignment();
    assignment.setTeacher(teacher);
    assignment.setTitle(title.trim());
    assignment.setDescription(description == null ? "" : description.trim());
    assignment.setDueDate(LocalDate.parse(dueDate));
    assignment.setPoints(points);
    assignment.setQuestionPdfName(file.getOriginalFilename());
    assignment.setQuestionPdfPath(fileStorageService.save(file, "assignments"));
    assignmentRepository.save(assignment);
    return new ApiResponse<>(true, "Assignment created.", toMap(assignment, request));
  }

  @PutMapping("/{id}")
  public ApiResponse<Map<String, Object>> update(@PathVariable Long id, @Validated @org.springframework.web.bind.annotation.RequestBody AssignmentUpdateRequest request,
      HttpSession session, HttpServletRequest servletRequest) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    Assignment assignment = assignmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));
    if (!assignment.getTeacher().getId().equals(teacher.getId())) throw new BadRequestException("You can edit only your assignments.");
    assignment.setTitle(request.getTitle().trim());
    assignment.setDescription(request.getDescription() == null ? "" : request.getDescription().trim());
    assignment.setDueDate(LocalDate.parse(request.getDueDate()));
    assignment.setPoints(request.getPoints());
    assignmentRepository.save(assignment);
    return new ApiResponse<>(true, "Assignment updated.", toMap(assignment, servletRequest));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Object> delete(@PathVariable Long id, HttpSession session) {
    User teacher = sessionService.requireRole(session, UserRole.TEACHER);
    Assignment assignment = assignmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));
    if (!assignment.getTeacher().getId().equals(teacher.getId())) throw new BadRequestException("You can delete only your assignments.");
    submissionRepository.findByAssignmentTeacherIdOrderBySubmittedAtDesc(teacher.getId()).stream()
      .filter(item -> item.getAssignment().getId().equals(id))
      .toList()
      .forEach(submissionRepository::delete);
    assignmentRepository.delete(assignment);
    return new ApiResponse<>(true, "Assignment deleted.", null);
  }

  private void validatePdf(MultipartFile file) {
    if (file == null || file.isEmpty()) throw new BadRequestException("PDF file is required.");
    if (!"application/pdf".equalsIgnoreCase(file.getContentType())) throw new BadRequestException("Only PDF files are allowed.");
  }

  private Map<String, Object> toMap(Assignment assignment, HttpServletRequest request) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("id", assignment.getId());
    map.put("title", assignment.getTitle());
    map.put("description", assignment.getDescription());
    map.put("dueDate", assignment.getDueDate().toString());
    map.put("points", assignment.getPoints());
    map.put("teacherId", assignment.getTeacher().getId());
    map.put("teacherUserId", assignment.getTeacher().getUserId());
    map.put("teacherName", assignment.getTeacher().getName());
    map.put("subject", assignment.getTeacher().getSubject());
    map.put("questionPdfUrl", buildFileUrl(request, assignment.getQuestionPdfPath()));
    return map;
  }

  private String buildFileUrl(HttpServletRequest request, String storedPath) {
    return URI.create(request.getRequestURL().toString()).resolve(request.getContextPath() + "/uploads/" + storedPath).toString();
  }
}
