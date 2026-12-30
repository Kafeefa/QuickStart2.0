package com.example.quickstart.tutor;

import com.example.quickstart.common.ApiException;
import com.example.quickstart.subject.Subject;
import com.example.quickstart.subject.SubjectRepository;
import com.example.quickstart.user.AppUser;
import com.example.quickstart.user.Role;
import com.example.quickstart.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class TutorService {
    private final TutorRepository tutors;
    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TutorSubjectRepository tutorSubjects;

    public TutorService(TutorRepository tutors, UserRepository users,
                        SubjectRepository subjects, TutorSubjectRepository tutorSubjects) {
        this.tutors = tutors;
        this.users = users;
        this.subjects = subjects;
        this.tutorSubjects = tutorSubjects;
    }

    public TutorDtos.TutorResponse updateMyProfile(String email,
                                                    TutorDtos.ProfileRequest request) {
        AppUser user = currentUser(email);
        if (user.getRole() != Role.TUTOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only tutors can edit tutor profiles");
        }
        TutorProfile profile = tutors.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found"));
        profile.setHeadline(request.headline());
        profile.setBio(request.bio());
        profile.setCity(request.city());
        profile.setCountry(request.country());
        profile.setExperienceYears(request.experienceYears());
        profile.setHourlyRate(request.hourlyRate());
        profile.setTeachingMode(request.teachingMode());
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public Page<TutorDtos.TutorResponse> search(String city, BigDecimal maxRate,
                                                 String name, Pageable pageable) {
        return tutors.search(blankToNull(city), maxRate, blankToNull(name), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TutorDtos.TutorResponse getById(Long id) {
        TutorProfile profile = tutors.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutor not found"));
        return toResponse(profile);
    }

    public void addSubject(String email, Long subjectId) {
        AppUser user = currentUser(email);
        if (user.getRole() != Role.TUTOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only tutors can add subjects");
        }
        TutorProfile profile = tutors.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
        Subject subject = subjects.findById(subjectId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subject not found"));
        if (tutorSubjects.existsByTutorIdAndSubjectId(profile.getId(), subjectId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Subject already added");
        }
        TutorSubject link = new TutorSubject();
        link.setTutor(profile);
        link.setSubject(subject);
        tutorSubjects.save(link);
    }

    public void removeSubject(String email, Long subjectId) {
        AppUser user = currentUser(email);
        TutorProfile profile = tutors.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
        tutorSubjects.deleteByTutorIdAndSubjectId(profile.getId(), subjectId);
    }

    private AppUser currentUser(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private TutorDtos.TutorResponse toResponse(TutorProfile p) {
        List<String> subjectNames = tutorSubjects.findByTutorId(p.getId()).stream()
                .map(link -> link.getSubject().getName()).toList();
        return new TutorDtos.TutorResponse(p.getId(), p.getUser().getId(),
                p.getUser().getFullName(), p.getUser().getEmail(),
                p.getHeadline(), p.getBio(), p.getCity(), p.getCountry(),
                p.getExperienceYears(), p.getHourlyRate(), p.getTeachingMode(),
                subjectNames, p.getUpdatedAt());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
