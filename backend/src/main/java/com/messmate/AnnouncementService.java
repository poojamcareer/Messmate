package com.messmate;

import com.messmate.AnnouncementDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// Announcements from the admin, and the notifications students see
@Service
public class AnnouncementService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final int VISIBLE_DAYS = 7;

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementReadRepository readRepository;
    private final UserRepository userRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository,
                               AnnouncementReadRepository readRepository,
                               UserRepository userRepository) {
        this.announcementRepository = announcementRepository;
        this.readRepository = readRepository;
        this.userRepository = userRepository;
    }

    /* ---------- For students ---------- */

    // The announcements of the last 7 days, newest first, with read or unread
    public List<NotificationResponse> forStudent(String email) {
        User me = findUser(email);
        List<Announcement> recent = recentAnnouncements();
        Set<Long> readIds = readIds(me.getId(), recent);

        return recent.stream()
                .map(a -> new NotificationResponse(a.getId(), a.getType(), a.getTitle(), a.getMessage(),
                        a.getCreatedAt(), readIds.contains(a.getId())))
                .toList();
    }

    public void markRead(String email, Long announcementId) {
        User me = findUser(email);
        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found."));

        if (!readRepository.existsByAnnouncement_IdAndUser_Id(announcementId, me.getId())) {
            saveRead(announcement, me);
        }
    }

    public void markAllRead(String email) {
        User me = findUser(email);
        List<Announcement> recent = recentAnnouncements();
        Set<Long> readIds = readIds(me.getId(), recent);

        for (Announcement announcement : recent) {
            if (!readIds.contains(announcement.getId())) {
                saveRead(announcement, me);
            }
        }
    }

    /* ---------- For the admin ---------- */

    public AdminAnnouncementResponse create(String adminEmail, AnnouncementRequest request) {
        User admin = findUser(adminEmail);

        if (request.type() == null) {
            throw bad("Please choose the type of announcement.");
        }
        String title = request.title() == null ? "" : request.title().trim();
        String message = request.message() == null ? "" : request.message().trim();
        if (title.isEmpty() || message.isEmpty()) {
            throw bad("Please add a title and a message.");
        }
        if (title.length() > 100) {
            throw bad("The title can be at most 100 characters.");
        }
        if (message.length() > 500) {
            throw bad("The message can be at most 500 characters.");
        }

        Announcement announcement = new Announcement();
        announcement.setType(request.type());
        announcement.setTitle(title);
        announcement.setMessage(message);
        announcement.setCreatedAt(LocalDateTime.now(IST));
        announcement.setPostedBy(admin.getName());

        long totalStudents = userRepository.countByRoleAndActiveTrue(Role.STUDENT);
        return toAdminResponse(announcementRepository.save(announcement), 0, totalStudents);
    }

    public List<AdminAnnouncementResponse> listForAdmin() {
        List<Announcement> list = announcementRepository.findTop50ByOrderByCreatedAtDesc();
        long totalStudents = userRepository.countByRoleAndActiveTrue(Role.STUDENT);

        Map<Long, Long> readCounts = new HashMap<>();
        if (!list.isEmpty()) {
            List<Long> ids = list.stream().map(Announcement::getId).toList();
            for (Object[] row : readRepository.countReads(ids)) {
                readCounts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            }
        }

        return list.stream()
                .map(a -> toAdminResponse(a, readCounts.getOrDefault(a.getId(), 0L), totalStudents))
                .toList();
    }

    @Transactional
    public void delete(Long announcementId) {
        if (!announcementRepository.existsById(announcementId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found.");
        }
        deleteWithReads(announcementId);
    }

    /* ---------- Automatic "special meal" announcements ---------- */

    // Called when the planner saves a meal: a special meal creates (or updates) its announcement,
    // and un-ticking the star removes it again.
    @Transactional
    public void syncSpecialMeal(Meal meal) {
        Optional<Announcement> existing = announcementRepository.findByRelatedMealId(meal.getId());

        if (!meal.isSpecial()) {
            existing.ifPresent(a -> deleteWithReads(a.getId()));
            return;
        }

        String day = meal.getMealDate().format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.ENGLISH));
        String mealName = meal.getMealType().name().toLowerCase();

        Announcement announcement = existing.orElseGet(() -> {
            Announcement a = new Announcement();
            a.setType(AnnouncementType.SPECIAL_MEAL);
            a.setCreatedAt(LocalDateTime.now(IST));
            a.setPostedBy("System");
            a.setRelatedMealId(meal.getId());
            return a;
        });
        announcement.setTitle("Special " + mealName + " on " + day);
        announcement.setMessage(meal.getItems());
        announcementRepository.save(announcement);
    }

    // Called when a meal is deleted from the planner
    @Transactional
    public void removeForMeal(Long mealId) {
        announcementRepository.findByRelatedMealId(mealId)
                .ifPresent(a -> deleteWithReads(a.getId()));
    }

    /* ---------- Helpers ---------- */

    private List<Announcement> recentAnnouncements() {
        return announcementRepository.findByCreatedAtAfterOrderByCreatedAtDesc(
                LocalDateTime.now(IST).minusDays(VISIBLE_DAYS));
    }

    private Set<Long> readIds(Long userId, List<Announcement> announcements) {
        if (announcements.isEmpty()) {
            return new HashSet<>();
        }
        List<Long> ids = announcements.stream().map(Announcement::getId).toList();
        return new HashSet<>(readRepository.findReadIds(userId, ids));
    }

    private void saveRead(Announcement announcement, User user) {
        AnnouncementRead read = new AnnouncementRead();
        read.setAnnouncement(announcement);
        read.setUser(user);
        readRepository.save(read);
    }

    private void deleteWithReads(Long announcementId) {
        readRepository.deleteByAnnouncement_Id(announcementId);
        announcementRepository.deleteById(announcementId);
    }

    private AdminAnnouncementResponse toAdminResponse(Announcement a, long readCount, long totalStudents) {
        return new AdminAnnouncementResponse(a.getId(), a.getType(), a.getTitle(), a.getMessage(),
                a.getCreatedAt(), a.getPostedBy(), a.getRelatedMealId() != null, readCount, totalStudents);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
