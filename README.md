# User Management Application

This is a simple **User Management REST API** built with **Spring Boot**, **Kotlin**, and **Gradle**.  
It demonstrates CRUD operations with a PostgreSQL database, including sorting, searching, and pagination.  
A simple web frontend is also included.

---

## ✨ Features
- Create, Read, Update, Delete (CRUD) users
- Get single user by ID
- List all users with:
    - Sorting (by last name, date of birth)
    - Searching (by name, email, phone)
    - Pagination
- API Documentation via Swagger
- Basic security
- Simple frontend UI
- Docker Compose setup for running with PostgreSQL

---

## 🛠 Requirements
- JDK 17+
- Gradle (wrapper included)
- Docker & Docker Compose (if you want to run DB easily)

---

## 🚀 How to Run

### Option 1: Run with Gradle (requires running PostgreSQL manually)
1. Start PostgreSQL locally:
2. 
   ```bash
   docker run --name userdb -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=userdb -p 5432:5432 -d postgres
Run the application:

   ```bash
   docker run
./gradlew bootRun
API will be available at: http://localhost:8080
```

Option 2: Run with Docker Compose
Start everything with:

   ```bash
docker-compose up --build
API will be available at: http://localhost:8080
```

🗄 Database
The application expects a users table.
If you don’t use Flyway/Liquibase migrations, you can initialize it with:

sql

CREATE TABLE users (
id SERIAL PRIMARY KEY,
first_name VARCHAR(50) NOT NULL,
last_name VARCHAR(50) NOT NULL,
date_of_birth DATE NOT NULL,
phone_number VARCHAR(20),
email VARCHAR(100) UNIQUE NOT NULL
);

📖 API Documentation
Swagger UI is available at:
👉 http://localhost:8081/swagger-ui.html

Endpoints
POST /api/users – Create a user
Request body:

json

{
"firstName": "Ivan",
"lastName": "Petrov",
"dateOfBirth": "1990-05-15",
"phoneNumber": "+359888123456",
"email": "ivan.petrov@example.com"
}
GET /api/users/{id} – Get one user by ID

GET /api/users – Get all users (with optional parameters):

?page=0&size=10

?sort=lastName

?search=petrov

PUT /api/users/{id} – Update a user

DELETE /api/users/{id} – Delete a user

🖥 Simple Frontend
A basic web UI is included in src/main/resources/static:

index.html – main page

script.js – frontend logic to call REST API

style.css – simple styling

Open http://localhost:8080/index.html in a browser.

📂 Project Structure
css

src/main/kotlin/...   -> Application code (controllers, services, models, DTOs)
src/main/resources/static -> Simple frontend
docker-compose.yml     -> Run app + PostgreSQL
README.md              -> Instructions
