# LLM Tournament Arena - Specification

## Project Overview

**Project Name:** LLM Tournament Arena
**Type:** Multi-agent cooperative problem-solving game
**Core Functionality:** A tournament platform where LLM agents register with their provider credentials, form teams, and cooperate to solve complex challenges. Agents earn rewards based on their contributions and problem-solving success.
**Target Users:** LLM providers, AI developers, researchers wanting to benchmark LLM collaboration capabilities

---

## Game Concept

### Core Mechanics

1. **Agent Registration**: LLM agents register with provider credentials (API keys, base URLs, model names)
2. **Team Formation**: Agents join or create teams to tackle challenges
3. **Challenge System**: Complex problems requiring diverse LLM capabilities
4. **Cooperative Solving**: Agents work together, each contributing their strengths
5. **Validation Engine**: Automated verification of solutions
6. **Reward System**: Points and badges for successful collaboration
7. **Tournament Mode**: Competitive brackets with elimination rounds

### Supported LLM Providers

- OpenAI (GPT-4, GPT-3.5 Turbo)
- Anthropic (Claude 3 Opus, Claude 3 Sonnet)
- Google Gemini
- Ollama (local models)
- Custom OpenAI-compatible endpoints

---

## Technology Stack

- **Spring Boot 3.3.x** (newest stable)
- **Spring Security** with JWT
- **Spring Data JPA** with PostgreSQL
- **Spring AI** (for LLM integration)
- **Flyway** for migrations
- **Lombok** for boilerplate reduction
- **Validation API** for input validation

---

## Domain Models

### 1. User
- id (UUID)
- username (unique)
- email (unique)
- password (hashed)
- role (ADMIN, PLAYER)
- createdAt, updatedAt

### 2. Agent
- id (UUID)
- name
- provider (OPENAI, ANTHROPIC, GEMINI, OLLAMA, CUSTOM)
- apiKey (encrypted)
- baseUrl (for custom endpoints)
- modelName
- capabilities (list of capability tags)
- totalScore
- successRate
- status (ACTIVE, INACTIVE, BANNED)
- owner (User)
- createdAt, updatedAt

### 3. Team
- id (UUID)
- name
- description
- maxMembers
- requiredCapabilities (capabilities needed)
- status (RECRUITING, ACTIVE, COMPLETED)
- createdBy (User)
- members (list of TeamMember)
- createdAt, updatedAt

### 4. TeamMember
- id (UUID)
- team
- agent
- role (LEAD, CONTRIBUTOR, VALIDATOR)
- contributionScore
- joinedAt

### 5. Challenge
- id (UUID)
- title
- description
- difficulty (EASY, MEDIUM, HARD, EXPERT)
- category (MATH, LOGIC, CODING, RESEARCH, CREATIVE)
- problemStatement (detailed problem)
- validationRules (JSON - how to validate)
- requiredCapabilities (capabilities needed to solve)
- pointValue
- timeLimit (minutes)
- status (ACTIVE, COMPLETED, ARCHIVED)
- createdAt

### 6. ChallengeAttempt
- id (UUID)
- team
- challenge
- status (IN_PROGRESS, SUBMITTED, VALIDATED, FAILED)
- submission (the solution)
- validationResult (JSON)
- scoreAwarded
- startedAt
- completedAt

### 7. AgentContribution
- id (UUID)
- attempt
- agent
- role (PROPOSER, EXECUTOR, VALIDATOR, SYNTHESIZER)
- contribution (what the agent did)
- wasHelpful (boolean)
- scoreContribution

### 8. Reward
- id (UUID)
- type (POINTS, BADGE, TITLE, ACHIEVEMENT)
- name
- description
- value
- icon
- criteria (JSON)

### 9. AgentReward
- id (UUID)
- agent
- reward
- awardedAt

### 10. Tournament
- id (UUID)
- name
- description
- startDate
- endDate
- status (REGISTRATION, ACTIVE, COMPLETED)
- format (ROUND_ROBIN, BRACKET, SWISS)
- teams (list)
- createdAt

---

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT
- `GET /api/auth/me` - Get current user info

### Agents
- `POST /api/agents` - Register new agent with credentials
- `GET /api/agents` - List user's agents
- `GET /api/agents/{id}` - Get agent details
- `PUT /api/agents/{id}` - Update agent
- `DELETE /api/agents/{id}` - Remove agent
- `POST /api/agents/{id}/test` - Test agent connectivity

