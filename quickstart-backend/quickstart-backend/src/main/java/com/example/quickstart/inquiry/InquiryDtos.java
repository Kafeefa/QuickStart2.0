package com.example.quickstart.inquiry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class InquiryDtos {
    private InquiryDtos() {}

    public record CreateRequest(@NotBlank @Size(max = 1500) String message) {}
    public record StatusRequest(InquiryStatus status) {}
    public record Response(Long id, Long tutorId, Long studentId,
                           String studentName, String tutorName,
                           String message, InquiryStatus status,
                           LocalDateTime createdAt) {}
}
