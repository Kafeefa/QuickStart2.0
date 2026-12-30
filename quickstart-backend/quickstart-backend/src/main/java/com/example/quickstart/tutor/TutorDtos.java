package com.example.quickstart.tutor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class TutorDtos {
    private TutorDtos() {}

    public record ProfileRequest(
            @Size(max = 120) String headline,
            @Size(max = 1000) String bio,
            @Size(max = 120) String city,
            @Size(max = 120) String country,
            @Min(0) @Max(60) Integer experienceYears,
            @DecimalMin("0.0") BigDecimal hourlyRate,
            @Pattern(regexp = "ONLINE|IN_PERSON|BOTH", message = "Use ONLINE, IN_PERSON or BOTH")
            String teachingMode) {}

    public record TutorResponse(
            Long tutorId, Long userId, String name, String email,
            String headline, String bio, String city, String country,
            Integer experienceYears, BigDecimal hourlyRate,
            String teachingMode, List<String> subjects, LocalDateTime updatedAt) {}
}
