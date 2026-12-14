# Student API

A Java 17 and Spring Boot 4.2 REST API for the OUSL AWS DevSecOps lab. It stores student records in PostgreSQL and is designed to run as a non-root Docker container on EC2, with the database hosted in private RDS subnets.

## API

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/students` | List students |
| `GET` | `/api/students/{id}` | Fetch a student; returns 404 when missing |
| `POST` | `/api/students` | Create a student; returns 201 |
| `PUT` | `/api/students/{id}` | Replace a student's name, email, and course |
| `DELETE` | `/api/students/{id}` | Delete a student; returns 204 |
| `GET` | `/actuator/health` | Application and database health |

Student requests require a nonblank name and course and a valid, nonblank email address. For example:

```json
{"name":"Kasun","email":"kasun@ousl.lk","course":"Cloud Computing"}
```

## Configuration

The app reads its database settings from environment variables. No database password is stored in this repository.

| Variable | Purpose |
| --- | --- |
| `DB_HOST` | RDS PostgreSQL endpoint hostname |
| `DB_PORT` | PostgreSQL port; defaults to `5432` |
| `DB_NAME` | Database name, such as `studentdb` |
| `DB_USER` | Database username |
| `DB_PASSWORD` | Database password |

The JDBC connection requires TLS (`sslmode=require`). Configure the RDS PostgreSQL parameter group with `rds.force_ssl=1` as described in the lab.

## Build and run

Use Java 17 and Maven. With the database environment variables set, run:

```sh
mvn clean verify
mvn spring-boot:run
```

Build and inspect the container image:

```sh
docker build -t student-api:local .
docker run --rm --entrypoint whoami student-api:local
```

The second command should print `spring`. Run the application container with the DB variables set in its environment and publish port `8080`.

## GitHub Actions setup

The workflow at `.github/workflows/devsecops.yml` runs Maven verification, SonarCloud analysis and quality gate, a Trivy critical vulnerability scan, and pushes a commit-SHA-tagged image to ECR on pushes to `main`. Pull requests run the build and Trivy scan but do not access AWS or publish an image.

Add these repository secrets in GitHub:

- `SONAR_TOKEN`
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `AWS_REGION`

Add these repository variables:

- `SONAR_ORGANIZATION`
- `SONAR_PROJECT_KEY`

Create the private ECR repository named `student-api` in the selected region before enabling image publishing. The AWS identity used by Actions needs permission to authenticate and push to that repository. The EC2 instance needs an instance role with ECR pull access.

## Deployment notes

Place the EC2 application server in the public subnet with `App-SG`; allow inbound port `8080` as required for the lab demo. Place RDS in the private DB subnet group, disable public access, and allow port `5432` from `App-SG` only. Pass the RDS endpoint and database credentials to the container at runtime. Do not put live credentials in GitHub variables, source files, or image layers.
