# ZenFocus

ZenFocus is a small web app that puts a focus timer and a to-do list on the same page. You work for 25 minutes, take a 5-minute break, and tick off tasks as you go.

I built it on my own with Java and Spring Boot, using agentic coding tools along the way.

## What it does

- Runs a 25/5-minute focus timer that keeps its place when you change pages
- Lets you add, complete, abandon, reopen and delete tasks
- Shows your task activity on a monthly calendar and a yearly heatmap
- Ranks users on a leaderboard
- Sends a verification code by email when someone signs up, and stores passwords hashed with BCrypt

## Built with

Java 17, Spring Boot 4, Spring Data JPA, Spring Security, Thymeleaf, Tailwind CSS (from its CDN), JavaScript and MySQL.

## Running it

You need JDK 17 or newer, a MySQL server, and a Gmail account with an [app password](https://myaccount.google.com/apppasswords) for sending the verification codes.

Create the database first:

```sql
CREATE DATABASE appdev;
```

Then set your own details and start the app (PowerShell):

```powershell
$env:DB_PASSWORD = "your MySQL password"
$env:MAIL_USERNAME = "you@gmail.com"
$env:MAIL_PASSWORD = "your app password"
.\mvnw.cmd spring-boot:run
```

It connects to MySQL as `root` on `localhost:3306` unless you set `DB_USERNAME` or `DB_URL`. Once it's up, open http://localhost:8080/user/login.

Keep those values out of the code. They belong in environment variables, not in `application.properties`.
