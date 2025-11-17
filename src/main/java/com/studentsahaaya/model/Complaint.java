package com.studentsahaaya.model;

import java.time.LocalDateTime;

public class Complaint {
  private String studentName;
  private String subject;
  private String description;
  private String imageFileName;
  private LocalDateTime createdAt = LocalDateTime.now();

  // Getters and setters
  public String getStudentName() { return studentName; }
  public void setStudentName(String studentName) { this.studentName = studentName; }

  public String getSubject() { return subject; }
  public void setSubject(String subject) { this.subject = subject; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public String getImageFileName() { return imageFileName; }
  public void setImageFileName(String imageFileName) { this.imageFileName = imageFileName; }

  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

