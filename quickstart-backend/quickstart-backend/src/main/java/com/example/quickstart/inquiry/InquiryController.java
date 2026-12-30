package com.example.quickstart.inquiry;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {
    private final InquiryService service;

    public InquiryController(InquiryService service) {
        this.service = service;
    }

    @PostMapping("/tutors/{tutorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public InquiryDtos.Response create(Authentication auth, @PathVariable Long tutorId,
                                       @Valid @RequestBody InquiryDtos.CreateRequest request) {
        return service.create(auth.getName(), tutorId, request);
    }

    @GetMapping("/me")
    public List<InquiryDtos.Response> myInquiries(Authentication auth) {
        return service.myInquiries(auth.getName());
    }

    @PatchMapping("/{id}/status")
    public InquiryDtos.Response updateStatus(Authentication auth, @PathVariable Long id,
                                             @RequestBody InquiryDtos.StatusRequest request) {
        return service.updateStatus(auth.getName(), id, request.status());
    }
}
