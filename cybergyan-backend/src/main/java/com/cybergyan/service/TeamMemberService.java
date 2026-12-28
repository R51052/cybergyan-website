
package com.cybergyan.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybergyan.model.TeamMember;
import com.cybergyan.repository.TeamMemberRepository;

@Service
@Transactional(readOnly = true)
public class TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;

    public TeamMemberService(TeamMemberRepository teamMemberRepository) {
        this.teamMemberRepository = teamMemberRepository;
    }

    // 1. Get all active team members
    public List<TeamMember> getAllActiveMembers() {
        return teamMemberRepository
                .findByActiveTrueOrderByDisplayOrderAsc();
    }

    // 2. Get active team members by type
    public List<TeamMember> getActiveMembersByType(
            TeamMember.MemberType memberType) {

        return teamMemberRepository
                .findByMemberTypeAndActiveTrueOrderByDisplayOrderAsc(
                        memberType
                );
    }

    // 3. Get all members for admin
    public List<TeamMember> getAllMembersForAdmin() {
        return teamMemberRepository.findAll();
    }

    // 4. Get one member by ID
    public TeamMember getMemberById(Long memberId) {
        return teamMemberRepository.findById(memberId)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Team member not found with ID: " + memberId
                    )
                );
    }

    // 5. Add a new team member
    @Transactional
    public TeamMember addTeamMember(TeamMember teamMember) {
        return teamMemberRepository.save(teamMember);
    }

    // 6. Update an existing team member
    @Transactional
    public TeamMember updateTeamMember(
            Long memberId,
            TeamMember updatedMember) {

        TeamMember existingMember = getMemberById(memberId);

        existingMember.setFullName(updatedMember.getFullName());
        existingMember.setMemberType(updatedMember.getMemberType());
        existingMember.setDesignation(updatedMember.getDesignation());
        existingMember.setShortBio(updatedMember.getShortBio());
        existingMember.setBiography(updatedMember.getBiography());
        existingMember.setProfileImageUrl(
                updatedMember.getProfileImageUrl()
        );
        existingMember.setLinkedinUrl(updatedMember.getLinkedinUrl());
        existingMember.setDisplayOrder(updatedMember.getDisplayOrder());
        existingMember.setFeatured(updatedMember.isFeatured());
        existingMember.setActive(updatedMember.isActive());

        return teamMemberRepository.save(existingMember);
    }

    // 7. Delete a team member (Soft Delete)
    @Transactional
    public TeamMember deleteTeamMember(Long memberId) {

        TeamMember existingMember = getMemberById(memberId);

        existingMember.setActive(false);

        return teamMemberRepository.save(existingMember);
    }

    // 8. Restore an inactive team member
    @Transactional
    public TeamMember restoreTeamMember(Long memberId) {

        TeamMember existingMember = getMemberById(memberId);

        existingMember.setActive(true);

        return teamMemberRepository.save(existingMember);
    }
}
