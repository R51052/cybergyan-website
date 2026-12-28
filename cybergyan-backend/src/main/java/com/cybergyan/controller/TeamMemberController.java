
package com.cybergyan.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cybergyan.model.TeamMember;
import com.cybergyan.service.TeamMemberService;

@RestController
@RequestMapping("/api/team-members")
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(TeamMemberService teamMemberService) {
        this.teamMemberService = teamMemberService;
    }

    // 1. Public API: Get all active members
    @GetMapping
    public ResponseEntity<List<TeamMember>> getAllActiveMembers() {

        return ResponseEntity.ok(
                teamMemberService.getAllActiveMembers()
        );
    }

    // 2. Public API: Get members by type
    @GetMapping("/type/{memberType}")
    public ResponseEntity<List<TeamMember>> getMembersByType(
            @PathVariable TeamMember.MemberType memberType) {

        return ResponseEntity.ok(
                teamMemberService.getActiveMembersByType(memberType)
        );
    }

    // 3. Admin API: Get all members
    @GetMapping("/admin/all")
    public ResponseEntity<List<TeamMember>> getAllMembersForAdmin() {

        return ResponseEntity.ok(
                teamMemberService.getAllMembersForAdmin()
        );
    }

    // 4. Admin API: Get member by ID
    @GetMapping("/admin/{memberId}")
    public ResponseEntity<TeamMember> getMemberById(
            @PathVariable Long memberId) {

        return ResponseEntity.ok(
                teamMemberService.getMemberById(memberId)
        );
    }

    // 5. Admin API: Add new member
    @PostMapping("/admin")
    public ResponseEntity<TeamMember> addTeamMember(
            @RequestBody TeamMember teamMember) {

        TeamMember savedMember =
                teamMemberService.addTeamMember(teamMember);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedMember);
    }

    // 6. Admin API: Update member
    @PutMapping("/admin/{memberId}")
    public ResponseEntity<TeamMember> updateTeamMember(
            @PathVariable Long memberId,
            @RequestBody TeamMember teamMember) {

        TeamMember updatedMember =
                teamMemberService.updateTeamMember(
                        memberId,
                        teamMember
                );

        return ResponseEntity.ok(updatedMember);
    }

    // 7. Admin API: Soft delete member
    @DeleteMapping("/admin/{memberId}")
    public ResponseEntity<TeamMember> deleteTeamMember(
            @PathVariable Long memberId) {

        TeamMember deletedMember =
                teamMemberService.deleteTeamMember(memberId);

        return ResponseEntity.ok(deletedMember);
    }

    // 8. Admin API: Restore member
    @PatchMapping("/admin/{memberId}/restore")
    public ResponseEntity<TeamMember> restoreTeamMember(
            @PathVariable Long memberId) {

        TeamMember restoredMember =
                teamMemberService.restoreTeamMember(memberId);

        return ResponseEntity.ok(restoredMember);
    }
}
