package com.cybergyan.service;

import com.cybergyan.model.Membership;
import com.cybergyan.model.MembershipStatus;
import com.cybergyan.repository.MembershipRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;

    public MembershipService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    public Membership saveMembership(Membership membership) {
        String normalizedEmail = membership.getEmail().trim().toLowerCase();

        if (membershipRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalStateException(
                "A membership application with this email address already exists."
            );
        }

        membership.setFullName(membership.getFullName().trim());
        membership.setEmail(normalizedEmail);
        membership.setPhoneNumber(membership.getPhoneNumber().trim());
        membership.setCollegeName(membership.getCollegeName().trim());
        membership.setDepartment(membership.getDepartment().trim());
        membership.setYearOfStudy(membership.getYearOfStudy().trim());
        membership.setReasonToJoin(membership.getReasonToJoin().trim());
        // Always start public applications as PENDING (prevent self-approval).
        membership.setStatus(MembershipStatus.PENDING);

        return membershipRepository.save(membership);
    }

    public List<Membership> getAllMemberships() {
        return membershipRepository.findAll();
    }

    public Optional<Membership> getMembershipById(Long id) {
        return membershipRepository.findById(id);
    }

    public long getMembershipCount() {
        return membershipRepository.count();
    }
}
