# Gym management app

Final project (TFG) of the *Grado Superior en Desarrollo de Aplicaciones Multiplataforma* (DAM), the Spanish higher vocational degree in cross-platform application development, by Diego Iglesias Fernandez ([diglesiasfer](https://github.com/diglesiasfer)) and Pablo ([3p1s2m](https://github.com/3p1s2m)).

A Flutter app and a Spring Boot server to run a gym. Clients log workouts, meals and sleep; trainers follow their own clients; reception manages members and classes; the owner sees the figures. The interface is in Spanish.

<!-- Add screenshots with invented data here -->

## What it does

| Role | Features |
|---|---|
| Client | Routines and workout log, muscle heat map, measurements, achievements, food diary, sleep, group classes, chat with the trainer |
| Trainer | List of their clients, progress, routines they assign, weekly volume targets, chat |
| Reception | Members, payment status, trainers, group classes |
| Owner | Dashboard, staff and member accounts, achievements |

AI is used in two places: Gemini scores a physique photo, and a model on OpenRouter estimates the nutrients of a food.

**Stack:** Flutter · Java 21 · Spring Boot 3.4 · Spring Security with JWT · WebSocket · JPA · MariaDB

## Security review

The first version worked but trusted the app too much. This version fixes what a later review found:

| Before | Now |
|---|---|
| Anyone could list all users with their password hashes, or create an administrator, without logging in | Those routes need the owner's account, and hashes never leave the server |
| The server did not check roles | Each group of routes requires its role (`SecurityConfig`) |
| A trainer could open any client by changing the number in the URL | Only their own clients (`AccesoService`) |
| Food diary and sleep were open, and the food diary of every user was saved under user 1 | The user comes from the token |
| In the chat, the sender was a number sent by the app | The sender comes from the authenticated connection, and only a client and their trainer can talk |
| API keys and the token signing key were in the code | They come from the environment, and the app no longer calls OpenRouter directly |
| Tokens lasted 10 years | 7 days, configurable |
| Uploads kept the original file name and accepted any type | Random names, image extensions only, and physique photos are not served |

## Run it

You need Java 21, Maven, MariaDB with a database called `gym_tfg_db`, and Flutter.

```bash
cd backend
cp .env.example .env    # fill in JWT_SECRET, ADMIN_EMAIL and ADMIN_PASSWORD
mvn spring-boot:run
```

The first start creates the owner's account. To load the exercise catalogue, send `POST /api/ejercicios/sincronizar` with that account's token (Swagger is at `/swagger-ui/index.html`).

```bash
cd app
flutter run    # Android emulator; for a real phone add --dart-define=SERVIDOR=<your PC's IP>:8080
```

The Gemini and OpenRouter keys are optional: without them only those two features are unavailable.

## Tests

```bash
cd backend
mvn test
```

15 tests start the server with an in-memory database and check who can do what, including the chat.

## Known limitations

- No limit on login attempts, and a token cannot be revoked before it expires.
- The app talks to the server over HTTP, which is only suitable for local development.
- Swagger is public.
- The app has no tests of its own yet.
