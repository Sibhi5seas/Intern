# Task 05 – Employee Management REST API with JWT Security

This is a standalone Maven project for Task 05. It includes the employee/department API required by the task and adds Spring Security, BCrypt password hashing, JWT authentication, and ADMIN/USER role-based authorization.

## Requirements
- Java 21
- Maven
- MySQL
- Postman (for API testing)

## Setup
1. Create the MySQL database by running `src/main/resources/db/schema.sql`.
2. Add your MySQL credentials and JWT secret as environment variables:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
   - `JWT_SECRET` (Base64-encoded random key of at least 32 bytes)
   - Optional first admin: `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`
3. Generate a JWT secret in PowerShell:
   ```powershell
   [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
   ```
4. Run from this folder:
   ```bash
   mvn clean spring-boot:run
   ```

## Endpoints
- `POST /api/auth/register` – public registration; creates USER account.
- `POST /api/auth/login` – public login; returns a JWT.
- `GET /api/employees` and `GET /api/employees/{id}` – ADMIN and USER.
- `POST /api/employees`, `PUT /api/employees/{id}`, `DELETE /api/employees/{id}` – ADMIN only.
- `GET /api/departments` – authenticated users.

Send the returned token as `Authorization: Bearer <token>` for protected endpoints. Missing/invalid/expired tokens are rejected; authenticated USER write attempts receive 403.

The first ADMIN can be created by setting all three ADMIN environment variables. New public registrations are always assigned USER. Passwords are stored using BCrypt.

## Important
Do not commit real passwords or JWT secrets. Replace example values with your own local values. Run `mvn clean test` to execute the tests.
