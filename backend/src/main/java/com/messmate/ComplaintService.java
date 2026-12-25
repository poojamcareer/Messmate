package com.messmate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

@Service
public class ComplaintService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final Set<String> CATEGORIES =
            Set.of("Food quality", "Hygiene", "Quantity", "Timing", "Other");

    private final ComplaintRepository complaintRepository;
    private final ComplaintAgreeRepository agreeRepository;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintAgreeRepository agreeRepository,
                            UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.agreeRepository = agreeRepository;
        this.userRepository = userRepository;
    }

    // Every student and the admin see the same board
    public List<ComplaintResponse> list(String email) {
        User me = findUser(email);
        return complaintRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(c -> toResponse(c, me))
                .toList();
    }

    public ComplaintResponse create(String email, ComplaintRequest request) {
        User me = findUser(email);

        if (!CATEGORIES.contains(request.category())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a valid category.");
        }

        Complaint complaint = new Complaint();
        complaint.setAuthor(me);
        complaint.setCategory(request.category());
        complaint.setDescription(request.text().trim());
        complaint.setStatus(ComplaintStatus.OPEN);
        complaint.setCreatedAt(LocalDateTime.now(IST));

        return toResponse(complaintRepository.save(complaint), me);
    }

    // Press "Me too" once to agree, press again to take it back
    @Transactional
    public ComplaintResponse toggleAgree(String email, Long complaintId) {
        User me = findUser(email);
        Complaint complaint = findComplaint(complaintId);

        if (agreeRepository.existsByComplaint_IdAndUser_Id(complaintId, me.getId())) {
            agreeRepository.deleteByComplaint_IdAndUser_Id(complaintId, me.getId());
        } else {
            ComplaintAgree agree = new ComplaintAgree();
            agree.setComplaint(complaint);
            agree.setUser(me);
            agreeRepository.save(agree);
        }
        return toResponse(complaint, me);
    }

    public ComplaintResponse updateStatus(String email, Long complaintId, ComplaintStatus status) {
        User me = findUser(email);
        Complaint complaint = findComplaint(complaintId);
        complaint.setStatus(status);
        return toResponse(complaintRepository.save(complaint), me);
    }

    /* ---------- Helpers ---------- */

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    private Complaint findComplaint(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint not found."));
    }

    private ComplaintResponse toResponse(Complaint c, User me) {
        User author = c.getAuthor();
        String room = author.getRoom() != null ? author.getRoom().getRoomNo() : "-";

        return new ComplaintResponse(
                c.getId(),
                author.getName(),
                room,
                c.getCategory(),
                c.getDescription(),
                c.getCreatedAt(),
                c.getStatus(),
                agreeRepository.countByComplaint_Id(c.getId()),
                agreeRepository.existsByComplaint_IdAndUser_Id(c.getId(), me.getId())
        );
    }
}
