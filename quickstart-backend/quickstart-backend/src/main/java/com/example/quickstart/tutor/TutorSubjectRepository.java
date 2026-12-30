package com.example.quickstart.tutor;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TutorSubjectRepository extends JpaRepository<TutorSubject, Long> {
    List<TutorSubject> findByTutorId(Long tutorId);
    boolean existsByTutorIdAndSubjectId(Long tutorId, Long subjectId);
    void deleteByTutorIdAndSubjectId(Long tutorId, Long subjectId);
}
