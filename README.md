# Laboratory Work 11 — Dockerizing and Deploying a Kotlin Backend

Complete task API with JWT authentication and PostgreSQL persistence, packaged with Docker and a GitHub Actions CI/CD pipeline.

## Stack
Ktor 2.3.7 · Kotlin 1.9.22 · Exposed 0.50.1 · PostgreSQL 16 · HikariCP · JWT (java-jwt + jbcrypt) · Gradle 8.5 wrapper

## Run with Docker Compose
```bash
docker compose up --build -d
```
The app container connects to the `db` service over the internal Docker network (`jdbc:postgresql://db:5432/taskmanager`).

Test login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"alice123"}'
```

## Docker
- Multi-stage `Dockerfile` builds a fat JAR with Gradle and runs it on Temurin 17 JRE
- `docker-compose.yml` starts `app` + `db` (PostgreSQL 16 with healthcheck and persistent volume)

## CI/CD
`.github/workflows/ci.yml` runs on every push/PR to `main`:
1. spins up a PostgreSQL 16 service container
2. sets up JDK 17 and Gradle
3. runs unit tests (`./gradlew test`)
4. builds the fat JAR (`./gradlew build -x test`)
5. builds the Docker image
6. uploads test results artifact

## Tests
```bash
./gradlew test
```
7 unit tests in `TaskServiceTest`.

## Deployment
Local Docker Compose verification and the GitHub Actions run are captured in `screenshots/`.
Railway deployment is pending (requires the account owner's login); see `notes.txt`.
