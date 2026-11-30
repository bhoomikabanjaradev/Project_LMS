
package com.college.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "library_sessions")
public class LibrarySession {

    @Id
    @Column(length = 64)
    private String token;

    @ManyToOne(optional = false)
    private LibraryAccount account;

    @Column(nullable = false)
    private Instant expiresAt;

    protected LibrarySession() {
    }

    public LibrarySession(String token, LibraryAccount account, Instant expiresAt) {
        this.token = token;
        this.account = account;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public LibraryAccount getAccount() {
        return account;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
