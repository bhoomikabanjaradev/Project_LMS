package com.college.controller;
import com.college.model.TeacherEntity; import com.college.service.Phase5Service; import java.util.List; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/teachers") public class TeacherController {
 private final Phase5Service s; public TeacherController(Phase5Service s){this.s=s;}
 @GetMapping public List<TeacherEntity> all(){return s.teachers();} @GetMapping("/{id}") public TeacherEntity get(@PathVariable String id){return s.teacher(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public TeacherEntity add(@RequestBody Phase5Dtos.TeacherRequest r){return s.addTeacher(r);}
 @PutMapping("/{id}") public TeacherEntity update(@PathVariable String id,@RequestBody Phase5Dtos.TeacherRequest r){return s.updateTeacher(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){s.deleteTeacher(id);}
}