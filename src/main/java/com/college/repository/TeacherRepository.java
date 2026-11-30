package com.college.repository;
import com.college.model.TeacherEntity; import org.springframework.data.jpa.repository.JpaRepository;
public interface TeacherRepository extends JpaRepository<TeacherEntity,String>{boolean existsByEmailIgnoreCase(String email);}