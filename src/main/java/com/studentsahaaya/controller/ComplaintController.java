package com.studentsahaaya.controller;

import com.studentsahaaya.model.Complaint;
import com.studentsahaaya.service.ExcelService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ComplaintController {

  @Value("${file.upload-dir}")
  private String uploadDir;

  private final ExcelService excelService;
  private final List<Complaint> complaints = new ArrayList<>();

  public ComplaintController(ExcelService excelService) {
    this.excelService = excelService;
  }

  @PostConstruct
  public void init() throws IOException {
    Files.createDirectories(Paths.get(uploadDir));
    excelService.initializeExcel();
  }

  @GetMapping("/")
  public String index(Model model) {
    model.addAttribute("complaint", new Complaint());
    return "index";
  }

  @PostMapping("/submit")
  public String submit(@ModelAttribute Complaint complaint,
      @RequestParam("imageFile") MultipartFile file) throws IOException {

    // Save image if uploaded
    if (!file.isEmpty()) {
      String imageName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
      Path path = Paths.get(uploadDir, imageName);
      Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
      complaint.setImageFileName(imageName);
    }

    complaints.add(complaint);
    excelService.appendComplaint(complaint);

    return "redirect:/complaints";
  }

  @GetMapping("/complaints")
  public String listComplaints(Model model) throws IOException {
    List<Complaint> allComplaints = excelService.getAllComplaints();
    model.addAttribute("complaints", allComplaints);
    return "complaints";
  }
}
