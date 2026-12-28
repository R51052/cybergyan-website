
package com.cybergyan.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cybergyan.model.TeamMember;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByActiveTrueOrderByDisplayOrderAsc();

    List<TeamMember> findByMemberTypeAndActiveTrueOrderByDisplayOrderAsc(
        TeamMember.MemberType memberType
    );
}