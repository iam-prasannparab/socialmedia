# MiniConnect

A minimal three-tier social media application built with Spring Boot 3.2.5 and Thymeleaf.

## Features

- Register, login and logout (Spring Security 6, BCrypt, CSRF enabled)
- Feed showing the latest 50 posts
- Create posts (max 500 chars)
- Post detail page with comments (max 300 chars)
- Like / unlike posts
- User profiles with their posts

## Architecture

Three tiers separated by package:

- Presentation: `com.devopslab.socialmedia.web` + Thymeleaf templates
- Business: `com.devopslab.socialmedia.service`
- Data: `com.devopslab.socialmedia.repository` + `com.devopslab.socialmedia.model`

## Tech stack

- Java 17
- Spring Boot 3.2.5 (Web, Thymeleaf, Data JPA, Security, Validation)
- H2 (dev) / MySQL (prod)
- Maven, packaged as `socialmedia.war` for Tomcat 10.1

## Run locally

```bash
mvn spring-boot:run
```

Open http://localhost:8080 and log in with:

- Username: `alice`
- Password: `password123`

Other seeded users: `bob`, `carol` (same password).

## Build

```bash
mvn clean package
```

Produces `target/socialmedia.war`.

Run the WAR directly:

```bash
java -jar target/socialmedia.war
```

Deploy to an external Tomcat 10.1 by copying the WAR to its `webapps` directory.

## Profiles

- `dev` (default): in-memory H2, seeded demo data
- `prod`: MySQL via environment variables

```bash
DB_HOST=localhost DB_PORT=3306 DB_NAME=miniconnect \
DB_USER=miniconnect DB_PASS=changeme \
java -jar target/socialmedia.war --spring.profiles.active=prod
```
