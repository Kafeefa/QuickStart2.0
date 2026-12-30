package com.example.quickstart.review;

import com.example.quickstart.common.ApiException;
import com.example.quickstart.tutor.TutorProfile;
import com.example.quickstart.tutor.TutorRepository;
import com.example.quickstart.user.AppUser;
import com.example.quickstart.user.Role;
import com.example.quickstart.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {
    private final ReviewRepository reviews;
    private final UserRepository users;
    private final TutorRepository tutors;

    public ReviewService(ReviewRepository reviews, UserRepository users,
                         TutorRepository tutors) {
        this.reviews = reviews;
        this.users = users;
        this.tutors = tutors;
    }

    public ReviewDtos.Response create(String email, Long tutorId,
                                      ReviewDtos.CreateRequest request) {
        AppUser student = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only students can review tutors");
        }
        TutorProfile tutor = tutors.findById(tutorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutor not found"));
        if (reviews.existsByStudentIdAndTutorId(student.getId(), tutorId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already reviewed this tutor");
        }
        Review review = new Review();
        review.setStudent(student);
        review.setTutor(tutor);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return toResponse(reviews.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewDtos.Response> byTutor(Long tutorId) {
        return reviews.findByTutorIdOrderByCreatedAtDesc(tutorId)
                .stream().map(this::toResponse).toList();
    }

    private ReviewDtos.Response toResponse(Review r) {
        return new ReviewDtos.Response(r.getId(), r.getTutor().getId(),
                r.getStudent().getId(), r.getStudent().getFullName(),
                r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
