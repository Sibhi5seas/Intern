# Employee Management REST API — Task 05: JWT Authentication

A Java 21 and Spring Boot REST API backed by MySQL. This project extends the existing employee and department management API with user registration, BCrypt password hashing, JWT authentication, and ADMIN/USER authorization.

## Features

### Employee management (existing)
- Create, view, update and delete employees.
- List, search, filter, sort and paginate employee records.
- Retrieve departments.
- DTO validation, duplicate email checks and centralized exception handling.

### Authentication and security (Task 05)
- Public user registration and login endpoints.
- BCrypt password hashing; raw passwords are never stored.
- Signed JWT bearer tokens with configurable expiry.
- Stateless Spring Security filter chain.
- New registrations always receive the USER role.
- ADMIN can create, update, delete and view employees.
- USER can view employees but cannot create, update or delete them.
- Invalid, expired or malformed bearer tokens are rejected.
- Optional first ADMIN account bootstrap through environment variables.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- JJWT 0.12.6
- Maven
- Postman

## Project structure

```text
src/main/java/com/example/employeemanagement/
├── config/          # Initial ADMIN account setup
├── controller/      # Auth, Employee and Department REST controllers
├── dto/              # Request and response objects
├── entity/           # Employee, Department, AppUser and Role
├── exception/        # API exception handling
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter, JWT service, Spring Security config
└── service/          # Authentication and business logic
```

## API endpoints

### Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER account |
| POST | `/api/auth/login` | Public | Verify credentials and receive a JWT |

Registration request:
```json
{
  "username": "sampleuser",
  "email": "sample@example.com",
  "password": "SamplePass123!"
}
```

Login request:
```json
{
  "username": "sampleuser",
  "password": "SamplePass123!"
}
```

A successful login returns a response similar to:
```json
{
  "token": "<signed-jwt>",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "username": "sampleuser",
  "role": "USER"
}
```

Use the token in the Authorization header for protected requests:
```text
Authorization: Bearer <token>
```

### Employee and department APIs

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/employees` | ADMIN |
| GET | `/api/employees` | ADMIN, USER |
| GET | `/api/employees/{id}` | ADMIN, USER |
| PUT | `/api/employees/{id}` | ADMIN |
| DELETE | `/api/employees/{id}` | ADMIN |
| GET | `/api/departments` | Authenticated |

Employee listing supports query parameters such as `name`, `departmentId`, `page`, `size`, `sortBy` and `direction`.

## Setup

### 1. Requirements

Install Java 21, Maven and MySQL. Postman is recommended for API testing.

### 2. Create the database

Run the SQL file:
`src/main/resources/db/schema.sql`

It creates the `employee_management` database and the `departments`, `employees` and `users` tables. Run `src/main/resources/db/sample-data.sql` to insert the sample departments.

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so it can also update the schema when the application starts.

### 3. Configure environment variables

The application reads configuration from environment variables. Copy the values from `.env.example` into your IDE Run Configuration or terminal environment. Spring Boot does not automatically load a plain `.env` file.

Required:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Generate a new Base64-encoded 32-byte JWT secret in PowerShell:
```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Set it as `JWT_SECRET`. Do not commit the actual secret.

Optional first ADMIN account:
- `ADMIN_USERNAME`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

Set all three values to create an initial ADMIN account on application startup. The password must contain at least 12 characters and is encoded with BCrypt before being saved. If these variables are not set, no ADMIN is created automatically. Public registration cannot assign the ADMIN role.

### 4. Run the application

From the project directory:
```bash
mvn clean spring-boot:run
```

The API runs at `http://localhost:8080`.

## Authentication flow

1. The client sends username, email and password to `POST /api/auth/register`.
2. The server validates the request and encodes the password using BCrypt before saving the user with the USER role.
3. The client sends username and password to `POST /api/auth/login`.
4. Spring Security's AuthenticationManager checks the supplied password against the stored BCrypt hash.
5. After successful authentication, the server signs a JWT containing the username and expiry time and returns it to the client.
6. The client sends the JWT in the `Authorization: Bearer` header on later requests.
7. The JWT filter verifies the signature and expiry, loads the user, and places the authenticated user and authorities in the SecurityContext.
8. Spring Security checks the user's role against the requested endpoint.
9. Requests without a token or with an invalid/expired token receive HTTP 401. An authenticated USER attempting an ADMIN-only operation receives HTTP 403.

