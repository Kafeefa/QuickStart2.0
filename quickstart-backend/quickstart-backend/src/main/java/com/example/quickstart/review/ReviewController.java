package com.example.quickstart.review;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @PostMapping("/tutors/{tutorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDtos.Response create(Authentication auth, @PathVariable Long tutorId,
                                       @Valid @RequestBody ReviewDtos.CreateRequest request) {
        return service.create(auth.getName(), tutorId, request);
    }

    @GetMapping("/tutor/{tutorId}")
    public List<ReviewDtos.Response> byTutor(@PathVariable Long tutorId) {
        return service.byTutor(tutorId);
    }
}
