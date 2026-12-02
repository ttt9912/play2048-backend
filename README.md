# Play 2048

A 2048 game with an AI move suggestion. It consists of two parts:

- **Backend** (this repository): Spring Boot REST API that owns the game state and all rules.
- **Frontend**: Angular UI in a separate repository, https://github.com/ttt9912/play2048-ui.
  It renders the board and sends moves. Arrow keys control the game.

## Quick start with Docker

Run everything:

```bash
docker compose up -d
```

Open the app at http://localhost:4200.

Swagger UI is available at http://localhost:8080/swagger-ui.html.

## Assumptions and game rules

- The board is always 4×4.
- A new game starts with 2 to 8 tiles of value `2` in random cells.
- After every move that changes the board, one new tile spawns in a random empty cell.
  It is a `2` or a `4` with equal probability (unlike the original game, which mostly spawns `2`s).
- A move that doesn't change the board does nothing: no tile spawns, and the unchanged game is returned.
- Each tile merges at most once per move, e.g. `[2, 2, 2, 2]` moved left becomes `[4, 4, _, _]`.
- The game is won as soon as a tile reaches 2048, and it ends there (no "keep playing").
- The game is lost when there is no empty cell and no two equal neighbours horizontally or vertically.
- Win is checked before lose.
- Games are kept in memory and are lost when the backend restarts.
- No score, undo or new game button. Reloading the page starts a new game.

## API

The contract is defined in `src/main/resources/static/openapi.yaml`
(contract first: the Spring interfaces are generated from it).

| Method | Path                             | Description                                 |
|--------|----------------------------------|---------------------------------------------|
| `POST` | `/api/games`                     | Start a new game                            |
| `POST` | `/api/games/{gameId}/moves`      | Make a move (`LEFT`, `RIGHT`, `UP`, `DOWN`) |
| `GET`  | `/api/games/{gameId}/suggestion` | Get the AI's suggested move                 |

Errors are returned as `application/problem+json`: `400` invalid request,
`404` unknown game, `409` game is already over.

## AI suggestion

`GET /api/games/{gameId}/suggestion` returns the move the AI considers best.
It runs fully offline: no external AI service, no API keys or credentials.

The AI uses **expectimax search**. It tries every possible move, averages over every new tile
that could spawn afterwards, looks 2 moves ahead (3 when the board is nearly full),
and scores the resulting boards by how steadily rows and columns rise or fall,
how similar neighbouring tiles are, how many cells are empty, and the largest tile.

Following its suggestions reached 2048 in about 85% of 220 simulated games under these rules,
at a few milliseconds per suggestion.

## Run locally

### Start the backend

#### Prerequisites:

- Java 25 (JDK)

In the root directory of **this** repository, run:

```bash
./mvnw spring-boot:run
```

The backend starts on port 8080:

- Swagger UI: http://localhost:8080/swagger-ui.html
- API base path: http://localhost:8080/api

On Windows, use `mvnw.cmd spring-boot:run`.

### Start the frontend

#### Prerequisites:

- Node.js `^22.22.3`, `^24.15.0` or `>=26.0.0`
- npm `11.20.0` or newer

Check out the frontend repository and start it by running:

```bash
git clone https://github.com/ttt9912/play2048-ui.git
cd play2048-ui
npm install
npm start
```

Open the app at http://localhost:4200. The frontend forwards `/api` requests to the backend on port 8080.

## Build and test

```bash
./mvnw clean verify
```

## Build and run the Docker image locally

```bash
docker build -t play2048-backend .
docker run -p 8080:8080 play2048-backend
```
