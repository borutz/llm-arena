package com.llmarena.dto;

import com.llmarena.entity.Team;
import com.llmarena.entity.TeamMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponse {
    private UUID id;
    private String name;
    private String description;
    private Integer maxMembers;
    private List<String> requiredCapabilities;
    private Team.TeamStatus status;
    private String createdByUsername;
    private List<TeamMemberResponse> members;
    private int currentMemberCount;
    private LocalDateTime createdAt;
}
