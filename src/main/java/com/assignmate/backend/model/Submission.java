package com.assignmate.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "submissions")
public class Submission {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "assignment_id", nullable = false)
  private Assignment assignment;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "student_id", nullable = false)
  private User student;

  @Column(nullable = false)
  private String answerPdfPath;

  @Column(nullable = false)
  private String answerPdfName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private SubmissionStatus status;

  private Integer grade;

  @Column(length = 2000)
  private String feedback;

  @Column(nullable = false)
  private LocalDateTime submittedAt;

  private LocalDateTime gradedAt;

  @PrePersist
  public void onCreate() {
    submittedAt = LocalDateTime.now();
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Assignment getAssignment() { return assignment; }
  public void setAssignment(Assignment assignment) { this.assignment = assignment; }
  public User getStudent() { return student; }
  public void setStudent(User student) { this.student = student; }
  public String getAnswerPdfPath() { return answerPdfPath; }
  public void setAnswerPdfPath(String answerPdfPath) { this.answerPdfPath = answerPdfPath; }
  public String getAnswerPdfName() { return answerPdfName; }
  public void setAnswerPdfName(String answerPdfName) { this.answerPdfName = answerPdfName; }
  public SubmissionStatus getStatus() { return status; }
  public void setStatus(SubmissionStatus status) { this.status = status; }
  public Integer getGrade() { return grade; }
  public void setGrade(Integer grade) { this.grade = grade; }
  public String getFeedback() { return feedback; }
  public void setFeedback(String feedback) { this.feedback = feedback; }
  public LocalDateTime getSubmittedAt() { return submittedAt; }
  public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
  public LocalDateTime getGradedAt() { return gradedAt; }
  public void setGradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; }
}
