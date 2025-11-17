package com.studentsahaaya.service;

import com.studentsahaaya.model.Complaint;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class ExcelService {

  @Value("${file.excel-path}")
  private String excelFilePath;

  public void initializeExcel() throws IOException {
    if (!Files.exists(Paths.get(excelFilePath))) {
      try (Workbook workbook = new XSSFWorkbook()) {
        Sheet sheet = workbook.createSheet("Complaints");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Student Name");
        header.createCell(1).setCellValue("Subject");
        header.createCell(2).setCellValue("Description");
        header.createCell(3).setCellValue("Image File");
        header.createCell(4).setCellValue("Created At");
        try (FileOutputStream out = new FileOutputStream(excelFilePath)) {
          workbook.write(out);
        }
      }
    }
  }

  public synchronized void appendComplaint(Complaint complaint) throws IOException {
    FileInputStream file = new FileInputStream(excelFilePath);
    Workbook workbook = new XSSFWorkbook(file);
    Sheet sheet = workbook.getSheetAt(0);
    int lastRow = sheet.getLastRowNum();
    Row newRow = sheet.createRow(lastRow + 1);

    newRow.createCell(0).setCellValue(complaint.getStudentName());
    newRow.createCell(1).setCellValue(complaint.getSubject());
    newRow.createCell(2).setCellValue(complaint.getDescription());
    newRow.createCell(3).setCellValue(complaint.getImageFileName());
    newRow.createCell(4).setCellValue(complaint.getCreatedAt().toString());

    file.close();
    try (FileOutputStream out = new FileOutputStream(excelFilePath)) {
      workbook.write(out);
    }
    workbook.close();
  }

  public List<Complaint> getAllComplaints() throws IOException {
    List<Complaint> complaints = new ArrayList<>();
    try (FileInputStream file = new FileInputStream(excelFilePath);
         Workbook workbook = new XSSFWorkbook(file)) {
      Sheet sheet = workbook.getSheetAt(0);
      int firstRow = 1; // skip header
      for (int i = firstRow; i <= sheet.getLastRowNum(); i++) {
        Row row = sheet.getRow(i);
        if (row == null) continue;
        Complaint complaint = new Complaint();
        complaint.setStudentName(row.getCell(0).getStringCellValue());
        complaint.setSubject(row.getCell(1).getStringCellValue());
        complaint.setDescription(row.getCell(2).getStringCellValue());
        complaint.setImageFileName(row.getCell(3) != null ? row.getCell(3).getStringCellValue() : "");
        complaint.setCreatedAt(LocalDateTime.parse(row.getCell(4).getStringCellValue()));
        complaints.add(complaint);
      }
    }
    return complaints;
  }
}
