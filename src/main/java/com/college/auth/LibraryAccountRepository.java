package com.college.auth;
import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository;
public interface LibraryAccountRepository extends JpaRepository<LibraryAccount,Long>{ Optional<LibraryAccount> findByUsernameIgnoreCase(String username); }
