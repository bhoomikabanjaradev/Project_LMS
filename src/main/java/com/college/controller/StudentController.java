package com.college.controller;
import com.college.model.StudentEntity; import com.college.service.Phase5Service; import java.util.List; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/students") public class StudentController {
 private final Phase5Service s; public StudentController(Phase5Service s){this.s=s;}
 @GetMapping public List<StudentEntity> all(){return s.students();} @GetMapping("/{id}") public StudentEntity get(@PathVariable String id){return s.student(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public StudentEntity add(@RequestBody Phase5Dtos.StudentRequest r){return s.addStudent(r);}
 @PutMapping("/{id}") public StudentEntity update(@PathVariable String id,@RequestBody Phase5Dtos.StudentRequest r){return s.updateStudent(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){s.deleteStudent(id);}
}