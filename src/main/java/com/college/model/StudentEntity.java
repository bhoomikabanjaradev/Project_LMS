package com.college.model;
import jakarta.persistence.*;
@Entity @Table(name="students")
public class StudentEntity {
 @Id @Column(name="student_id",nullable=false,unique=true,length=40) private String studentId;
 @Column(nullable=false,length=120) private String name;
 @Column(nullable=false,unique=true,length=160) private String email;
 @Column(name="registration_number",nullable=false,unique=true,length=60) private String registrationNumber;
 @Column(nullable=false) private int semester;
 public StudentEntity(){}
 public StudentEntity(String id,String n,String e,String reg,int sem){studentId=id;name=n;email=e;registrationNumber=reg;semester=sem;}
 public String getStudentId(){return studentId;} public String getName(){return name;} public String getEmail(){return email;}
 public String getRegistrationNumber(){return registrationNumber;} public int getSemester(){return semester;}
 public void setName(String v){name=v;} public void setEmail(String v){email=v;} public void setRegistrationNumber(String v){registrationNumber=v;} public void setSemester(int v){semester=v;}
}