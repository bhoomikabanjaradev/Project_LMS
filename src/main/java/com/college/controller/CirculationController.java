package com.college.controller;
import com.college.model.BorrowingRecord; import com.college.service.Phase5Service; import java.util.List; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/borrowings") public class CirculationController {
 private final Phase5Service s; public CirculationController(Phase5Service s){this.s=s;}
 @GetMapping public List<BorrowingRecord> all(){return s.allRecords();} @GetMapping("/active") public List<BorrowingRecord> active(){return s.activeRecords();}
 @PostMapping("/issue") @ResponseStatus(HttpStatus.CREATED) public BorrowingRecord issue(@RequestBody Phase5Dtos.IssueRequest r){return s.issue(r);}
 @PostMapping("/{id}/return") public BorrowingRecord ret(@PathVariable Long id,@RequestBody(required=false) Phase5Dtos.ReturnRequest r){return s.returnBook(id,r);}
}