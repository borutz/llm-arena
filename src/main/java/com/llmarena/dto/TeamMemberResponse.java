package com.llmarena.dto;

import com.llmarena.entity.TeamMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberResponse {
    private UUID id;
    private UUID agentId;
    private String agentName;
    private TeamMember.MemberRole role;
    private Long contributionScore;
}
