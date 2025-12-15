package com.example.repository;

import com.example.model.BookRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookRecordRepository extends JpaRepository<BookRecord, Long> {

    @Query("SELECT CAST(br.issueDate as string), COUNT(br) FROM BookRecord br GROUP BY br.issueDate ORDER BY br.issueDate ASC")
    List<Object[]> findDailyStats();
}