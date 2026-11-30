package com.college.ui;

public class StudentDto {
    public String studentId;
    public String name;
    public String email;
    public String registrationNumber;
    public int semester;
    public StudentDto() { }
    public String getStudentId(){ return studentId; }
    public String getName(){ return name; }
    public String getEmail(){ return email; }
    public String getRegistrationNumber(){ return registrationNumber; }
    public int getSemester(){ return semester; }
}
