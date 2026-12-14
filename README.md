# 3D TicTacToe

A 4x4x4 tic-tac-toe game played in the browser against a minimax AI. The board is rendered in 3D
with Babylon.js; the backend is a Spring Boot application.

Get four in a row in any direction — rows, columns, pillars, diagonals across a face, or the four
long diagonals through the cube (76 lines in total). You are red (X), the computer is blue (O).
"New Easy Game" uses a weaker search that makes mistakes; "New Hard Game" uses the stronger one.

## Requirements

- Java 21+
- Docker (optional, for the container image and the MariaDB setup)

Maven does not need to be installed: use the bundled wrapper (`./mvnw`, or `mvnw.cmd` on Windows).

## Run locally (in-memory database)

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080>, create an account and play. The default profile uses an in-memory
H2 database, so accounts and saved games are lost when the app stops.

## Run with MariaDB

The `mariadb` profile switches the app to MariaDB. Connection settings come from environment
variables (defaults in brackets):

| Variable      | Default                                  |
|---------------|------------------------------------------|
| `DB_URL`      | `jdbc:mariadb://localhost:3306/tictactoe` |
| `DB_USERNAME` | `tictactoe`                               |
| `DB_PASSWORD` | `tictactoe`                               |

```bash
SPRING_PROFILES_ACTIVE=mariadb ./mvnw spring-boot:run
```

The schema is created and upgraded by Flyway (`src/main/resources/db/migration`) for both
databases.

## Docker

Run the app and MariaDB together:

```bash
docker compose up --build
```

Or build and run only the app image (in-memory database):

```bash
docker build -t 3dtictactoe .
docker run --rm -p 8080:8080 3dtictactoe
```

The health endpoint is at <http://localhost:8080/actuator/health>.

## Tests

```bash
./mvnw verify
```

The suite uses JUnit 5. `MariaDbIntegrationTest` starts a real MariaDB with Testcontainers and is
skipped automatically when Docker isn't available.

## Project layout

| Path                                   | What it holds                                      |
|----------------------------------------|----------------------------------------------------|
| `tictactoe.game`                       | Game rules: `Game`, `Human`, `Computer`            |
| `tictactoe.game.model`                 | Board model: `Cube`, `Box`, `Point3D`              |
| `tictactoe.game.ai`                    | Minimax strategies (`MinMaxAB`, `MinMaxWeak`)      |
| `tictactoe.game.web`                   | Controllers, security, persistence                 |
| `src/main/resources/templates`         | Thymeleaf pages (login, registration, game)        |
| `src/main/resources/static/resources`  | Babylon.js, the 3D client (`game.js`) and CSS      |
