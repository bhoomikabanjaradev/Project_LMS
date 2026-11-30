package com.college.model;
import jakarta.persistence.*;
@Entity @Table(name="teachers")
public class TeacherEntity {
 @Id @Column(name="teacher_id",nullable=false,unique=true,length=40) private String teacherId;
 @Column(nullable=false,length=120) private String name;
 @Column(nullable=false,unique=true,length=160) private String email;
 @Column(nullable=false,length=120) private String department;
 @Column(nullable=false,length=120) private String subject;
 public TeacherEntity(){}
 public TeacherEntity(String id,String n,String e,String d,String s){teacherId=id;name=n;email=e;department=d;subject=s;}
 public String getTeacherId(){return teacherId;} public String getName(){return name;} public String getEmail(){return email;} public String getDepartment(){return department;} public String getSubject(){return subject;}
 public void setName(String v){name=v;} public void setEmail(String v){email=v;} public void setDepartment(String v){department=v;} public void setSubject(String v){subject=v;}
}