package com.assignmate.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AssignmentUpdateRequest {
  @NotBlank private String title;
  private String description;
  @NotBlank private String dueDate;
  @NotNull private Integer points;
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public String getDueDate() { return dueDate; }
  public void setDueDate(String dueDate) { this.dueDate = dueDate; }
  public Integer getPoints() { return points; }
  public void setPoints(Integer points) { this.points = points; }
}
