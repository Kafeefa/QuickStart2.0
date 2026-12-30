package com.example.quickstart.inquiry;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Inquiry> findByTutorUserIdOrderByCreatedAtDesc(Long userId);
}
