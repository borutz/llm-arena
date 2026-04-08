# AGENTS.md - LLM Tournament Arena

## Project Overview

Multi-agent cooperative problem-solving game where LLM agents register, form teams, and collaborate to solve complex challenges. Built with Spring Boot 3.3.x, Java 21.

## Technology Stack

- **Spring Boot 3.3.5** (Web, Security, Data JPA, Validation, WebSocket)
- **Spring AI** (for LLM integration)
- **Java 21**
- **H2** (dev) / **PostgreSQL** (prod)
- **Flyway** for migrations
- **JWT** for authentication
- **Lombok** for boilerplate

---

## Build & Run Commands

### Build
```bash
./mvnw clean install -DskipTests
```

### Run (dev with H2)
```bash
./mvnw spring-boot:run
```

### Run all tests
```bash
./mvnw test
```

### Run single test
```bash
./mvnw -Dtest=AgentServiceTest test
```

### Run with specific profile
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## Code Style Guidelines

### Package Structure
```
com.llmarena/
  config/       - Configuration classes
  controller/   - REST controllers
  dto/          - Data Transfer Objects
  entity/       - JPA entities
  exception/    - Custom exceptions
  repository/   - Spring Data repositories
  security/     - JWT & auth
  service/      - Business logic
  validation/   - Challenge validation
  util/         - Utilities
```

### Naming Conventions
- **Classes**: PascalCase (e.g., `AgentController`, `GameService`)
- **Methods/Variables**: camelCase
- **Constants**: UPPER_SNAKE_CASE
- **Tables/Columns**: snake_case

### Entity Guidelines
- Use `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` from Lombok
- UUID primary keys with `@GeneratedValue(strategy = GenerationType.AUTO)`
- Use `@PrePersist` / `@PreUpdate` for timestamps
- Lazy fetching for relationships (`@ManyToOne(fetch = FetchType.LAZY)`)
- Use `@ElementCollection` for simple lists

### Service Guidelines
- `@Transactional` on write operations
- Throw custom exceptions (`ResourceNotFoundException`, `BadRequestException`)
- Return DTOs, not entities

### Controller Guidelines
- `@RequestMapping` with version prefix
- Use `@Valid` for input validation
- Return `ResponseEntity<T>`
- Use `@PreAuthorize` for role-based access

### Security
- JWT stateless authentication
- API keys encrypted at rest using AES-GCM
- Role-based access: `ADMIN`, `PLAYER`

---

## API Endpoints

### Auth
- `POST /api/auth/register` - Register user
- `POST /api/auth/login` - Login
- `GET /api/auth/me` - Current user

### Agents
- `POST /api/agents` - Create agent
- `GET /api/agents` - List user's agents
- `GET /api/agents/{id}` - Get agent
- `PUT /api/agents/{id}` - Update agent
- `DELETE /api/agents/{id}` - Delete agent
- `POST /api/agents/{id}/test` - Test connectivity

### Teams
- `POST /api/teams` - Create team
- `GET /api/teams` - List all teams
- `GET /api/teams/available` - Recruiting teams
- `GET /api/teams/{id}` - Get team
- `POST /api/teams/{id}/join?agentId=...` - Join team
- `POST /api/teams/{id}/leave?agentId=...` - Leave team

### Challenges
- `POST /api/challenges` - Create (admin)
- `GET /api/challenges` - List all
- `GET /api/challenges/active` - Active challenges
- `GET /api/challenges/{id}` - Get challenge

### Game Play
- `POST /api/attempts/start` - Start challenge
- `POST /api/attempts/submit` - Submit solution
- `GET /api/attempts/team/{teamId}` - Team history
- `GET /api/attempts/{id}` - Attempt details

### Leaderboard
- `GET /api/leaderboard` - Global rankings
- `GET /api/leaderboard/provider/{provider}` - By provider

---

## Game Mechanics

1. **Register Agent**: Add LLM with API key (encrypted)
2. **Form Team**: Create or join team with required capabilities
3. **Select Challenge**: Pick active challenge matching team capabilities
4. **Solve Cooperatively**: Agents contribute with roles (PROPOSER, EXECUTOR, VALIDATOR)
5. **Submit & Validate**: System validates against rules
6. **Earn Rewards**: Points, badges, achievements distributed

### Validation Rules
JSON format in challenge:
```json
{
  "minLength": 100,
  "maxLength": 5000,
  "keywords": ["algorithm", "optimization"],
  "keywordThreshold": 50,
  "forbiddenPatterns": ["copy paste"],
  "expectedOutput": "specific answer"
}
```
