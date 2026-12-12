# SkillSwap – Skill Exchange Platform

A Spring Boot 3 / Java 17 / MySQL web application starter with user registration, login, skill offers and requests, reciprocal skill matching, session requests, admin user listing, and scheduled email reminders.

## Requirements (local IntelliJ setup)
- JDK 17
- IntelliJ IDEA Community
- MySQL 8+
- Internet connection for Maven dependencies

## Run locally
1. Extract the ZIP and open the `SkillSwap` folder in IntelliJ.
2. Create the database:
   ```sql
   CREATE DATABASE skillswap_db;
   ```
3. Open `src/main/resources/application.properties`.
4. Set `spring.datasource.username` and `spring.datasource.password` to your local MySQL credentials.
5. Reload Maven, then run `src/main/java/com/skillswap/SkillSwapApplication.java`.
6. Open http://localhost:8080.

## Demo administrator
- Email: `admin@skillswap.local`
- Password: `Admin@123`

**Change this password and replace/remove the demo admin seed before public deployment.** Do not publish demo credentials.

## Email setup
Set `MAIL_USERNAME` and `MAIL_PASSWORD` environment variables, or configure the equivalent `spring.mail.*` properties locally. For Gmail, use a Google App Password with 2-Step Verification, not your regular account password. If mail credentials are blank, the application intentionally skips outgoing email.

The scheduled reminder checks accepted sessions around 24 hours before their start time. Confirmations can be extended in the booking workflow; SMTP delivery must be configured and tested in your environment.

## Docker
1. Copy `.env.example` to `.env` and change `DB_PASSWORD`.
2. Run `docker compose up --build`.
3. Open http://localhost:8080.

## Online deployment
The included Dockerfile can be deployed to a container host. Provision a managed MySQL database and set:
- `DB_URL` – JDBC URL for your managed database
- `DB_USERNAME`
- `DB_PASSWORD`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `APP_BASE_URL` – public HTTPS URL

Use a strong unique database password, HTTPS, backups and a persistent database. Do not commit `.env` or credentials. Set `spring.jpa.hibernate.ddl-auto` to `validate` and use a migration tool such as Flyway before production use.

## Current scope / important notes
- Standard user accounts can both offer and request skills; Admin is separate.
- Matching is reciprocal: each person offers a skill the other requests.
- Session request validation checks that the learner requests a skill the mentor offers.
- This starter is intended for a college project/demo. Before production deployment, add robust overlap checks, booking email confirmations, account recovery, profile privacy controls, admin account management, rate limiting, stronger validation, audit logging, and integration tests.
- The booking form accepts mentor user ID for this first version; a polished match-to-book flow can replace it.
