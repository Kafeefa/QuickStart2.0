package com.example.quickstart.tutor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface TutorRepository extends JpaRepository<TutorProfile, Long> {
    Optional<TutorProfile> findByUserId(Long userId);

    @Query("""
        select t from TutorProfile t
        join fetch t.user u
        where t.active = true
          and (:city is null or lower(t.city) like lower(concat('%', :city, '%')))
          and (:maxRate is null or t.hourlyRate <= :maxRate)
          and (:name is null or lower(u.fullName) like lower(concat('%', :name, '%')))
        """)
    Page<TutorProfile> search(
            @Param("city") String city,
            @Param("maxRate") BigDecimal maxRate,
            @Param("name") String name,
            Pageable pageable);
}
