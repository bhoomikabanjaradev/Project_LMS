package com.college.auth;

import jakarta.servlet.http.HttpServletRequest; import jakarta.servlet.http.HttpServletResponse; import java.time.Instant;
import org.springframework.stereotype.Component; import org.springframework.web.servlet.HandlerInterceptor;

@Component public class ApiAuthorization implements HandlerInterceptor {
 private final LibrarySessionRepository sessions;
 public ApiAuthorization(LibrarySessionRepository sessions){this.sessions=sessions;}
 @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) throws Exception {
  String path=request.getRequestURI(); if(!path.startsWith("/api/")||path.startsWith("/api/auth/login")) return true;
  String header=request.getHeader("Authorization"); if(header==null||!header.startsWith("Bearer ")){response.sendError(401,"Login required");return false;}
  LibrarySession s=sessions.findByTokenAndExpiresAtAfter(header.substring(7),Instant.now()).orElse(null); if(s==null){response.sendError(401,"Session expired");return false;}
  String role=s.getAccount().getRole(), method=request.getMethod();
  boolean write=!method.equals("GET")&&!method.equals("HEAD");
  if((role.equals("STUDENT")||role.equals("TEACHER")) && !(path.startsWith("/api/books") || path.equals("/api/auth/logout") || path.equals("/api/auth/change-password"))){response.sendError(403,"Your role does not have permission for this action");return false;}
  if(role.equals("LIBRARIAN") && path.startsWith("/api/auth/accounts")){response.sendError(403,"Only Admin can create accounts");return false;}
  return true;
 }
}
