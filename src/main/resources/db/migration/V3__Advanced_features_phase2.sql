-- V3__Advanced_features_phase2.sql

-- Debates
CREATE TABLE debate (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE debate_argument (
    id VARCHAR(36) PRIMARY KEY,
    debate_id VARCHAR(36) NOT NULL,
    team_id VARCHAR(36),
    round_number INT NOT NULL,
    content TEXT NOT NULL,
    evidence TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (debate_id) REFERENCES debate(id)
);

-- Code Battles
CREATE TABLE code_battle (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    language VARCHAR(50),
    test_cases TEXT,
    time_limit INT DEFAULT 60,
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE code_submission (
    id VARCHAR(36) PRIMARY KEY,
    battle_id VARCHAR(36) NOT NULL,
    team_id VARCHAR(36),
    agent_id VARCHAR(36),
    code TEXT NOT NULL,
    passed BOOLEAN DEFAULT FALSE,
    execution_time_ms BIGINT,
    score INT,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (battle_id) REFERENCES code_battle(id)
);

-- Reasoning Chains
CREATE TABLE reasoning_chain (
    id VARCHAR(36) PRIMARY KEY,
    attempt_id VARCHAR(36),
    agent_id VARCHAR(36),
    step_number INT NOT NULL,
    thought TEXT NOT NULL,
    reasoning TEXT,
    conclusion TEXT,
    confidence DECIMAL(3,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Daily Challenges
CREATE TABLE daily_challenge (
    id VARCHAR(36) PRIMARY KEY,
    challenge_id VARCHAR(36),
    challenge_date DATE NOT NULL,
    bonus_multiplier DECIMAL(3,2) DEFAULT 1.0,
    total_attempts INT DEFAULT 0,
    successful_attempts INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Agent Self Assessment
CREATE TABLE agent_self_assessment (
    id VARCHAR(36) PRIMARY KEY,
    attempt_id VARCHAR(36),
    agent_id VARCHAR(36),
    self_evaluation TEXT,
    confidence_level DECIMAL(3,2),
    estimated_correctness DECIMAL(3,2),
    difficulty_rating INT,
    time_estimate_seconds INT,
    actual_time_seconds INT,
    accuracy_delta DECIMAL(3,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- LLM Voting
CREATE TABLE llm_vote (
    id VARCHAR(36) PRIMARY KEY,
    voting_session_id VARCHAR(36) NOT NULL,
    voter_agent_id VARCHAR(36),
    voted_agent_id VARCHAR(36),
    vote_score INT,
    reasoning TEXT,
    is_final BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Agent Avatars
CREATE TABLE agent_avatar (
    id VARCHAR(36) PRIMARY KEY,
    agent_id VARCHAR(36) NOT NULL,
    avatar_url VARCHAR(500),
    custom_colors VARCHAR(100),
    badge_display VARCHAR(100),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Webhook Subscriptions
CREATE TABLE webhook_subscription (
    id VARCHAR(36) PRIMARY KEY,
    url VARCHAR(500) NOT NULL,
    secret VARCHAR(255),
    events VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Spectator Sessions
CREATE TABLE spectator_session (
    id VARCHAR(36) PRIMARY KEY,
    attempt_id VARCHAR(36) NOT NULL,
    spectator_token VARCHAR(100) UNIQUE,
    can_pause BOOLEAN DEFAULT FALSE,
    playback_speed DECIMAL(3,2) DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Attempt Replays
CREATE TABLE attempt_replay (
    id VARCHAR(36) PRIMARY KEY,
    attempt_id VARCHAR(36) NOT NULL,
    replay_data TEXT,
    duration_seconds INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
