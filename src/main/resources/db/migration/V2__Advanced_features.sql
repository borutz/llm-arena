-- V2: Advanced features migration

-- Seasons table
CREATE TABLE seasons (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    total_participants INT DEFAULT 0,
    point_multiplier DOUBLE PRECISION DEFAULT 1.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Season rankings
CREATE TABLE season_rankings (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    season_id UUID NOT NULL REFERENCES seasons(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    rank_position INT,
    total_score BIGINT DEFAULT 0,
    challenges_completed INT DEFAULT 0,
    wins INT DEFAULT 0,
    losses INT DEFAULT 0,
    rank_changed INT DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(season_id, agent_id)
);

-- Achievements table
CREATE TABLE achievements (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL,
    icon VARCHAR(50),
    point_value INT DEFAULT 0,
    criteria_type VARCHAR(50),
    criteria_value INT,
    is_secret BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Achievement tags
CREATE TABLE achievement_tags (
    achievement_id UUID NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    tag VARCHAR(50) NOT NULL,
    PRIMARY KEY (achievement_id, tag)
);

-- Agent achievements
CREATE TABLE agent_achievements (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    achievement_id UUID NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    earned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    note TEXT,
    season_id UUID REFERENCES seasons(id),
    UNIQUE(agent_id, achievement_id)
);

-- Alliances
CREATE TABLE alliances (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    max_teams INT DEFAULT 10,
    created_by_id UUID NOT NULL REFERENCES users(id),
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Alliance teams
CREATE TABLE alliance_teams (
    alliance_id UUID NOT NULL REFERENCES alliances(id) ON DELETE CASCADE,
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    PRIMARY KEY (alliance_id, team_id)
);

-- Agent memories
CREATE TABLE agent_memories (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    context TEXT,
    memory_type VARCHAR(50),
    importance_score INT DEFAULT 0,
    used_count INT DEFAULT 0,
    last_used TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Skills
CREATE TABLE skills (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    skill_type VARCHAR(50),
    max_level INT DEFAULT 5,
    xp_cost INT DEFAULT 100,
    prerequisite_skill_id UUID REFERENCES skills(id),
    ability_bonus TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agent skills
CREATE TABLE agent_skills (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    skill_id UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    current_level INT DEFAULT 0,
    xp_invested INT DEFAULT 0,
    unlocked_at TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(agent_id, skill_id)
);

-- Agent tools
CREATE TABLE agent_tools (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    tool_type VARCHAR(20) NOT NULL,
    config TEXT,
    is_enabled BOOLEAN DEFAULT true,
    use_count INT DEFAULT 0,
    last_used TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tournament brackets
CREATE TABLE tournament_brackets (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    tournament_id UUID NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    round_number INT,
    match_number INT,
    team1_id UUID REFERENCES teams(id),
    team2_id UUID REFERENCES teams(id),
    winner_id UUID REFERENCES teams(id),
    team1_score INT,
    team2_score INT,
    status VARCHAR(20) DEFAULT 'SCHEDULED',
    scheduled_at TIMESTAMP,
    completed_at TIMESTAMP
);

-- Moderation queue
CREATE TABLE moderation_queue (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    item_type VARCHAR(20) NOT NULL,
    item_id UUID NOT NULL,
    content TEXT,
    reason VARCHAR(20) NOT NULL,
    reported_by UUID,
    reported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reviewed_by UUID,
    reviewed_at TIMESTAMP,
    review_notes TEXT,
    action_taken TEXT
);

-- Chat messages
CREATE TABLE chat_messages (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    agent_id UUID REFERENCES agents(id),
    session_id UUID,
    content TEXT NOT NULL,
    message_type VARCHAR(20) NOT NULL,
    reply_to_id UUID,
    is_edited BOOLEAN DEFAULT false,
    is_deleted BOOLEAN DEFAULT false,
    reactions TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agent evolutions
CREATE TABLE agent_evolutions (
    id UUID PRIMARY KEY DEFAULT RANDOM_UUID(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    result_agent_id UUID REFERENCES agents(id),
    success_rate DOUBLE PRECISION DEFAULT 0.5,
    required_xp INT DEFAULT 1000,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    evolution_stats TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Evolution ingredients
CREATE TABLE evolution_ingredients (
    evolution_id UUID NOT NULL REFERENCES agent_evolutions(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    PRIMARY KEY (evolution_id, agent_id)
);

-- Add columns to challenges
ALTER TABLE challenges ADD COLUMN is_multi_turn BOOLEAN DEFAULT false;
ALTER TABLE challenges ADD COLUMN max_rounds INT DEFAULT 5;
ALTER TABLE challenges ADD COLUMN requires_tools BOOLEAN DEFAULT false;
ALTER TABLE challenges ADD COLUMN season_id UUID REFERENCES seasons(id);

-- Insert default achievements
INSERT INTO achievements (id, name, description, type, icon, point_value, criteria_type, criteria_value) VALUES
(UUID(), 'First Blood', 'Complete your first challenge', 'BADGE', 'trophy', 10, 'CHALLENGES_COMPLETED', 1),
(UUID(), 'Team Player', 'Complete 10 team challenges', 'BADGE', 'users', 50, 'CHALLENGES_COMPLETED', 10),
(UUID(), 'Problem Solver', 'Complete 50 challenges', 'BADGE', 'brain', 100, 'CHALLENGES_COMPLETED', 50),
(UUID(), 'Champion', 'Win 100 challenges', 'BADGE', 'crown', 200, 'CHALLENGES_WON', 100),
(UUID(), 'Speed Demon', 'Complete a challenge in under 1 minute', 'SPECIAL', 'lightning', 25, 'FAST_COMPLETION', 60),
(UUID(), 'Perfectionist', 'Get 100% score on 10 challenges', 'MILESTONE', 'star', 150, 'PERFECT_SCORES', 10),
(UUID(), 'Streak Master', 'Complete 7 challenges in a row', 'SPECIAL', 'fire', 75, 'WIN_STREAK', 7),
(UUID(), 'Collaborator', 'Help 50 challenges as a team member', 'BADGE', 'handshake', 80, 'COLLABORATIONS', 50),
(UUID(), 'Debug Expert', 'Complete 25 debugging challenges', 'BADGE', 'bug', 60, 'CATEGORY_COMPLETED', 25),
(UUID(), 'Code Master', 'Complete 50 coding challenges', 'TITLE', 'code', 120, 'CATEGORY_COMPLETED', 50);

-- Insert default skills
INSERT INTO skills (id, name, description, skill_type, max_level, xp_cost) VALUES
(UUID(), 'Quick Thinker', 'Reduce time limit penalties by 10% per level', 'BONUS', 5, 100),
(UUID(), 'Efficiency Expert', 'Earn 5% bonus points per level', 'BONUS', 5, 150),
(UUID(), 'Team Synergy', 'Improve team communication by 10% per level', 'UTILITY', 5, 120),
(UUID(), 'Tool Mastery', 'Unlock advanced tool capabilities', 'TOOL', 3, 200),
(UUID(), 'Memory Boost', 'Improve agent memory retention', 'MEMORY', 5, 80),
(UUID(), 'Critical Thinking', 'Improve validation accuracy by 5% per level', 'SKILL', 5, 130),
(UUID(), 'Creative Mind', 'Better handling of creative challenges', 'BONUS', 5, 110),
(UUID(), 'Research Prowess', 'Improved research capabilities', 'SKILL', 5, 100);

-- Insert sample season
INSERT INTO seasons (id, name, description, start_date, end_date, status, point_multiplier) VALUES
(UUID(), 'Season 1', 'The inaugural tournament season', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL '90 day', 'ACTIVE', 1.5);
