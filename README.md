# Health Reservation System

A medical appointment booking app with a Java 17 and Spring Boot API, role-based access, PostgreSQL, Liquibase and a React frontend.

Patients can request in-person visits or teleconsultations, view their appointments and ask to cancel a visit. Reception staff can assign appointments to doctors. Administrators manage user approvals.

[Architecture](docs/ARCHITECTURE.md) · [API reference](docs/api_endpoints.md) · [Database diagram](docs/db_schema_diagram.png.png)

## 🚀 Tech Stack

**Backend**
* Java 17
* Spring Boot 3
* Spring Security + JWT authentication
* PostgreSQL
* Liquibase (DB migrations)
* Docker Compose – backend & database

**Frontend**
* React 18 (Vite)
* React Router v6+
* Context API (auth state)
* Axios (API layer with token handling)
* Bootstrap + custom CSS
* Role-based routing (PrivateRoute)

**Dev & Tools**
* Maven
* Docker & Docker Compose
* GitHub Actions (CI)
* Postman (testing)
---
## 🩺 Features

* User registration with account status (PENDING → ACTIVE)
* Role-based access: PATIENT, DOCTOR, RECEPTIONIST, ADMIN
* JWT-based login and authorization
* Appointment requests, assignment and cancellation
* Prescription creation and retrieval
* Vaccination records
* Admin user management (view, approve, delete users)
* Swagger UI documentation at `/swagger-ui/index.html`
* Fullstack Docker support (backend + frontend + PostgreSQL via Docker Compose)
* GitHub Actions CI/CD for backend and frontend
---
## 📁 Project Structure (selected files)
```
health-reservation-system/
├── backend/ # Spring Boot backend
│   ├── Dockerfile
│   ├── .env (not committed)
│   ├── src/
│   │ ├── main/
│   │ │ ├── java/com/justynagajdek/healthreservationsystem/
│   │ │ │  ├── config/
│   │ │ │  ├── controller/
│   │ │ │  ├── dto/
│   │ │ │  ├── entity/
│   │ │ │  ├── enums/
│   │ │ │  ├── jwt/
│   │ │ │  ├── mapper/
│   │ │ │  ├── payload/
│   │ │ │  ├── repository/
│   │ │ │  └── service/
│   │ │ └── resources/ # application.yml, Liquibase changelogs
│   │ └── test/ # Unit and integration tests
│   ├── pom.xml
│   └── mvnw, mvnw.cmd # Maven wrapper
│
├── frontend/ # React frontend
│ ├── Dockerfile
│ ├── .dockerignore
│ ├── nginx.conf
│ ├── public/
│ └── src/
│      ├── pages/
│      │    ├── HomePage/
│      │    ├── LoginPage/
│      │    ├── RegisterPage/
│      │    └── DashboardPage/
│      ├── components/
│      │    └── PrivateRoute.jsx
│      ├── context/
│      │    └── AuthContext.jsx
│      ├── hooks/
│      │    └── useAuth.js
│      ├── services/
│      │    └── api.js, auth.service.js
│      └── main.jsx, App.jsx
│
├── .github/
│   └── workflows/
│       ├── backend-ci.yml
│       └── frontend-ci.yml
│ 
├── docs/ # Technical documentation
│ ├── ARCHITECTURE.md
│ ├── api_endpoints.md
│ ├── database-schema.md
│ └── db_schema_diagram.png.png
│ 
├── docker-compose.yml          # Multi-service deployment
└── README.md
```
---
## 🧪 Run Locally

**Prerequisites**
* Java 17+
* Node.js (for frontend)
* PostgreSQL (or Docker)
*  Docker & Docker Compose

### Docker Compose

Create a local `backend/.env` file before starting the stack. Replace the placeholders below with local values. Use the same database password in both places. Keep this file out of Git.

