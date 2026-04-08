package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.exception.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkillTreeService {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private AgentSkillRepository agentSkillRepository;

    @Autowired
    private AgentRepository agentRepository;

    public List<Skill> getAllSkills() {
        return skillRepository.findByIsActiveTrue();
    }

    public List<Skill> getSkillsByType(String skillType) {
        return skillRepository.findBySkillType(skillType);
    }

    public List<AgentSkill> getAgentSkills(Agent agent) {
        return agentSkillRepository.findByAgent(agent);
    }

    @Transactional
    public AgentSkill upgradeSkill(Agent agent, UUID skillId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        AgentSkill agentSkill = agentSkillRepository.findByAgentAndSkill(agent, skill)
                .orElseGet(() -> {
                    if (skill.getPrerequisiteSkillId() != null) {
                        Skill prereq = skillRepository.findById(skill.getPrerequisiteSkillId())
                                .orElseThrow(() -> new BadRequestException("Prerequisite skill not found"));
                        AgentSkill prereqAgentSkill = agentSkillRepository.findByAgentAndSkill(agent, prereq)
                                .orElseThrow(() -> new BadRequestException("Prerequisite skill not unlocked"));
                        if (prereqAgentSkill.getCurrentLevel() < skill.getMaxLevel() / 2) {
                            throw new BadRequestException("Prerequisite skill level too low");
                        }
                    }

                    return AgentSkill.builder()
                            .agent(agent)
                            .skill(skill)
                            .currentLevel(0)
                            .xpInvested(0)
                            .build();
                });

        if (agentSkill.getCurrentLevel() >= skill.getMaxLevel()) {
            throw new BadRequestException("Skill already at max level");
        }

        int xpCost = skill.getXpCost() * (agentSkill.getCurrentLevel() + 1);
        Agent agentEntity = agentRepository.findById(agent.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (agentEntity.getTotalScore() < xpCost) {
            throw new BadRequestException("Not enough XP to upgrade skill");
        }

        agentEntity.setTotalScore(agentEntity.getTotalScore() - xpCost);
        agentRepository.save(agentEntity);

        agentSkill.setCurrentLevel(agentSkill.getCurrentLevel() + 1);
        agentSkill.setXpInvested(agentSkill.getXpInvested() + xpCost);

        return agentSkillRepository.save(agentSkill);
    }

    public double getSkillBonus(Agent agent, String bonusType) {
        return agentSkillRepository.findByAgent(agent).stream()
                .filter(as -> as.getSkill().getAbilityBonus() != null)
                .filter(as -> as.getSkill().getAbilityBonus().contains(bonusType))
                .mapToDouble(as -> as.getCurrentLevel() * 0.05)
                .sum();
    }
}
