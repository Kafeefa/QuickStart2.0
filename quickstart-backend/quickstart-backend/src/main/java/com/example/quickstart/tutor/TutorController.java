package com.example.quickstart.tutor;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/tutors")
public class TutorController {
    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping
    public Page<TutorDtos.TutorResponse> search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal maxRate,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 10, sort = "updatedAt") Pageable pageable) {
        return tutorService.search(city, maxRate, name, pageable);
    }

    @GetMapping("/{id}")
    public TutorDtos.TutorResponse getById(@PathVariable Long id) {
        return tutorService.getById(id);
    }

    @PutMapping("/me")
    public TutorDtos.TutorResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody TutorDtos.ProfileRequest request) {
        return tutorService.updateMyProfile(authentication.getName(), request);
    }

    @PostMapping("/me/subjects/{subjectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addSubject(Authentication authentication, @PathVariable Long subjectId) {
        tutorService.addSubject(authentication.getName(), subjectId);
    }

    @DeleteMapping("/me/subjects/{subjectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSubject(Authentication authentication, @PathVariable Long subjectId) {
        tutorService.removeSubject(authentication.getName(), subjectId);
    }
}
