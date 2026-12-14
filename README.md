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

## Sign in with Google

Besides username/password accounts, players can sign in with their Google account. It is off by
default and switched on by the `google` profile.

1. In the [Google Cloud console](https://console.cloud.google.com/apis/credentials), create an
   **OAuth client ID** of type **Web application** (set up the OAuth consent screen first if
   asked).
2. Add this **Authorized redirect URI**: `http://localhost:8080/login/oauth2/code/google`
   (for a deployed app, use its own address instead of `http://localhost:8080`).
3. Give the app the client's ID and secret, either as environment variables (below) or in a
   local file `config/application-google.properties` in the project folder, which Spring Boot
   loads automatically and git ignores:

```properties
spring.security.oauth2.client.registration.google.client-id=...apps.googleusercontent.com
spring.security.oauth2.client.registration.google.client-secret=...
```

   Never commit the secret: this repository is public.

4. Start the app:

```bash
export GOOGLE_CLIENT_ID=...apps.googleusercontent.com
export GOOGLE_CLIENT_SECRET=...
SPRING_PROFILES_ACTIVE=google ./mvnw spring-boot:run            # H2
SPRING_PROFILES_ACTIVE=mariadb,google ./mvnw spring-boot:run    # MariaDB
```

The login page then shows **Sign in with Google**. The first Google sign-in creates an account
with a username taken from the email address (for example `milen.savov`, or `milen.savov2` if
that is taken). Google accounts are matched by their Google id, never by email, so a Google
sign-in can't take over an existing username/password account. Google-only accounts have no
password and can't use the username/password form.

## Docker

Run the app and MariaDB together:

```bash
docker compose up --build
```

To include Google sign-in, set the variables first:

```bash
APP_PROFILES=mariadb,google GOOGLE_CLIENT_ID=... GOOGLE_CLIENT_SECRET=... docker compose up --build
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
