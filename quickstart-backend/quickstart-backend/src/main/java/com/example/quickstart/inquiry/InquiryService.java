package com.example.quickstart.inquiry;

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
public class InquiryService {
    private final InquiryRepository inquiries;
    private final UserRepository users;
    private final TutorRepository tutors;

    public InquiryService(InquiryRepository inquiries, UserRepository users,
                          TutorRepository tutors) {
        this.inquiries = inquiries;
        this.users = users;
        this.tutors = tutors;
    }

    public InquiryDtos.Response create(String email, Long tutorId,
                                       InquiryDtos.CreateRequest request) {
        AppUser student = user(email);
        if (student.getRole() != Role.STUDENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only students can send inquiries");
        }
        TutorProfile tutor = tutors.findById(tutorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tutor not found"));
        Inquiry inquiry = new Inquiry();
        inquiry.setStudent(student);
        inquiry.setTutor(tutor);
        inquiry.setMessage(request.message().trim());
        return toResponse(inquiries.save(inquiry));
    }

    @Transactional(readOnly = true)
    public List<InquiryDtos.Response> myInquiries(String email) {
        AppUser user = user(email);
        List<Inquiry> rows = user.getRole() == Role.TUTOR
                ? inquiries.findByTutorUserIdOrderByCreatedAtDesc(user.getId())
                : inquiries.findByStudentIdOrderByCreatedAtDesc(user.getId());
        return rows.stream().map(this::toResponse).toList();
    }

    public InquiryDtos.Response updateStatus(String email, Long inquiryId,
                                              InquiryStatus status) {
        if (status == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        AppUser user = user(email);
        Inquiry inquiry = inquiries.findById(inquiryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inquiry not found"));
        if (!inquiry.getTutor().getUser().getId().equals(user.getId())
                || user.getRole() != Role.TUTOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot update this inquiry");
        }
        inquiry.setStatus(status);
        return toResponse(inquiry);
    }

    private AppUser user(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private InquiryDtos.Response toResponse(Inquiry i) {
        return new InquiryDtos.Response(i.getId(), i.getTutor().getId(),
                i.getStudent().getId(), i.getStudent().getFullName(),
                i.getTutor().getUser().getFullName(), i.getMessage(),
                i.getStatus(), i.getCreatedAt());
    }
}
