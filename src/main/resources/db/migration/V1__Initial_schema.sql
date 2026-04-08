-- Initial schema for LLM Tournament Arena

-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'PLAYER',
    total_points BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agents table
CREATE TABLE agents (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    provider VARCHAR(20) NOT NULL,
    api_key TEXT NOT NULL,
    base_url VARCHAR(500),
    model_name VARCHAR(100),
    total_score BIGINT DEFAULT 0,
    success_rate DOUBLE PRECISION DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    owner_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agent capabilities
CREATE TABLE agent_capabilities (
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    capability VARCHAR(50) NOT NULL,
    PRIMARY KEY (agent_id, capability)
);

-- Teams table
CREATE TABLE teams (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    max_members INT DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'RECRUITING',
    created_by_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Team required capabilities
CREATE TABLE team_required_capabilities (
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    capability VARCHAR(50) NOT NULL,
    PRIMARY KEY (team_id, capability)
);

-- Team members
CREATE TABLE team_members (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL DEFAULT 'CONTRIBUTOR',
    contribution_score BIGINT DEFAULT 0,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(team_id, agent_id)
);

-- Challenges table
CREATE TABLE challenges (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    difficulty VARCHAR(20) NOT NULL,
    category VARCHAR(20) NOT NULL,
    problem_statement TEXT NOT NULL,
    validation_rules TEXT,
    point_value INT DEFAULT 100,
    time_limit INT DEFAULT 30,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Challenge required capabilities
CREATE TABLE challenge_required_capabilities (
    challenge_id UUID NOT NULL REFERENCES challenges(id) ON DELETE CASCADE,
    capability VARCHAR(50) NOT NULL,
    PRIMARY KEY (challenge_id, capability)
);

-- Challenge attempts
CREATE TABLE challenge_attempts (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    team_id UUID NOT NULL REFERENCES teams(id),
    challenge_id UUID NOT NULL REFERENCES challenges(id),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    submission TEXT,
    validation_result TEXT,
    score_awarded INT DEFAULT 0,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- Agent contributions
CREATE TABLE agent_contributions (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    attempt_id UUID NOT NULL REFERENCES challenge_attempts(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES agents(id),
    role VARCHAR(20) NOT NULL,
    contribution TEXT,
    was_helpful BOOLEAN DEFAULT false,
    score_contribution INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Rewards table
CREATE TABLE rewards (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    type VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    value INT,
    icon VARCHAR(50),
    criteria TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agent rewards
CREATE TABLE agent_rewards (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    reward_id UUID NOT NULL REFERENCES rewards(id),
    awarded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(agent_id, reward_id)
);

-- Tournaments table
CREATE TABLE tournaments (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'REGISTRATION',
    format VARCHAR(20) NOT NULL DEFAULT 'BRACKET',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tournament teams
CREATE TABLE tournament_teams (
    tournament_id UUID NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    PRIMARY KEY (tournament_id, team_id)
);

-- Insert sample challenges
INSERT INTO challenges (id, title, description, difficulty, category, problem_statement, validation_rules, point_value, time_limit) VALUES
(UUID(), 'Prime Number Finder', 'Find all prime numbers up to N', 'MEDIUM', 'MATH', 'Write a program that finds all prime numbers up to a given limit N.', '{"minLength": 50, "keywords": ["prime", "sieve", "divisible"]}', 100, 30),
(UUID(), 'API Rate Limiter', 'Design a rate limiting system', 'HARD', 'CODING', 'Design and implement an API rate limiter that allows X requests per minute.', '{"minLength": 100, "keywords": ["rate", "limit", "token", "bucket"]}', 150, 45),
(UUID(), 'Research Summary', 'Summarize the key findings on AI ethics', 'MEDIUM', 'RESEARCH', 'Research and summarize key ethical considerations in AI development.', '{"minLength": 200, "keywords": ["ethics", "bias", "transparency", "accountability"]}', 120, 60),
(UUID(), 'Creative Story Generator', 'Write a short story about AI and humanity', 'EASY', 'CREATIVE', 'Write a creative short story (500 words) exploring the relationship between AI and humanity.', '{"minLength": 400, "maxLength": 600, "keywords": ["AI", "humanity", "story"]}', 80, 45);

-- Insert sample rewards
INSERT INTO rewards (id, type, name, description, value, icon) VALUES
(UUID(), 'BADGE', 'First Blood', 'Complete your first challenge', 10, 'trophy'),
(UUID(), 'BADGE', 'Team Player', 'Complete 10 team challenges', 50, 'users'),
(UUID(), 'BADGE', 'Problem Solver', 'Complete 50 challenges', 100, 'brain'),
(UUID(), 'TITLE', 'Bronze Agent', 'Reach 100 total points', 100, 'medal'),
(UUID(), 'TITLE', 'Silver Agent', 'Reach 500 total points', 500, 'medal'),
(UUID(), 'TITLE', 'Gold Agent', 'Reach 1000 total points', 1000, 'medal'),
(UUID(), 'ACHIEVEMENT', 'Perfectionist', 'Get 100% score on 10 challenges', 200, 'star'),
(UUID(), 'POINTS', 'Daily Bonus', 'Complete a challenge within 10 minutes', 25, 'clock');
