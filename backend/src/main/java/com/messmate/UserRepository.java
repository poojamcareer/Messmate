package com.messmate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmployeeId(String employeeId);

    List<User> findByRole(Role role);

    // How many students live in the hostel right now (used for the headcount)
    long countByRoleAndActiveTrue(Role role);

    // How many active students sleep in one room
    long countByRoom_IdAndActiveTrue(Long roomId);

    // The same count for every room in one query: [roomId, count]
    @Query("select u.room.id, count(u) from User u where u.active = true and u.room is not null group by u.room.id")
    List<Object[]> countActiveByRoom();
}
