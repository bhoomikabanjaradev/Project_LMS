package com.college.auth;
import org.springframework.context.annotation.Configuration; import org.springframework.web.servlet.config.annotation.InterceptorRegistry; import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration public class AuthWebConfig implements WebMvcConfigurer { private final ApiAuthorization auth; public AuthWebConfig(ApiAuthorization a){auth=a;} @Override public void addInterceptors(InterceptorRegistry r){r.addInterceptor(auth).addPathPatterns("/api/**");} }
