package com.llmarena.validation;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Pattern;

@Component
public class ChallengeValidator {

    public Map<String, Object> validate(String submission, String rulesJson) {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("score", 100);
        result.put("errors", new ArrayList<>());
        result.put("warnings", new ArrayList<>());

        if (submission == null || submission.trim().isEmpty()) {
            result.put("valid", false);
            result.put("score", 0);
            ((List<String>) result.get("errors")).add("Submission is empty");
            return result;
        }

        if (rulesJson == null || rulesJson.isEmpty()) {
            return result;
        }

        try {
            Map<String, Object> rules = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(rulesJson, Map.class);
            
            validateByRules(submission, rules, result);
            
        } catch (Exception e) {
            result.put("valid", false);
            result.put("score", 0);
            ((List<String>) result.get("errors")).add("Invalid validation rules: " + e.getMessage());
        }

        return result;
    }

    private void validateByRules(String submission, Map<String, Object> rules, Map<String, Object> result) {
        List<String> errors = (List<String>) result.get("errors");
        List<String> warnings = (List<String>) result.get("warnings");
        
        if (rules.containsKey("minLength")) {
            int minLength = (int) rules.get("minLength");
            if (submission.length() < minLength) {
                errors.add("Submission too short. Minimum: " + minLength);
            }
        }

        if (rules.containsKey("maxLength")) {
            int maxLength = (int) rules.get("maxLength");
            if (submission.length() > maxLength) {
                errors.add("Submission too long. Maximum: " + maxLength);
            }
        }

        if (rules.containsKey("requiredPattern")) {
            String pattern = (String) rules.get("requiredPattern");
            if (!Pattern.matches(pattern, submission)) {
                errors.add("Submission does not match required pattern");
            }
        }

        if (rules.containsKey("forbiddenPatterns")) {
            List<String> forbidden = (List<String>) rules.get("forbiddenPatterns");
            for (String forbid : forbidden) {
                if (submission.toLowerCase().contains(forbid.toLowerCase())) {
                    errors.add("Submission contains forbidden content: " + forbid);
                }
            }
        }

        if (rules.containsKey("keywords")) {
            List<String> keywords = (List<String>) rules.get("keywords");
            List<String> found = new ArrayList<>();
            for (String keyword : keywords) {
                if (submission.toLowerCase().contains(keyword.toLowerCase())) {
                    found.add(keyword);
                }
            }
            double requiredPercentage = rules.containsKey("keywordThreshold") 
                ? (double) rules.get("keywordThreshold") 
                : 50.0;
            double foundPercentage = (double) found.size() / keywords.size() * 100;
            
            if (foundPercentage < requiredPercentage) {
                warnings.add("Missing required keywords. Found " + found.size() + "/" + keywords.size());
            }
        }

        if (rules.containsKey("expectedOutput")) {
            String expected = (String) rules.get("expectedOutput");
            if (!submission.trim().equalsIgnoreCase(expected.trim())) {
                double similarity = calculateSimilarity(submission.trim(), expected.trim());
                double currentScore = (double) result.get("score");
                result.put("score", (int) (currentScore * similarity));
            }
        }

        if (!errors.isEmpty()) {
            result.put("valid", false);
            result.put("score", 0);
        } else if (!warnings.isEmpty()) {
            int currentScore = (int) result.get("score");
            result.put("score", currentScore - 10);
        }
    }

    private double calculateSimilarity(String s1, String s2) {
        s1 = s1.toLowerCase();
        s2 = s2.toLowerCase();
        
        if (s1.equals(s2)) return 1.0;
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;

        String[] words1 = s1.split("\\s+");
        String[] words2 = s2.split("\\s+");
        
        Set<String> set1 = new HashSet<>(Arrays.asList(words1));
        Set<String> set2 = new HashSet<>(Arrays.asList(words2));
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return (double) intersection.size() / union.size();
    }
}
