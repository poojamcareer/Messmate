package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AnnouncementReadRepository extends JpaRepository<AnnouncementRead, Long> {

    boolean existsByAnnouncement_IdAndUser_Id(Long announcementId, Long userId);

    void deleteByAnnouncement_Id(Long announcementId);

    // Which of these announcements has this student already read
    @Query("select r.announcement.id from AnnouncementRead r "
            + "where r.user.id = :userId and r.announcement.id in :ids")
    List<Long> findReadIds(@Param("userId") Long userId, @Param("ids") Collection<Long> ids);

    // How many students read each announcement: [announcementId, count]
    @Query("select r.announcement.id, count(r) from AnnouncementRead r "
            + "where r.announcement.id in :ids group by r.announcement.id")
    List<Object[]> countReads(@Param("ids") Collection<Long> ids);
}
