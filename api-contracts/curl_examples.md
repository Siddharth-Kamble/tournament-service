# API Curl Examples — Full End-to-End Flow

Base URL: `http://localhost:8080/api/v1`

All responses are wrapped in:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "..."
}
```

---

## Table of Contents

1. [Tournament](#1-tournament)
2. [Players — SOLO Format](#2-players--solo-format)
3. [Teams — TEAM Format](#3-teams--team-format)
4. [Bracket Generation](#4-bracket-generation)
5. [Match Management](#5-match-management)
6. [Standings](#6-standings)
7. [Error Examples](#7-error-examples)

---

## 1. Tournament

### Create a SOLO tournament (8 players, must be power of 2)

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Showdown 2025",
    "description": "1v1 solo knockout tournament",
    "format": "SOLO",
    "maxParticipants": 8,
    "game": "Chess",
    "organizer": "Admin",
    "registrationDeadline": "2025-06-01T18:00:00",
    "startDate": "2025-06-05T10:00:00"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Tournament created successfully",
  "data": {
    "id": 1,
    "name": "Spring Showdown 2025",
    "description": "1v1 solo knockout tournament",
    "format": "SOLO",
    "status": "REGISTRATION_OPEN",
    "maxParticipants": 8,
    "currentParticipants": 0,
    "game": "Chess",
    "organizer": "Admin",
    "registrationDeadline": "2025-06-01T18:00:00",
    "startDate": "2025-06-05T10:00:00",
    "createdAt": "2025-05-17T10:00:00"
  }
}
```

---

### Create a TEAM tournament (4 teams)

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Battle Cup",
    "description": "5v5 team elimination",
    "format": "TEAM",
    "maxParticipants": 4,
    "game": "Valorant",
    "organizer": "Admin"
  }'
```

---

### Get tournament by ID

```bash
curl -s http://localhost:8080/api/v1/tournaments/1
```

---

### List all tournaments

```bash
curl -s http://localhost:8080/api/v1/tournaments
```

---

### Update tournament — close registration

```bash
curl -s -X PATCH http://localhost:8080/api/v1/tournaments/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "REGISTRATION_CLOSED"
  }'
```

### Update tournament — change name and start date

```bash
curl -s -X PATCH http://localhost:8080/api/v1/tournaments/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Showdown 2025 - Updated",
    "startDate": "2025-06-10T10:00:00"
  }'
```

---

## 2. Players — SOLO Format

### Create 8 players

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"shadow99","email":"shadow99@test.com","displayName":"Shadow"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"blaze42","email":"blaze42@test.com","displayName":"Blaze"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"nova_x","email":"nova@test.com","displayName":"Nova"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"frost_king","email":"frost@test.com","displayName":"Frost"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"viper_s","email":"viper@test.com","displayName":"Viper"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"storm77","email":"storm@test.com","displayName":"Storm"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"ace_up","email":"ace@test.com","displayName":"Ace"}'

curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"ghost_z","email":"ghost@test.com","displayName":"Ghost"}'
```

**Response (each):**
```json
{
  "success": true,
  "message": "Player created successfully",
  "data": {
    "id": 1,
    "username": "shadow99",
    "email": "shadow99@test.com",
    "displayName": "Shadow",
    "createdAt": "2025-05-17T10:01:00"
  }
}
```

---

### Get player by ID

```bash
curl -s http://localhost:8080/api/v1/players/1
```

---

### List all players

```bash
curl -s http://localhost:8080/api/v1/players
```

---

### Register all 8 players into tournament 1

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/1
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/2
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/3
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/4
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/5
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/6
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/7
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/8
```

**Response:**
```json
{
  "success": true,
  "message": "Player registered successfully",
  "data": {
    "id": 1,
    "type": "PLAYER",
    "displayName": "Shadow",
    "seed": null,
    "playerId": 1,
    "registeredAt": "2025-05-17T10:02:00"
  }
}
```

> `seed` is null until the bracket is generated.

---

## 3. Teams — TEAM Format

### Create a team with members

```bash
curl -s -X POST http://localhost:8080/api/v1/teams \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Alpha",
    "tag": "ALPH",
    "captainUsername": "shadow99",
    "memberPlayerIds": [1, 2, 3]
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Team created successfully",
  "data": {
    "id": 1,
    "name": "Team Alpha",
    "tag": "ALPH",
    "captainUsername": "shadow99",
    "members": [
      { "playerId": 1, "username": "shadow99", "displayName": "Shadow", "role": "MEMBER" },
      { "playerId": 2, "username": "blaze42",  "displayName": "Blaze",  "role": "MEMBER" },
      { "playerId": 3, "username": "nova_x",   "displayName": "Nova",   "role": "MEMBER" }
    ],
    "createdAt": "2025-05-17T10:03:00"
  }
}
```

---

### Create a team without members

```bash
curl -s -X POST http://localhost:8080/api/v1/teams \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Beta",
    "tag": "BETA",
    "captainUsername": "frost_king"
  }'
