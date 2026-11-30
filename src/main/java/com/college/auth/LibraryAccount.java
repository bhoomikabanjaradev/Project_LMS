package com.college.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "library_accounts", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
public class LibraryAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80) private String username;
    @Column(nullable = false, length = 120) private String displayName;
    @Column(nullable = false, length = 180) private String email;
    @Column(nullable = false, length = 20) private String role;
    @Column(nullable = false, length = 100) private String passwordHash;
    @Column(nullable = false) private boolean mustChangePassword = true;
    @Column(nullable = false) private boolean active = true;
    private Instant createdAt = Instant.now();
    public Long getId(){return id;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public boolean isMustChangePassword(){return mustChangePassword;} public void setMustChangePassword(boolean v){mustChangePassword=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public Instant getCreatedAt(){return createdAt;}
}
