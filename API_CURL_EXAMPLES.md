# API curl Examples — Gamehok Tournament Service

Base URL: `http://localhost:8080/api/v1`

Make sure the app is running before you start. Install `jq` for readable JSON output (`brew install jq` on Mac, `apt install jq` on Ubuntu).

---

## Full Flow — 8-Player SOLO Tournament

Run these commands in order from top to bottom.

---

### 1. Create Tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Showdown 2025",
    "description": "1v1 knockout tournament",
    "format": "SOLO",
    "maxParticipants": 8,
    "game": "Chess",
    "organizer": "Admin",
    "registrationDeadline": "2025-06-01T18:00:00",
    "startDate": "2025-06-05T10:00:00"
  }' | jq .
```

**Response:**
```json
{
  "success": true,
  "message": "Tournament created successfully",
  "data": {
    "id": 1,
    "name": "Spring Showdown 2025",
    "format": "SOLO",
    "status": "REGISTRATION_OPEN",
    "maxParticipants": 8,
    "currentParticipants": 0
  }
}
```

> Note the `id` value. Use it as `{tournament_id}` in every request below.

---

### 2. Create 8 Players

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"shadow99","email":"shadow@test.com","displayName":"Shadow"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"blaze22","email":"blaze@test.com","displayName":"Blaze"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"nova33","email":"nova@test.com","displayName":"Nova"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"frost44","email":"frost@test.com","displayName":"Frost"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"viper55","email":"viper@test.com","displayName":"Viper"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"storm66","email":"storm@test.com","displayName":"Storm"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"ace77","email":"ace@test.com","displayName":"Ace"}' | jq .id
```

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"ghost88","email":"ghost@test.com","displayName":"Ghost"}' | jq .id
```

Each response prints the player `id`. On a fresh database they will be 1 through 8.

---

### 3. List All Players (verify)

```bash
curl -s http://localhost:8080/api/v1/players | jq .
```

---

### 4. Register All 8 Players into the Tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/1 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/2 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/3 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/4 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/5 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/6 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/7 | jq .message
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/register/player/8 | jq .message
```

Each prints `"Player registered successfully"`.

---

### 5. Check Tournament (see currentParticipants = 8)

```bash
curl -s http://localhost:8080/api/v1/tournaments/1 | jq .data
```

---

### 6. Generate the Bracket

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/1/bracket/generate | jq .
```

**What this does:**
- Randomly seeds all 8 players
- Creates Round of 8 (4 matches), Semifinals (2 matches), Final (1 match) — 7 matches total
- Fills Round 1 matches with actual players
- Semifinals and Final start with `null` participants — they fill in as winners advance

**Response (shortened):**
```json
{
  "success": true,
  "message": "Bracket generated successfully",
  "data": {
    "tournamentId": 1,
    "rounds": [
      {
        "roundNumber": 1,
        "name": "Round of 8",
        "matches": [
          {
            "id": 1,
            "matchNumber": 1,
            "status": "SCHEDULED",
            "participant1": { "id": 3, "displayName": "Nova" },
            "participant2": { "id": 7, "displayName": "Ace" },
            "winner": null,
            "nextMatchId": 5
          },
          { "id": 2, ... },
          { "id": 3, ... },
          { "id": 4, ... }
        ]
      },
      {
        "roundNumber": 2,
        "name": "Semifinals",
        "matches": [
          { "id": 5, "status": "PENDING", "participant1": null, "participant2": null },
          { "id": 6, "status": "PENDING", "participant1": null, "participant2": null }
        ]
      },
      {
        "roundNumber": 3,
        "name": "Final",
        "matches": [
          { "id": 7, "status": "PENDING", "participant1": null, "participant2": null }
        ]
      }
    ]
  }
}
```

> **Important:** Note down the `id` and `participant1.id` / `participant2.id` for each Round 1 match. You need those IDs to set winners. Seeding is random so the matchups will differ each time.

---

### 7. View Full Bracket

```bash
curl -s http://localhost:8080/api/v1/tournaments/1/bracket | jq .
```

---

### 8. Get a Specific Match

```bash
curl -s http://localhost:8080/api/v1/matches/1 | jq .
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "roundNumber": 1,
    "roundName": "Round of 8",
    "matchNumber": 1,
    "status": "SCHEDULED",
    "participant1": { "id": 3, "displayName": "Nova", "seed": 1 },
    "participant2": { "id": 7, "displayName": "Ace",  "seed": 2 },
    "winner": null,
    "venue": null,
    "nextMatchId": 5
  }
}
```

---

### 9. Update Match Details (Organizer)

Set venue, schedule, and status before the match starts:

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1 \
  -H "Content-Type: application/json" \
  -d '{
    "venue": "Arena Hall A",
    "scheduledAt": "2025-06-05T10:00:00",
    "status": "IN_PROGRESS",
    "notes": "Best of 3"
  }' | jq .
```

All fields are optional. Send only what you want to update.

---

### 10. Set Round 1 Winners

Replace the `winnerId` values with the actual participant IDs returned in your bracket.