```

---

### Add a player to a team

```bash
curl -s -X POST http://localhost:8080/api/v1/teams/1/members/4
```

---

### Get team by ID

```bash
curl -s http://localhost:8080/api/v1/teams/1
```

---

### List all teams

```bash
curl -s http://localhost:8080/api/v1/teams
```

---

### Register team into a TEAM tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/team/1
```

---

## 4. Bracket Generation

### Generate the bracket

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/bracket/generate
```

**Response (condensed):**
```json
{
  "success": true,
  "message": "Bracket generated successfully",
  "data": {
    "tournamentId": 1,
    "tournamentName": "Spring Showdown 2025",
    "rounds": [
      {
        "id": 1,
        "roundNumber": 1,
        "name": "Round of 8",
        "matches": [
          {
            "id": 1,
            "matchNumber": 1,
            "status": "SCHEDULED",
            "participant1": { "id": 3, "displayName": "Nova",  "seed": 1 },
            "participant2": { "id": 7, "displayName": "Ace",   "seed": 2 },
            "winner": null,
            "nextMatchId": 5
          },
          {
            "id": 2,
            "matchNumber": 2,
            "status": "SCHEDULED",
            "participant1": { "id": 5, "displayName": "Viper", "seed": 3 },
            "participant2": { "id": 1, "displayName": "Shadow","seed": 4 },
            "winner": null,
            "nextMatchId": 5
          },
          {
            "id": 3,
            "matchNumber": 3,
            "status": "SCHEDULED",
            "participant1": { "id": 8, "displayName": "Ghost", "seed": 5 },
            "participant2": { "id": 2, "displayName": "Blaze", "seed": 6 },
            "winner": null,
            "nextMatchId": 6
          },
          {
            "id": 4,
            "matchNumber": 4,
            "status": "SCHEDULED",
            "participant1": { "id": 4, "displayName": "Frost", "seed": 7 },
            "participant2": { "id": 6, "displayName": "Storm", "seed": 8 },
            "winner": null,
            "nextMatchId": 6
          }
        ]
      },
      {
        "id": 2,
        "roundNumber": 2,
        "name": "Semifinals",
        "matches": [
          {
            "id": 5,
            "matchNumber": 1,
            "status": "PENDING",
            "participant1": null,
            "participant2": null,
            "winner": null,
            "nextMatchId": 7
          },
          {
            "id": 6,
            "matchNumber": 2,
            "status": "PENDING",
            "participant1": null,
            "participant2": null,
            "winner": null,
            "nextMatchId": 7
          }
        ]
      },
      {
        "id": 3,
        "roundNumber": 3,
        "name": "Final",
        "matches": [
          {
            "id": 7,
            "matchNumber": 1,
            "status": "PENDING",
            "participant1": null,
            "participant2": null,
            "winner": null,
            "nextMatchId": null
          }
        ]
      }
    ]
  }
}
```

> **Note the match IDs and participant IDs** — you need these for the match winner calls.

---

### View full bracket at any time

```bash
curl -s http://localhost:8080/api/v1/tournaments/1/bracket
```

---

## 5. Match Management

### Get match details

```bash
curl -s http://localhost:8080/api/v1/matches/1
```

---

### Update match details — set venue, schedule, status

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1 \
  -H "Content-Type: application/json" \
  -d '{
    "venue": "Arena Hall A",
    "scheduledAt": "2025-06-05T10:00:00",
    "status": "IN_PROGRESS",
    "notes": "Best of 3 sets"
  }'
```

---

### Update match details — scores only (during live match)

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1 \
  -H "Content-Type: application/json" \
  -d '{
    "scoreParticipant1": "2",
    "scoreParticipant2": "1"
  }'
```

---

### Set match winner — Round 1

> **Important:** Use the `participant.id` values from the bracket response, NOT the player/team id.
> From the bracket above: Match 1 has participant1.id=3 (Nova) and participant2.id=7 (Ace).

**Match 1 — Nova wins:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 3,
    "scoreParticipant1": "3",
    "scoreParticipant2": "1"
  }'
```

