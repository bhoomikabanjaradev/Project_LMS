package com.college.model;
import java.math.BigDecimal; import java.time.LocalDate; import jakarta.persistence.*;
@Entity @Table(name="borrowing_records",indexes={@Index(name="idx_borrower",columnList="borrower_type,borrower_id"),@Index(name="idx_due_date",columnList="due_date")})
public class BorrowingRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="book_id",nullable=false,length=60) private String bookId;
 @Column(name="borrower_type",nullable=false,length=20) private String borrowerType;
 @Column(name="borrower_id",nullable=false,length=40) private String borrowerId;
 @Column(name="borrower_name",nullable=false,length=120) private String borrowerName;
 @Column(name="issue_date",nullable=false) private LocalDate issueDate;
 @Column(name="due_date",nullable=false) private LocalDate dueDate;
 @Column(name="return_date") private LocalDate returnDate;
 @Column(name="fine_amount",nullable=false,precision=10,scale=2) private BigDecimal fineAmount=BigDecimal.ZERO;
 @Column(nullable=false,length=20) private String status="ISSUED";
 public BorrowingRecord(){}
 public BorrowingRecord(String b,String t,String bid,String bn,LocalDate issue,LocalDate due){bookId=b;borrowerType=t;borrowerId=bid;borrowerName=bn;issueDate=issue;dueDate=due;}
 public Long getId(){return id;} public String getBookId(){return bookId;} public String getBorrowerType(){return borrowerType;} public String getBorrowerId(){return borrowerId;} public String getBorrowerName(){return borrowerName;}
 public LocalDate getIssueDate(){return issueDate;} public LocalDate getDueDate(){return dueDate;} public LocalDate getReturnDate(){return returnDate;} public BigDecimal getFineAmount(){return fineAmount;} public String getStatus(){return status;}
 public void completeReturn(LocalDate d,BigDecimal f){returnDate=d;fineAmount=f;status="RETURNED";}
}