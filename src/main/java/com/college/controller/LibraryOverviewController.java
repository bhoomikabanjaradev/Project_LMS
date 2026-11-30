package com.college.controller;
import com.college.model.BorrowingRecord; import com.college.service.Phase5Service; import java.util.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api") public class LibraryOverviewController {
 private final Phase5Service s; public LibraryOverviewController(Phase5Service s){this.s=s;}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return s.dashboard();}
 @GetMapping("/notifications/overdue") public List<BorrowingRecord> overdue(){return s.overdue();}
 @GetMapping("/notifications/due-soon") public List<BorrowingRecord> dueSoon(){return s.dueSoon();}
}