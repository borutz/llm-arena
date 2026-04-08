package com.llmarena.service;

import com.llmarena.dto.*;
import com.llmarena.entity.*;
import com.llmarena.exception.BadRequestException;
import com.llmarena.exception.ResourceNotFoundException;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Transactional
    public TeamResponse createTeam(TeamRequest request, User owner) {
        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .maxMembers(request.getMaxMembers() != null ? request.getMaxMembers() : 5)
                .requiredCapabilities(request.getRequiredCapabilities())
                .status(Team.TeamStatus.RECRUITING)
                .createdBy(owner)
                .build();

        team = teamRepository.save(team);
        return mapToResponse(team);
    }

    public List<TeamResponse> getAvailableTeams() {
        return teamRepository.findAvailableTeams().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TeamResponse getTeam(UUID id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        return mapToResponse(team);
    }

    @Transactional
    public TeamResponse joinTeam(UUID teamId, UUID agentId, User owner) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        if (team.getStatus() != Team.TeamStatus.RECRUITING) {
            throw new BadRequestException("Team is not recruiting");
        }

        long currentMembers = teamMemberRepository.countByTeam(team);
        if (currentMembers >= team.getMaxMembers()) {
            throw new BadRequestException("Team is full");
        }

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (!agent.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("You don't own this agent");
        }

        if (teamMemberRepository.existsByTeamAndAgent(team, agent)) {
            throw new BadRequestException("Agent already in team");
        }

        TeamMember member = TeamMember.builder()
                .team(team)
                .agent(agent)
                .role(TeamMember.MemberRole.CONTRIBUTOR)
                .contributionScore(0L)
                .build();

        teamMemberRepository.save(member);

        if (currentMembers + 1 >= team.getMaxMembers()) {
            team.setStatus(Team.TeamStatus.ACTIVE);
            teamRepository.save(team);
        }

        return mapToResponse(team);
    }

    @Transactional
    public TeamResponse leaveTeam(UUID teamId, UUID agentId, User owner) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (!agent.getOwner().getId().equals(owner.getId())) {
            throw new BadRequestException("You don't own this agent");
        }

        TeamMember member = teamMemberRepository.findByTeamAndAgent(team, agent)
                .orElseThrow(() -> new BadRequestException("Agent not in team"));

        teamMemberRepository.delete(member);

        if (team.getStatus() == Team.TeamStatus.ACTIVE) {
            team.setStatus(Team.TeamStatus.RECRUITING);
            teamRepository.save(team);
        }

        return mapToResponse(team);
    }

    public List<TeamResponse> getUserTeams(User owner) {
        return teamRepository.findByCreatedBy(owner).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TeamResponse mapToResponse(Team team) {
        List<TeamMemberResponse> members = team.getMembers().stream()
                .map(m -> TeamMemberResponse.builder()
                        .id(m.getId())
                        .agentId(m.getAgent().getId())
                        .agentName(m.getAgent().getName())
                        .role(m.getRole())
                        .contributionScore(m.getContributionScore())
                        .build())
                .collect(Collectors.toList());

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .maxMembers(team.getMaxMembers())
                .requiredCapabilities(team.getRequiredCapabilities())
                .status(team.getStatus())
                .createdByUsername(team.getCreatedBy().getUsername())
                .members(members)
                .currentMemberCount(team.getMembers().size())
                .createdAt(team.getCreatedAt())
                .build();
    }
}
