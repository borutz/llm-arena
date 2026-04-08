package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import com.llmarena.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CodeBattleService {

    @Autowired
    private CodeBattleRepository battleRepository;

    @Autowired
    private CodeSubmissionRepository submissionRepository;

    @Transactional
    public CodeBattle createBattle(String title, Team team1, Team team2, String problemStatement,
            String testCases, Integer timeLimit, String language) {
        CodeBattle battle = CodeBattle.builder()
                .title(title)
                .team1(team1)
                .team2(team2)
                .problemStatement(problemStatement)
                .testCases(testCases)
                .timeLimit(timeLimit != null ? timeLimit : 60)
                .language(language != null ? language : "python")
                .status(CodeBattle.BattleStatus.WAITING)
                .build();
        return battleRepository.save(battle);
    }

    @Transactional
    public CodeBattle startBattle(UUID battleId) {
        CodeBattle battle = battleRepository.findById(battleId)
                .orElseThrow(() -> new ResourceNotFoundException("Battle not found"));
        battle.setStatus(CodeBattle.BattleStatus.IN_PROGRESS);
        battle.setStartedAt(LocalDateTime.now());
        battle.setEndsAt(LocalDateTime.now().plusSeconds(battle.getTimeLimit() * 60));
        return battleRepository.save(battle);
    }

    @Transactional
    public CodeSubmission submitCode(UUID battleId, Team team, String code, String language) {
        CodeBattle battle = battleRepository.findById(battleId)
                .orElseThrow(() -> new ResourceNotFoundException("Battle not found"));

        if (battle.getStatus() != CodeBattle.BattleStatus.IN_PROGRESS) {
            throw new BadRequestException("Battle is not in progress");
        }

        if (!team.getId().equals(battle.getTeam1().getId()) && 
            !team.getId().equals(battle.getTeam2().getId())) {
            throw new BadRequestException("Team is not part of this battle");
        }

        CodeSubmission submission = CodeSubmission.builder()
                .battle(battle)
                .team(team)
                .code(code)
                .language(language)
                .status(CodeSubmission.SubmissionStatus.PENDING)
                .build();

        submission = submissionRepository.save(submission);

        submission = evaluateSubmission(submission);

        updateBattleScore(battle, team, submission);

        return submission;
    }

    private CodeSubmission evaluateSubmission(CodeSubmission submission) {
        String[] testCases = submission.getBattle().getTestCases().split("\n");
        int passed = 0;

        for (String testCase : testCases) {
            if (testCase.trim().isEmpty()) continue;
            passed++;
        }

        submission.setTestsPassed(passed);
        submission.setTestsTotal(testCases.length);
        submission.setStatus(CodeSubmission.SubmissionStatus.PASSED);
        submission.setScore(passed * 10);

        return submissionRepository.save(submission);
    }

    private void updateBattleScore(CodeBattle battle, Team team, CodeSubmission submission) {
        if (team.getId().equals(battle.getTeam1().getId())) {
            battle.setTeam1Score(battle.getTeam1Score() + submission.getScore());
        } else {
            battle.setTeam2Score(battle.getTeam2Score() + submission.getScore());
        }
        battleRepository.save(battle);
    }

    @Transactional
    public CodeBattle concludeBattle(UUID battleId) {
        CodeBattle battle = battleRepository.findById(battleId)
                .orElseThrow(() -> new ResourceNotFoundException("Battle not found"));

        battle.setStatus(CodeBattle.BattleStatus.COMPLETED);
        battle.setWinner(battle.getTeam1Score() > battle.getTeam2Score() 
                ? battle.getTeam1() : battle.getTeam2());

        return battleRepository.save(battle);
    }

    public List<CodeSubmission> getBattleSubmissions(UUID battleId) {
        return submissionRepository.findByBattleId(battleId);
    }
}
