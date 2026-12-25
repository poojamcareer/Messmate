package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintAgreeRepository extends JpaRepository<ComplaintAgree, Long> {

    long countByComplaint_Id(Long complaintId);

    boolean existsByComplaint_IdAndUser_Id(Long complaintId, Long userId);

    void deleteByComplaint_IdAndUser_Id(Long complaintId, Long userId);
}
