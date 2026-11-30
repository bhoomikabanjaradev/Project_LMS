package com.college.controller;
import java.time.LocalDate;
public final class Phase5Dtos {private Phase5Dtos(){}
 public record StudentRequest(String studentId,String name,String email,String registrationNumber,int semester){}
 public record TeacherRequest(String teacherId,String name,String email,String department,String subject){}
 public record IssueRequest(String bookId,String borrowerType,String borrowerId,LocalDate issueDate,LocalDate dueDate){}
 public record ReturnRequest(LocalDate returnDate){}
}