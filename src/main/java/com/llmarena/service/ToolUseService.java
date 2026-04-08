package com.llmarena.service;

import com.llmarena.entity.*;
import com.llmarena.exception.*;
import com.llmarena.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ToolUseService {

    @Autowired
    private AgentToolRepository agentToolRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Transactional
    public AgentTool registerTool(Agent agent, String name, String description, 
            AgentTool.ToolType toolType, String config) {
        AgentTool tool = AgentTool.builder()
                .agent(agent)
                .name(name)
                .description(description)
                .toolType(toolType)
                .config(config)
                .build();

        return agentToolRepository.save(tool);
    }

    public List<AgentTool> getAgentTools(Agent agent) {
        return agentToolRepository.findByAgentAndIsEnabledTrue(agent);
    }

    @Transactional
    public ToolResult executeTool(AgentTool tool, String input) {
        if (!tool.getIsEnabled()) {
            throw new BadRequestException("Tool is disabled");
        }

        tool.setUseCount(tool.getUseCount() + 1);
        tool.setLastUsed(LocalDateTime.now());
        agentToolRepository.save(tool);

        switch (tool.getToolType()) {
            case CODE_EXECUTION:
                return executeCode(input);
            case WEB_SEARCH:
                return searchWeb(input);
            case CALCULATOR:
                return calculate(input);
            default:
                return new ToolResult(false, "Tool type not supported yet");
        }
    }

    private ToolResult executeCode(String code) {
        try {
            return new ToolResult(true, "Code execution simulated: " + code.substring(0, Math.min(50, code.length())));
        } catch (Exception e) {
            return new ToolResult(false, "Execution failed: " + e.getMessage());
        }
    }

    private ToolResult searchWeb(String query) {
        try {
            return new ToolResult(true, "Web search simulated for: " + query);
        } catch (Exception e) {
            return new ToolResult(false, "Search failed: " + e.getMessage());
        }
    }

    private ToolResult calculate(String expression) {
        try {
            double result = eval(expression);
            return new ToolResult(true, "Result: " + result);
        } catch (Exception e) {
            return new ToolResult(false, "Calculation error: " + e.getMessage());
        }
    }

    private double eval(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (; ; ) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (; ; ) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x = 0;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                }
                return x;
            }
        }.parse();
    }

    @Transactional
    public void disableTool(UUID toolId) {
        AgentTool tool = agentToolRepository.findById(toolId)
                .orElseThrow(() -> new ResourceNotFoundException("Tool not found"));
        tool.setIsEnabled(false);
        agentToolRepository.save(tool);
    }

    public static class ToolResult {
        private final boolean success;
        private final String output;

        public ToolResult(boolean success, String output) {
            this.success = success;
            this.output = output;
        }

        public boolean isSuccess() { return success; }
        public String getOutput() { return output; }
    }
}