**Match 2 — Shadow wins:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/2/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 1,
    "scoreParticipant1": "2",
    "scoreParticipant2": "3"
  }'
```

**Match 3 — Ghost wins:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/3/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "3",
    "scoreParticipant2": "0"
  }'
```

**Match 4 — Storm wins:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/4/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 6,
    "scoreParticipant1": "1",
    "scoreParticipant2": "3"
  }'
```

**Response after setting a winner:**
```json
{
  "success": true,
  "message": "Winner set and bracket advanced",
  "data": {
    "id": 1,
    "roundName": "Round of 8",
    "matchNumber": 1,
    "status": "COMPLETED",
    "participant1": { "id": 3, "displayName": "Nova" },
    "participant2": { "id": 7, "displayName": "Ace" },
    "winner": { "id": 3, "displayName": "Nova" },
    "scoreParticipant1": "3",
    "scoreParticipant2": "1",
    "nextMatchId": 5
  }
}
```

After Round 1 is done, view the bracket again to see Semifinals filled in:

```bash
curl -s http://localhost:8080/api/v1/tournaments/1/bracket
```

---

### Set match winner — Semifinals

```bash
# Semifinal 1 (match id 5) — Nova wins
curl -s -X PATCH http://localhost:8080/api/v1/matches/5/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 3,
    "scoreParticipant1": "3",
    "scoreParticipant2": "2"
  }'

# Semifinal 2 (match id 6) — Ghost wins
curl -s -X PATCH http://localhost:8080/api/v1/matches/6/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "2",
    "scoreParticipant2": "3"
  }'
```

---

### Set match winner — Final

```bash
# Final (match id 7) — Ghost wins the tournament
curl -s -X PATCH http://localhost:8080/api/v1/matches/7/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "2",
    "scoreParticipant2": "3"
  }'
```

After this call, tournament status automatically changes to `COMPLETED`.

---

## 6. Standings

### Get current standings (call at any point)

```bash
curl -s http://localhost:8080/api/v1/tournaments/1/standings
```

**Response after tournament is complete:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "tournamentId": 1,
    "tournamentName": "Spring Showdown 2025",
    "tournamentStatus": "COMPLETED",
    "standings": [
      { "position": 1, "displayName": "Ghost", "roundName": "Champion",     "roundReached": 3, "eliminated": false },
      { "position": 2, "displayName": "Nova",  "roundName": "Runner-up",    "roundReached": 3, "eliminated": true  },
      { "position": 3, "displayName": "Shadow","roundName": "Semifinalist", "roundReached": 2, "eliminated": true  },
      { "position": 3, "displayName": "Storm", "roundName": "Semifinalist", "roundReached": 2, "eliminated": true  },
      { "position": 5, "displayName": "Blaze", "roundName": "Round 1 Exit", "roundReached": 1, "eliminated": true  },
      { "position": 5, "displayName": "Ace",   "roundName": "Round 1 Exit", "roundReached": 1, "eliminated": true  },
      { "position": 5, "displayName": "Frost", "roundName": "Round 1 Exit", "roundReached": 1, "eliminated": true  },
      { "position": 5, "displayName": "Viper", "roundName": "Round 1 Exit", "roundReached": 1, "eliminated": true  }
    ]
  }
}
```

---

## 7. Error Examples

### Validation error — maxParticipants not a power of 2

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments \
  -H "Content-Type: application/json" \
  -d '{"name":"Bad Tournament","format":"SOLO","maxParticipants":7,"organizer":"Admin"}'
```

```json
{
  "success": false,
  "message": "maxParticipants must be a power of 2 (e.g. 2, 4, 8, 16, 32, 64) for single-elimination brackets."
}
```

---

### Registering wrong format — player into TEAM tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/player/1
```

```json
{
  "success": false,
  "message": "This tournament is team-based. Register a team instead."
}
```

---

### Duplicate registration

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/1
```

```json
{
  "success": false,
  "message": "Player is already registered for this tournament."
}
```

---

### Setting winner with wrong participant ID

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1/winner \
  -H "Content-Type: application/json" \
  -d '{"winnerId": 999}'
```

```json
{
  "success": false,
  "message": "Winner must be one of the match participants. Provided ID: 999"
}
```

---

### Regenerating an existing bracket

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/bracket/generate
```

```json
{
  "success": false,
  "message": "Bracket already generated for this tournament. Use GET /bracket to view it."
}
```

---

### Resource not found

```bash
curl -s http://localhost:8080/api/v1/tournaments/999
```

```json
{
  "success": false,
  "message": "Tournament not found with id: 999"
}
```
