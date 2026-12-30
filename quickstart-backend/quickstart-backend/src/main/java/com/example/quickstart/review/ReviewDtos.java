package com.example.quickstart.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class ReviewDtos {
    private ReviewDtos() {}

    public record CreateRequest(@Min(1) @Max(5) Integer rating,
                                @Size(max = 1200) String comment) {}
    public record Response(Long id, Long tutorId, Long studentId,
                           String studentName, Integer rating,
                           String comment, LocalDateTime createdAt) {}
}