The application is stateless: it does not create an HTTP login session. The client must send the bearer token on each protected request.

## Postman testing

Import `postman/Task-05-Auth-JWT.postman_collection.json`.

Set these collection variables before running the collection:
- `baseUrl`: `http://localhost:8080`
- `adminUsername`: the configured initial ADMIN username
- `adminPassword`: the configured initial ADMIN password

The collection includes registration, USER login, ADMIN login, missing token, invalid token, valid USER read, USER write denial, and ADMIN write requests. Run the registration request before the USER login request. The login requests save returned tokens into collection variables.

To verify that passwords are hashed, run this query in MySQL after registering a user:\n\n```sql\nSELECT username, email, password, role FROM users;\n```\n\nThe password column should contain a BCrypt value (commonly beginning with `$2a# Employee Management REST API — Task 05: JWT Authentication

A Java 21 and Spring Boot REST API backed by MySQL. This project extends the existing employee and department management API with user registration, BCrypt password hashing, JWT authentication, and ADMIN/USER authorization.

## Features

### Employee management (existing)
- Create, view, update and delete employees.
- List, search, filter, sort and paginate employee records.
- Retrieve departments.
- DTO validation, duplicate email checks and centralized exception handling.

### Authentication and security (Task 05)
- Public user registration and login endpoints.
- BCrypt password hashing; raw passwords are never stored.
- Signed JWT bearer tokens with configurable expiry.
- Stateless Spring Security filter chain.
- New registrations always receive the USER role.
- ADMIN can create, update, delete and view employees.
- USER can view employees but cannot create, update or delete them.
- Invalid, expired or malformed bearer tokens are rejected.
- Optional first ADMIN account bootstrap through environment variables.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- JJWT 0.12.6
- Maven
- Postman

## Project structure

```text
src/main/java/com/example/employeemanagement/
├── config/          # Initial ADMIN account setup
├── controller/      # Auth, Employee and Department REST controllers
├── dto/              # Request and response objects
├── entity/           # Employee, Department, AppUser and Role
├── exception/        # API exception handling
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter, JWT service, Spring Security config
└── service/          # Authentication and business logic
```

## API endpoints

### Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER account |
| POST | `/api/auth/login` | Public | Verify credentials and receive a JWT |

Registration request:
```json
{
  "username": "sampleuser",
  "email": "sample@example.com",
  "password": "SamplePass123!"
}
```

Login request:
```json
{
  "username": "sampleuser",
  "password": "SamplePass123!"
}
```

A successful login returns a response similar to:
```json
{
  "token": "<signed-jwt>",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "username": "sampleuser",
  "role": "USER"
}
```

Use the token in the Authorization header for protected requests:
```text
Authorization: Bearer <token>
```

### Employee and department APIs

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/employees` | ADMIN |
| GET | `/api/employees` | ADMIN, USER |
| GET | `/api/employees/{id}` | ADMIN, USER |
| PUT | `/api/employees/{id}` | ADMIN |
| DELETE | `/api/employees/{id}` | ADMIN |
| GET | `/api/departments` | Authenticated |

Employee listing supports query parameters such as `name`, `departmentId`, `page`, `size`, `sortBy` and `direction`.

## Setup

### 1. Requirements

Install Java 21, Maven and MySQL. Postman is recommended for API testing.

### 2. Create the database

Run the SQL file:
`src/main/resources/db/schema.sql`

It creates the `employee_management` database and the `departments`, `employees` and `users` tables. Run `src/main/resources/db/sample-data.sql` to insert the sample departments.

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so it can also update the schema when the application starts.

### 3. Configure environment variables

The application reads configuration from environment variables. Copy the values from `.env.example` into your IDE Run Configuration or terminal environment. Spring Boot does not automatically load a plain `.env` file.

Required:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Generate a new Base64-encoded 32-byte JWT secret in PowerShell:
```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Set it as `JWT_SECRET`. Do not commit the actual secret.

Optional first ADMIN account:
- `ADMIN_USERNAME`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

Set all three values to create an initial ADMIN account on application startup. The password must contain at least 12 characters and is encoded with BCrypt before being saved. If these variables are not set, no ADMIN is created automatically. Public registration cannot assign the ADMIN role.

### 4. Run the application

From the project directory:
```bash
mvn clean spring-boot:run
```

The API runs at `http://localhost:8080`.

## Authentication flow

1. The client sends username, email and password to `POST /api/auth/register`.
2. The server validates the request and encodes the password using BCrypt before saving the user with the USER role.
3. The client sends username and password to `POST /api/auth/login`.
4. Spring Security's AuthenticationManager checks the supplied password against the stored BCrypt hash.
5. After successful authentication, the server signs a JWT containing the username and expiry time and returns it to the client.
6. The client sends the JWT in the `Authorization: Bearer` header on later requests.
7. The JWT filter verifies the signature and expiry, loads the user, and places the authenticated user and authorities in the SecurityContext.
8. Spring Security checks the user's role against the requested endpoint.
9. Requests without a token or with an invalid/expired token receive HTTP 401. An authenticated USER attempting an ADMIN-only operation receives HTTP 403.

The application is stateless: it does not create an HTTP login session. The client must send the bearer token on each protected request.

## Postman testing

Import `postman/Task-05-Auth-JWT.postman_collection.json`.

Set these collection variables before running the collection:
- `baseUrl`: `http://localhost:8080`
- `adminUsername`: the configured initial ADMIN username
- `adminPassword`: the configured initial ADMIN password

The collection includes registration, USER login, ADMIN login, missing token, invalid token, valid USER read, USER write denial, and ADMIN write requests. Run the registration request before the USER login request. The login requests save returned tokens into collection variables.

 or `$2b# Employee Management REST API — Task 05: JWT Authentication

A Java 21 and Spring Boot REST API backed by MySQL. This project extends the existing employee and department management API with user registration, BCrypt password hashing, JWT authentication, and ADMIN/USER authorization.

## Features

### Employee management (existing)
- Create, view, update and delete employees.
- List, search, filter, sort and paginate employee records.
- Retrieve departments.
- DTO validation, duplicate email checks and centralized exception handling.

### Authentication and security (Task 05)
- Public user registration and login endpoints.
- BCrypt password hashing; raw passwords are never stored.
- Signed JWT bearer tokens with configurable expiry.
- Stateless Spring Security filter chain.
- New registrations always receive the USER role.
- ADMIN can create, update, delete and view employees.
- USER can view employees but cannot create, update or delete them.
- Invalid, expired or malformed bearer tokens are rejected.
- Optional first ADMIN account bootstrap through environment variables.

## Technology stack

- Java 21
- Spring Boot 3.5.16
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- JJWT 0.12.6
- Maven
- Postman

## Project structure

```text
src/main/java/com/example/employeemanagement/
├── config/          # Initial ADMIN account setup
├── controller/      # Auth, Employee and Department REST controllers
├── dto/              # Request and response objects
├── entity/           # Employee, Department, AppUser and Role
├── exception/        # API exception handling
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter, JWT service, Spring Security config
└── service/          # Authentication and business logic
```

## API endpoints

### Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER account |
| POST | `/api/auth/login` | Public | Verify credentials and receive a JWT |

Registration request:
```json
{
  "username": "sampleuser",
  "email": "sample@example.com",
  "password": "SamplePass123!"
}
```

Login request:
```json
{
  "username": "sampleuser",
  "password": "SamplePass123!"
}
```

A successful login returns a response similar to:
```json
{
  "token": "<signed-jwt>",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "username": "sampleuser",
  "role": "USER"
}
```

Use the token in the Authorization header for protected requests:
```text
Authorization: Bearer <token>
```

### Employee and department APIs

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/employees` | ADMIN |
| GET | `/api/employees` | ADMIN, USER |
| GET | `/api/employees/{id}` | ADMIN, USER |
| PUT | `/api/employees/{id}` | ADMIN |
| DELETE | `/api/employees/{id}` | ADMIN |
| GET | `/api/departments` | Authenticated |

Employee listing supports query parameters such as `name`, `departmentId`, `page`, `size`, `sortBy` and `direction`.

## Setup

### 1. Requirements

Install Java 21, Maven and MySQL. Postman is recommended for API testing.

### 2. Create the database

Run the SQL file:
`src/main/resources/db/schema.sql`

It creates the `employee_management` database and the `departments`, `employees` and `users` tables. Run `src/main/resources/db/sample-data.sql` to insert the sample departments.

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so it can also update the schema when the application starts.

### 3. Configure environment variables

The application reads configuration from environment variables. Copy the values from `.env.example` into your IDE Run Configuration or terminal environment. Spring Boot does not automatically load a plain `.env` file.

Required:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Generate a new Base64-encoded 32-byte JWT secret in PowerShell:
```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Set it as `JWT_SECRET`. Do not commit the actual secret.

Optional first ADMIN account:
- `ADMIN_USERNAME`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

Set all three values to create an initial ADMIN account on application startup. The password must contain at least 12 characters and is encoded with BCrypt before being saved. If these variables are not set, no ADMIN is created automatically. Public registration cannot assign the ADMIN role.

### 4. Run the application

From the project directory:
```bash
mvn clean spring-boot:run
```

The API runs at `http://localhost:8080`.

## Authentication flow

1. The client sends username, email and password to `POST /api/auth/register`.
2. The server validates the request and encodes the password using BCrypt before saving the user with the USER role.
3. The client sends username and password to `POST /api/auth/login`.
4. Spring Security's AuthenticationManager checks the supplied password against the stored BCrypt hash.
5. After successful authentication, the server signs a JWT containing the username and expiry time and returns it to the client.
6. The client sends the JWT in the `Authorization: Bearer` header on later requests.
7. The JWT filter verifies the signature and expiry, loads the user, and places the authenticated user and authorities in the SecurityContext.
8. Spring Security checks the user's role against the requested endpoint.
9. Requests without a token or with an invalid/expired token receive HTTP 401. An authenticated USER attempting an ADMIN-only operation receives HTTP 403.

The application is stateless: it does not create an HTTP login session. The client must send the bearer token on each protected request.

## Postman testing

Import `postman/Task-05-Auth-JWT.postman_collection.json`.

Set these collection variables before running the collection:
- `baseUrl`: `http://localhost:8080`
- `adminUsername`: the configured initial ADMIN username
- `adminPassword`: the configured initial ADMIN password

The collection includes registration, USER login, ADMIN login, missing token, invalid token, valid USER read, USER write denial, and ADMIN write requests. Run the registration request before the USER login request. The login requests save returned tokens into collection variables.

), not the original password.\n\nCapture your own screenshots after running the requests locally. Recommended evidence:
1. Successful registration and login response.
2. GET employees without a token (401).
3. GET employees with an invalid token (401).
4. GET employees with a valid USER token (200).
5. POST employees with a USER token (403).
6. POST or PUT employees with an ADMIN token (201/200).
7. MySQL users table showing a BCrypt hash, not the original password.

## Security notes

- Never commit real database passwords, JWT secrets or ADMIN passwords.
- Replace any credentials that may have been committed previously; deleting them from the latest file does not erase Git history.
- Use HTTPS in deployed environments.
- JWTs are bearer credentials. Keep them private and configure a suitable expiry.
- This sample uses an HMAC signing key stored in environment configuration. Use a unique, randomly generated secret per environment.

## Build and verification

Run:
```bash
mvn clean test
```

Then start the app and execute the Postman collection against your local MySQL database. The GitHub source changes alone do not prove the app has run successfully; record the actual Maven and Postman results after local verification.
