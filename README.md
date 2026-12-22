# Employee Management System

![Demo version](https://img.shields.io/badge/version-1.0.0-blue)
![License: MIT](https://img.shields.io/badge/license-MIT-green)
![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot)
![Technology](https://img.shields.io/badge/Technology-Spring%20Boot%20%7C%20Thymeleaf%20%7C%20Oracle-blueviolet)
![Demo summary](https://img.shields.io/badge/Summary-Employee%20%26%20Department%20Management-informational)

A web-based employee and department management demo built with Spring Boot, Thymeleaf, and Oracle Database. It provides a dashboard and screens for managing employee and department records, with search, filtering, and CSV export.

## What the demo includes

- **Dashboard:** employee totals, active and on-leave counts, department totals, and a recent employee list.
- **Employee management:** add, edit, and delete employees; assign departments; maintain job title, salary, contact details, and employment status. Hire dates are defaulted by the application and included in employee exports.
- **Employee search and filters:** search by employee code, name, email, or job title; filter by department and status.
- **Department management:** add, edit, and delete departments; search by name or code. Deletion is prevented while employees are assigned to a department.
- **CSV export:** export employees with the current search and filter criteria, or export departments with their employee counts.
- **Demo data and schema:** Flyway SQL migrations create the Oracle tables and insert sample departments and employees.
- **Responsive interface:** Thymeleaf templates styled with Bootstrap and AdminLTE, with Bootstrap Icons.

## Technology

| Component | Version / details |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.1 |
| Build | Apache Maven |
| Persistence | Spring Data JPA / Hibernate |
| Database | Oracle Database (local `FREEPDB1` defaults) |
| Database migrations | Flyway |
| Views | Thymeleaf |
| UI | AdminLTE 4.0.0-beta3, Bootstrap 5.3.3 |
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

4. Open [http://localhost:8080](http://localhost:8080).

On startup, Flyway applies the SQL files in `src/main/resources/db/migration`. The demo migrations add sample records, so use a development database.

### Configuration

| Variable | Default | Description |
| --- | --- | --- |
| `DB_HOST` | `localhost` | Oracle database host |
| `DB_PORT` | `1521` | Oracle listener port |
| `DB_NAME` | `FREEPDB1` | Oracle service name |
| `DB_USERNAME` | `ems_user` | Application database user |
| `DB_PASSWORD` | `ems_password` | Application database password |
| `SERVER_PORT` | `8080` | HTTP port for the application |

## Main pages

| URL | Description |
| --- | --- |
| `/` | Dashboard |
| `/employees` | Employee search, filtering, and management |
| `/departments` | Department search and management |
| `/employees/export` | Download employee CSV |
| `/departments/export` | Download department CSV |

## Project layout

```text
src/main/java/com/ems/
  controller/    Web controllers
  model/         Employee and department entities
  repository/    Spring Data JPA repositories
src/main/resources/
  db/migration/  Oracle schema and demo-data migrations
  templates/     Thymeleaf pages
  application.yml
```

## Demo considerations

This project is intended for local demonstration and learning. It does not include authentication or authorization. Configure appropriate security, database credentials, and deployment settings before exposing an instance beyond a trusted development environment.

## License

Distributed under the [MIT License](LICENSE).