```dotenv
POSTGRES_DB=health_reservation
POSTGRES_USER=health_app
POSTGRES_PASSWORD=<local-database-password>
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/health_reservation
SPRING_DATASOURCE_USERNAME=health_app
SPRING_DATASOURCE_PASSWORD=<local-database-password>
SPRING_JPA_HIBERNATE_DDL_AUTO=none
JWT_SECRET=<random-secret-of-at-least-32-bytes>
```

From the repository root, run `docker compose up --build`. The backend Dockerfile builds the JAR. Compose exposes the frontend on port 3000, the API on port 8080 and PostgreSQL on host port 5433. The backend container connects to PostgreSQL at `db:5432`.

### Local development without Docker

Export the Spring and JWT variables above in your shell. Set the JDBC URL to your local PostgreSQL host, port and database. Liquibase applies migrations when the backend starts.

In `backend/`, run `./mvnw spring-boot:run`. In a second terminal, run `npm install` and `npm run dev` from `frontend/`. Use the URL printed by Vite.

---
## 🧪 Tests

The project includes both unit and integration tests, covering:

**✅ Unit tests:**

- Controllers: auth, admin, patient, doctor, receptionist, appointment, prescriptions, vaccinations
- Services: user, staff, patient, doctor, prescription, appointment, vaccination
- Mappers: user, patient, appointment, prescription, vaccination
- Security: JWT token utils and authentication filter

**🔄 Integration tests:**
- Authentication & registration flows
- Appointment and vaccination scenarios
- Spring context bootstrapping

All tests run via **Maven Surefire** in CI/CD.

You can run them locally with:
```
cd backend
./mvnw test
```
---
## CI/CD

| Component | Checks | Deployment |
| --- | --- | --- |
| Backend | [Maven build and tests](.github/workflows/backend-ci.yml) | [Cloud Run workflow](.github/workflows/backend-deploy.yml) |
| Frontend | [React build](.github/workflows/frontend-ci.yml) | [Cloud Run workflow](.github/workflows/frontend-deploy.yml) |

CI runs on pull requests and pushes to `main` that touch the corresponding component. Deployment workflows run on matching pushes to `main` or by manual dispatch. See [Actions](https://github.com/JustynaGajdek/health-reservation-system/actions) for the latest results.

---
## 📖 API Docs (Swagger UI)

The backend uses [Springdoc OpenAPI](https://springdoc.org/) to automatically generate and serve interactive API documentation.

To access the documentation locally, start the backend  (`./mvnw spring-boot:run` or via Docker) and go to:

`http://localhost:8080/swagger-ui.html`

You can test all available endpoints directly in the browser, including:
- `POST /auth/login`
- `POST /auth/register`
- `GET /admin/users`
- `PUT /admin/users/{id}/approve`
- ...and more.

Authentication-required endpoints support `Bearer` JWT tokens.

The Swagger configuration can be found in:
- `OpenApiConfig.java` – metadata (title, version, description)
- `SecurityConfig.java` – public access granted to `/swagger-ui/**` and `/v3/api-docs/**`

---

## ⚙️ Configuration: `application.yml`
This project uses `application.yml` instead of `application.yml` for cleaner, structured configuration.

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}

  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.yaml

app:
  jwtSecret: ${JWT_SECRET}
  jwtExpirationMs: 3600000
```
Secrets and credentials are loaded from `.env` or system environment variables (e.g. in Docker Compose or CI pipelines).

## 📚 Documentation
- [Architecture Overview](docs/ARCHITECTURE.md)
- [API Endpoints](docs/api_endpoints.md)
- [Full Database Documentation (PL)](docs/database-schema.md)
- [ER Diagram](docs/db_schema_diagram.png.png)
- [Swagger UI – interactive API docs](http://localhost:8080/swagger-ui.html)


## 📌 Status
✅ MVP completed
🚧 Planned: email notifications, calendar integration, audit logs

## 🧑‍💻 Author
Justyna Gajdek
