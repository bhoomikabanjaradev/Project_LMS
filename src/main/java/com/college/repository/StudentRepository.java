package com.college.repository;
import com.college.model.StudentEntity; import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<StudentEntity,String>{boolean existsByEmailIgnoreCase(String email); boolean existsByRegistrationNumberIgnoreCase(String reg);}