**Match 1:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/1/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 3,
    "scoreParticipant1": "3",
    "scoreParticipant2": "1"
  }' | jq .
```

**Match 2:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/2/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 2,
    "scoreParticipant1": "2",
    "scoreParticipant2": "3"
  }' | jq .
```

**Match 3:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/3/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 5,
    "scoreParticipant1": "3",
    "scoreParticipant2": "0"
  }' | jq .
```

**Match 4:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/4/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "1",
    "scoreParticipant2": "3"
  }' | jq .
```

After each winner is set, that player automatically fills into the next match. Verify:

```bash
curl -s http://localhost:8080/api/v1/matches/5 | jq .data.participant1,.data.participant2
```

---

### 11. Set Semifinal Winners

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/5/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 3,
    "scoreParticipant1": "3",
    "scoreParticipant2": "2"
  }' | jq .
```

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/6/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "1",
    "scoreParticipant2": "3"
  }' | jq .
```

---

### 12. Set the Final Winner

```bash
curl -s -X PATCH http://localhost:8080/api/v1/matches/7/winner \
  -H "Content-Type: application/json" \
  -d '{
    "winnerId": 8,
    "scoreParticipant1": "2",
    "scoreParticipant2": "3"
  }' | jq .
```

Tournament status automatically becomes `COMPLETED` after this.

---

### 13. Get Final Standings

```bash
curl -s http://localhost:8080/api/v1/tournaments/1/standings | jq .
```

**Response:**
```json
{
  "success": true,
  "data": {
    "tournamentId": 1,
    "tournamentName": "Spring Showdown 2025",
    "tournamentStatus": "COMPLETED",
    "standings": [
      { "position": 1, "displayName": "Ghost", "roundName": "Champion",     "eliminated": false },
      { "position": 2, "displayName": "Nova",  "roundName": "Runner-up",    "eliminated": true  },
      { "position": 3, "displayName": "Blaze", "roundName": "Semifinalist", "eliminated": true  },
      { "position": 3, "displayName": "Viper", "roundName": "Semifinalist", "eliminated": true  }
    ]
  }
}
```

---

## TEAM Tournament Flow

### 1. Create a TEAM format tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Battle Cup",
    "format": "TEAM",
    "maxParticipants": 4,
    "game": "Valorant",
    "organizer": "Admin"
  }' | jq .
```

### 2. Create players (same as before)

```bash
curl -s -X POST http://localhost:8080/api/v1/players \
  -H "Content-Type: application/json" \
  -d '{"username":"player1","email":"p1@test.com","displayName":"P1"}' | jq .id
```

### 3. Create teams

```bash
curl -s -X POST http://localhost:8080/api/v1/teams \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Alpha",
    "tag": "ALPH",
    "captainUsername": "player1",
    "memberPlayerIds": [1, 2, 3]
  }' | jq .
```

### 4. Add more members to a team (optional)

```bash
curl -s -X POST http://localhost:8080/api/v1/teams/1/members/4 | jq .
```

### 5. Get team with members

```bash
curl -s http://localhost:8080/api/v1/teams/1 | jq .
```

### 6. Register teams into the tournament

```bash
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/team/1 | jq .
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/team/2 | jq .
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/team/3 | jq .
curl -s -X POST http://localhost:8080/api/v1/tournaments/2/register/team/4 | jq .
```

### 7. Generate bracket and run matches

Same commands as the SOLO flow from step 6 onwards. Teams appear as participants instead of individual players.

---

## Other Useful Calls

**List all tournaments:**
```bash
curl -s http://localhost:8080/api/v1/tournaments | jq .
```

**Update tournament status manually:**
```bash
curl -s -X PATCH http://localhost:8080/api/v1/tournaments/1 \
  -H "Content-Type: application/json" \
  -d '{"status": "REGISTRATION_CLOSED"}' | jq .
```

**Get all teams:**
```bash
curl -s http://localhost:8080/api/v1/teams | jq .
```

**Get player by ID:**
```bash
curl -s http://localhost:8080/api/v1/players/1 | jq .
```

---

## Common Error Responses

**Tournament not found:**
```json
{ "success": false, "message": "Tournament not found with id: 9999" }
```

**maxParticipants is not power of 2:**
```json
{ "success": false, "message": "maxParticipants must be a power of 2 (e.g. 2, 4, 8, 16, 32, 64) for single-elimination brackets." }
```

**Player already registered:**
```json
{ "success": false, "message": "Player is already registered for this tournament." }
```

**Tournament registration closed:**
```json
{ "success": false, "message": "Tournament registration is not open. Current status: REGISTRATION_CLOSED" }
```

**Wrong winner ID:**
```json
{ "success": false, "message": "Winner must be one of the match participants. Provided ID: 99" }
```

**Match already completed:**
```json
{ "success": false, "message": "Match winner is already set." }
```

**Bracket already generated:**
```json
{ "success": false, "message": "Bracket already generated for this tournament. Use GET /bracket to view it." }
```
