# Habit Tracker

A simple Spring Boot web application for tracking daily habits and consecutive-day streaks.

## Features

- **Create & Delete Habits**: Add habits with a validated name and optional description, or delete habits (along with their completion history).
- **Daily Check-in**: Mark or unmark any number of habits as completed for today or browse other dates.
- **Streak Tracking**: Automatically calculates each habit's consecutive-day streak.
- **Simple Authentication**: Protected by Spring Security form login.

## Tech Stack

- Java 17
- Spring Boot 3.1.0 (Web, Thymeleaf, Validation, Data JPA, Security)
- H2 in-memory database
- Maven

## Getting Started

### Run the Application

```bash
cd habit-tracker
mvn spring-boot:run
```

Then open [http://localhost:8080](http://localhost:8080) in your browser and sign in with:

- **Username:** `user`
- **Password:** `password`

### Run Tests

```bash
cd habit-tracker
mvn test
```

## Project Structure

- `Habit`, `HabitCompletion` — JPA entities (`@OneToMany` / `@ManyToOne`, unique per habit and date)
- `HabitForm` — Form DTO with `@NotBlank` and `@Size` validation
- `HabitRepository`, `HabitCompletionRepository` — Spring Data JPA repositories
- `HabitService`, `DailyHabitView` — Business logic and streak calculation
- `HabitController` — Spring MVC endpoints (`/`, `/habits`, `/habits/{id}/toggle`, `/habits/{id}/delete`)
- `SecurityConfig` — Form-based login with an in-memory user
- `src/main/resources/templates/index.html` — Thymeleaf UI

## Endpoints

| Method | Path | Parameters | When It's Called |
| --- | --- | --- | --- |
| `GET` | `/` | `date` (optional, `YYYY-MM-DD`, defaults to today) | When opening the app, logging in, or clicking **Previous** / **Next** / **Today** to view habits and streaks for a date. |
| `POST` | `/habits` | `HabitForm` (`name`, `description`), `date` (optional) | When submitting the **Add a Habit** form. Validates input and either re-renders `index.html` with errors or saves the habit and redirects to `/?date=...`. |
| `POST` | `/habits/{id}/toggle` | `id` (path), `date` (optional) | When clicking **Check** / **Completed** on a habit row to mark or unmark it for that date, then redirects to `/?date=...`. |
| `POST` | `/habits/{id}/delete` | `id` (path), `date` (optional) | When clicking **Delete** on a habit row to remove the habit and its completion history, then redirects to `/?date=...`. |
| `GET` / `POST` | `/login` | `username`, `password` | Handled by Spring Security when an unauthenticated user visits any route or submits the login form. |
| `POST` | `/logout` | — | Handled by Spring Security when clicking **Log out** in the header. |