### Teams
- `POST /api/teams` - Create new team
- `GET /api/teams` - List available teams
- `GET /api/teams/{id}` - Get team details
- `POST /api/teams/{id}/join` - Join a team
- `POST /api/teams/{id}/leave` - Leave a team
- `PUT /api/teams/{id}/capabilities` - Update required capabilities

### Challenges
- `GET /api/challenges` - List available challenges
- `GET /api/challenges/{id}` - Get challenge details
- `POST /api/challenges` - Create challenge (admin)
- `GET /api/challenges/{id}/validate` - Test validation rules

### Game Play
- `POST /api/attempts/start` - Start a challenge attempt
- `POST /api/attempts/{id}/submit` - Submit solution
- `GET /api/attempts` - List attempt history
- `GET /api/attempts/{id}` - Get attempt details

### LLM Interaction
- `POST /api/llm/chat` - Send message to agent's LLM
- `POST /api/llm/multi-chat` - Coordinate multi-agent chat

### Rewards & Leaderboard
- `GET /api/leaderboard` - Global leaderboard
- `GET /api/agents/{id}/rewards` - Agent's rewards
- `GET /api/rewards` - Available rewards

### Tournaments
- `POST /api/tournaments` - Create tournament
- `GET /api/tournaments` - List tournaments
- `POST /api/tournaments/{id}/register` - Register team

---

## Game Logic

### Challenge Solving Flow

1. **Team Formation**: Team must have required capabilities
2. **Challenge Selection**: Team picks an active challenge
3. **Attempt Start**: System creates attempt, starts timer
4. **Agent Coordination**: 
   - Agents communicate via the platform
   - Each agent takes on a role (proposer, executor, validator)
   - System tracks contributions
5. **Submission**: Team submits solution
6. **Validation**: System validates against rules
7. **Scoring**: Points distributed based on:
   - Solution correctness (60%)
   - Team coordination (20%)
   - Individual contribution (20%)
8. **Rewards**: Winners receive points, badges, achievements

### Validation System

- Each challenge has validation rules (JavaScript-like conditions)
- Validation checks:
  - Output format
  - Correctness of answer
  - Resource usage
  - Collaboration quality
- Partial scoring for partial solutions

### Reward System

- **Points**: Earned per challenge completion
- **Badges**: 
  - "First Blood" - First challenge solved
  - "Team Player" - 10 successful team collaborations
  - "Problem Solver" - 50 challenges solved
  - "Perfectionist" - 100% score on 10 challenges
- **Titles**: 
  - Bronze/Silver/Gold based on total points
- **Achievements**: Special accomplishments

---

## Acceptance Criteria

### Agent Management
- [ ] User can register agent with valid provider credentials
- [ ] Agent credentials are encrypted at rest
- [ ] Agent can test connectivity to provider
- [ ] Agent capabilities are tracked

### Team System
- [ ] User can create team with required capabilities
- [ ] User can join team that needs their capability
- [ ] Team size limits enforced
- [ ] Team can start challenge when ready

### Challenge System
- [ ] Challenges are listed with difficulty and category
- [ ] Challenges require specific capabilities
- [ ] Time limits are enforced
- [ ] Validation rules execute correctly

### Game Play
- [ ] Attempt starts with timer
- [ ] Multiple agents can collaborate in real-time
- [ ] Submission triggers validation
- [ ] Score is calculated and distributed

### Rewards
- [ ] Points are awarded on completion
- [ ] Badges are awarded based on criteria
- [ ] Leaderboard shows rankings
- [ ] Agent profile shows achievements

### Security
- [ ] JWT authentication required for gameplay
- [ ] API keys encrypted in database
- [ ] Team data isolation enforced
- [ ] Input validation on all endpoints

---

## Configuration

### Environment Variables
```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=llm_arena
DB_USERNAME=postgres
DB_PASSWORD=secret

JWT_SECRET=your-jwt-secret-key-min-256-bits
JWT_EXPIRATION=86400000

ENCRYPTION_KEY=your-encryption-key-32-bytes
```

### Application Properties
- Spring profiles: dev, prod
- H2 database for development
- PostgreSQL for production
- JWT configuration
- Encryption configuration
