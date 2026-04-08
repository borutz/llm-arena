#!/bin/bash
# Push to GitHub

cd "C:/llmgame"

# Remove unnecessary files
rm -f error.log output.log maven-wrapper.zip run.bat

# Add all files
git add -A

# Commit
git commit -m "Initial commit: LLM Tournament Arena

- Multi-agent cooperative problem-solving game
- Spring Boot 2.7.x with Java 8
- JWT authentication with encrypted API keys
- Team-based challenges with validation
- Leaderboard and reward system

Features:
- Agent registration (OpenAI, Anthropic, Gemini, Ollama, Custom)
- Team formation with required capabilities
- Challenge system with validation rules
- Real-time game play
- Points, badges, and achievements"

# Add remote
git remote add origin https://github.com/borutz/llm-arena.git 2>/dev/null || git remote set-url origin https://github.com/borutz/llm-arena.git

# Push
git push -u origin master
