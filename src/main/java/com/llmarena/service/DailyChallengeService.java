package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class DailyChallengeService {

    @Autowired
    private DailyChallengeRepository dailyChallengeRepository;

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private ChallengeAttemptRepository attemptRepository;

    public DailyChallenge getTodayChallenge() {
        return dailyChallengeRepository.findByChallengeDate(LocalDate.now())
                .orElseGet(() -> createDailyChallenge());
    }

    public DailyChallenge createDailyChallenge() {
        List<Challenge> challenges = challengeRepository.findByStatus(Challenge.ChallengeStatus.ACTIVE);
        if (challenges.isEmpty()) {
            return null;
        }

        Random random = new Random();
        Challenge challenge = challenges.get(random.nextInt(challenges.size()));

        DailyChallenge daily = DailyChallenge.builder()
                .challenge(challenge)
                .challengeDate(LocalDate.now())
                .bonusMultiplier(2.0)
                .build();

        return dailyChallengeRepository.save(daily);
    }

    @Transactional
    public void recordAttempt(DailyChallenge daily, boolean success) {
        daily.setTotalAttempts(daily.getTotalAttempts() + 1);
        if (success) {
            daily.setSuccessfulAttempts(daily.getSuccessfulAttempts() + 1);
        }
        dailyChallengeRepository.save(daily);
    }

    public List<DailyChallenge> getRecentChallenges(int days) {
        List<DailyChallenge> all = dailyChallengeRepository.findAll();
        all.sort((a, b) -> b.getChallengeDate().compareTo(a.getChallengeDate()));
        return all.subList(0, Math.min(days, all.size()));
    }

    public double getSuccessRate(DailyChallenge daily) {
        if (daily.getTotalAttempts() == 0) return 0;
        return (double) daily.getSuccessfulAttempts() / daily.getTotalAttempts() * 100;
    }
}
