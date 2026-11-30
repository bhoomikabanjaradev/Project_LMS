package com.college.auth;
import org.springframework.boot.CommandLineRunner; import org.springframework.core.env.Environment; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Component;
@Component public class AdminBootstrap implements CommandLineRunner {
 private final LibraryAccountRepository accounts; private final PasswordEncoder encoder; private final Environment env;
 public AdminBootstrap(LibraryAccountRepository a,PasswordEncoder e,Environment env){accounts=a;encoder=e;this.env=env;}
 @Override public void run(String... args){String username=env.getProperty("library.bootstrap-admin.username");String password=env.getProperty("library.bootstrap-admin.password");if(username==null||username.isBlank()||password==null||password.length()<12)return;
  if(accounts.findByUsernameIgnoreCase(username).isEmpty()){LibraryAccount a=new LibraryAccount();a.setUsername(username);a.setDisplayName(env.getProperty("library.bootstrap-admin.name","Library Administrator"));a.setEmail(env.getProperty("library.bootstrap-admin.email","admin@localhost"));a.setRole("ADMIN");a.setPasswordHash(encoder.encode(password));a.setMustChangePassword(true);accounts.save(a);}
 }
}
