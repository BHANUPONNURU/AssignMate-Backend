package com.assignmate.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "assignments")
public class Assignment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "teacher_id", nullable = false)
  private User teacher;

  @Column(nullable = false, length = 150)
  private String title;

  @Column(length = 2000)
  private String description;

  @Column(nullable = false)
  private LocalDate dueDate;

  @Column(nullable = false)
  private Integer points;

  @Column(nullable = false)
  private String questionPdfPath;

  @Column(nullable = false)
  private String questionPdfName;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @PrePersist
  public void onCreate() {
    createdAt = LocalDateTime.now();
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public User getTeacher() { return teacher; }
  public void setTeacher(User teacher) { this.teacher = teacher; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public LocalDate getDueDate() { return dueDate; }
  public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
  public Integer getPoints() { return points; }
  public void setPoints(Integer points) { this.points = points; }
  public String getQuestionPdfPath() { return questionPdfPath; }
  public void setQuestionPdfPath(String questionPdfPath) { this.questionPdfPath = questionPdfPath; }
  public String getQuestionPdfName() { return questionPdfName; }
  public void setQuestionPdfName(String questionPdfName) { this.questionPdfName = questionPdfName; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
