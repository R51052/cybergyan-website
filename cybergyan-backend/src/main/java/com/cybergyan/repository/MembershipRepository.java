package com.cybergyan.repository;

import com.cybergyan.model.Membership;
import com.cybergyan.model.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    boolean existsByEmailIgnoreCase(String email);

    List<Membership> findAllByOrderByCreatedAtDesc();

    List<Membership> findTop5ByOrderByCreatedAtDesc();

    long countByStatus(MembershipStatus status);

    @Query("SELECT COUNT(m) FROM Membership m WHERE m.status = com.cybergyan.model.MembershipStatus.PENDING OR m.status IS NULL")
    long countPendingMemberships();
}