package com.college.auth;
import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository;
public interface LibrarySessionRepository extends JpaRepository<LibrarySession,String>{ Optional<LibrarySession> findByTokenAndExpiresAtAfter(String token, java.time.Instant now); }
