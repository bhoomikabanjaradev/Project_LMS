package com.college.repository;
import com.college.model.BorrowingRecord; import java.time.LocalDate; import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord,Long>{
 List<BorrowingRecord> findAllByOrderByIssueDateDesc(); List<BorrowingRecord> findByStatusOrderByDueDateAsc(String status);
 List<BorrowingRecord> findByStatusAndDueDateBeforeOrderByDueDateAsc(String status,LocalDate date);
 List<BorrowingRecord> findByStatusAndDueDateBetweenOrderByDueDateAsc(String status,LocalDate from,LocalDate to);
 long countByStatus(String status);
}