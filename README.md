# Employee Management System

![Demo version](https://img.shields.io/badge/version-1.1.0-blue)
![License: MIT](https://img.shields.io/badge/license-MIT-green)
![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot)
![Technology](https://img.shields.io/badge/Technology-Spring%20Boot%20%7C%20Thymeleaf%20%7C%20Oracle-blueviolet)
![Demo summary](https://img.shields.io/badge/Summary-Employee%20%26%20Department%20Management-informational)

A web-based employee and department management demo built with Spring Boot, Thymeleaf, and Oracle Database. It includes a dashboard, role-based sign-in, user administration, paginated employee and department directories, AJAX interactions, and CSV export.

## What the demo includes

- **Dashboard:** employee totals, active and on-leave counts, department totals, and a recent employee list.
- **Employee management:** add, edit, and delete employees; assign departments; maintain job title, salary, contact details, and employment status. Hire dates are defaulted by the application and included in employee exports.
- **Employee search and filters:** search by employee code, name, email, or job title; filter by department and status.
- **Department management:** add, edit, and delete departments; search by name or code. Deletion is prevented while employees are assigned to a department.
- **User administration:** administrators can create, edit, enable/disable, search, filter, and delete accounts; a logged-in administrator cannot delete their own account.
- **Role-based access:** `ADMIN`, `HR`, and `VIEWER` roles. Admins manage users; admins and HR users can manage employee and department records; viewers have read-only access.
- **Pagination:** employee, department, and user lists are paginated, with adjustable page sizes and search/filter criteria retained while navigating.
- **AJAX interactions:** internal page navigation, searches, filters, pagination, and create/update/delete forms use AJAX with toast feedback and browser back/forward support. CSV exports remain downloads.
- **Authentication and error handling:** sign-in, logout, BCrypt password hashing, access-denied handling, and custom error pages.
- **CSV export:** export employees with the current search and filter criteria, or export departments with their employee counts.
- **Demo data and schema:** Flyway SQL migrations create and seed the employee and department tables. JPA manages the application-user table.
- **Responsive interface:** Thymeleaf templates styled with Bootstrap and AdminLTE, with Bootstrap Icons.

## Technology

| Component | Version / details |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.1 |
| Build | Apache Maven |
| Persistence | Spring Data JPA / Hibernate |
| Database | Oracle Database (local `FREEPDB1` defaults) |
| Database migrations | Flyway (employee and department tables/data) |
| Authentication | Spring Security, database-backed users, BCrypt |
| Views | Thymeleaf |
| UI | AdminLTE 4.0.0-beta3, Bootstrap 5.3.3, Bootstrap Icons |
| License | [MIT](LICENSE) |

## Requirements

- JDK 21
- Apache Maven
- A reachable Oracle Database, such as a local Oracle Database Free instance
- An application database user with permission to create and modify tables

The default connection settings target Oracle at `localhost:1521/FREEPDB1`. The application reads database and server settings from environment variables, and loads a root `.env` file when present.

## Run locally

1. Create an Oracle database user and configure the database. See [SETUP_GUIDE.md](SETUP_GUIDE.md) for the local Oracle setup steps.
2. Optionally copy `.env.example` to `.env` and update its values for your environment. The example values are for local development; change the database password to match your Oracle user.
3. From the project root, start the application:

   ```powershell
   mvn clean spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080) and sign in.

On startup, Flyway applies the SQL files in `src/main/resources/db/migration` and inserts sample employee and department records. JPA creates or updates the application-user table. Use a development database.

The first startup creates an administrator account when the configured username does not already exist. Defaults are `admin` / `admin123`; set `ADMIN_USERNAME` and `ADMIN_PASSWORD` before starting the application, and use non-default credentials outside a local demo. The password is stored as a BCrypt hash.

### Configuration

| Variable | Default | Description |
| --- | --- | --- |
| `DB_HOST` | `localhost` | Oracle database host |
| `DB_PORT` | `1521` | Oracle listener port |
| `DB_NAME` | `FREEPDB1` | Oracle service name |
| `DB_USERNAME` | `ems_user` | Application database user |
| `DB_PASSWORD` | `ems_password` | Application database password |
| `SERVER_PORT` | `8080` | HTTP port for the application |
| `ADMIN_USERNAME` | `admin` | Initial administrator username |
| `ADMIN_PASSWORD` | `admin123` | Initial administrator password |

The administrator credentials are only used to seed the initial administrator account. Changing these variables later does not change the password of an account that already exists.

## Main pages

| URL | Description |
| --- | --- |
| `/login` | Sign-in page |
| `/` | Dashboard (authenticated users) |
| `/employees` | Employee search, filtering, pagination, and management |
| `/departments` | Department search, pagination, and management |
| `/users` | User administration (administrators only) |
| `/employees/export` | Download employee CSV |
| `/departments/export` | Download department CSV |
| `/403` | Access-denied page |

## Project layout

```text
src/main/java/com/ems/
  config/        Security, user loading, and initial admin setup
  controller/    Auth, employee, department, and user controllers
  model/         Employee, department, and application-user entities
  repository/    Spring Data JPA repositories
src/main/resources/
  db/migration/  Oracle schema and demo-data migrations
  static/js/     AJAX navigation and form handling
  templates/     Thymeleaf pages and reusable fragments
  application.yml
```

## Demo considerations

This project is intended for local demonstration and learning. Replace the default administrator credentials, review role assignments, and configure production-grade secrets and deployment security before exposing an instance beyond a trusted development environment.

## License

Distributed under the [MIT License](LICENSE).
