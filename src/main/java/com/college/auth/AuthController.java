package com.college.auth;

import java.security.SecureRandom; import java.time.Instant; import java.time.temporal.ChronoUnit; import java.util.Base64; import java.util.Map;
import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final LibraryAccountRepository accounts; private final LibrarySessionRepository sessions; private final PasswordEncoder encoder;
 public AuthController(LibraryAccountRepository a, LibrarySessionRepository s, PasswordEncoder e){accounts=a;sessions=s;encoder=e;}
 @PostMapping("/login") public Map<String,Object> login(@RequestBody LoginRequest r){
  LibraryAccount a=accounts.findByUsernameIgnoreCase(r.username()==null?"":r.username().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password"));
  if(!a.isActive()||r.password()==null||!encoder.matches(r.password(),a.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
  byte[] b=new byte[32]; new SecureRandom().nextBytes(b); String token=Base64.getUrlEncoder().withoutPadding().encodeToString(b);
  sessions.save(new LibrarySession(token,a,Instant.now().plus(12,ChronoUnit.HOURS)));
  return Map.of("token",token,"username",a.getUsername(),"displayName",a.getDisplayName(),"role",a.getRole(),"mustChangePassword",a.isMustChangePassword());
 }
 @PostMapping("/logout") public void logout(@RequestHeader(value="Authorization",required=false) String h){if(h!=null&&h.startsWith("Bearer "))sessions.deleteById(h.substring(7));}
 @PostMapping("/accounts") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@RequestHeader("Authorization") String h,@RequestBody CreateAccountRequest r){
  LibrarySession s=valid(h); if(!s.getAccount().getRole().equals("ADMIN")) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only Admin can create accounts");
  String role=r.role()==null?"":r.role().toUpperCase(); if(!role.matches("STUDENT|TEACHER|LIBRARIAN")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Role must be STUDENT, TEACHER or LIBRARIAN");
  if(r.username()==null||r.username().isBlank()||r.temporaryPassword()==null||r.temporaryPassword().length()<10) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Username is required and temporary password must be at least 10 characters");
  if(accounts.findByUsernameIgnoreCase(r.username().trim()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");
  LibraryAccount a=new LibraryAccount();a.setUsername(r.username().trim());a.setDisplayName(r.displayName());a.setEmail(r.email());a.setRole(role);a.setPasswordHash(encoder.encode(r.temporaryPassword()));a.setMustChangePassword(true);accounts.save(a);
  return Map.of("username",a.getUsername(),"role",a.getRole(),"mustChangePassword",true);
 }
 @PostMapping("/change-password") public void changePassword(@RequestHeader("Authorization") String h,@RequestBody PasswordRequest r){LibraryAccount a=valid(h).getAccount();if(r.newPassword()==null||r.newPassword().length()<10)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must contain at least 10 characters");if(!encoder.matches(r.currentPassword(),a.getPasswordHash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Current password is incorrect");a.setPasswordHash(encoder.encode(r.newPassword()));a.setMustChangePassword(false);accounts.save(a);}
 LibrarySession valid(String h){if(h==null||!h.startsWith("Bearer "))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Login required");return sessions.findByTokenAndExpiresAtAfter(h.substring(7),Instant.now()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session expired; please log in again"));}
 public record LoginRequest(String username,String password){} public record CreateAccountRequest(String username,String displayName,String email,String role,String temporaryPassword){} public record PasswordRequest(String currentPassword,String newPassword){}
}
