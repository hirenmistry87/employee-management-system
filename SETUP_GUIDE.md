# Employee Management System (EMS)” Setup Guide

Application version: **1.1.0**

Stack: **Java 21** | **Spring Boot 4.2.1** | **Lombok 1.18.48** | **Oracle Free AI DB (Local)** | **Flyway** | **Spring Security** | **AdminLTE 4**

## 1. Install Apache Maven (PowerShell)
```powershell
$mavenVersion = "3.9.9"
$url = "[https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip](https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip)"
$zip = "$env:TEMP\maven.zip"
Invoke-WebRequest -Uri $url -OutFile$zip
Expand-Archive -Path $zip -DestinationPath "C:\maven" -Force
Remove-Item $zip
$mvnBin = "C:\maven\apache-maven-$mavenVersion\bin"
$currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($currentPath -notlike "*$mvnBin*") { [Environment]::SetEnvironmentVariable("Path", "$currentPath;$mvnBin", "User") }
$env:Path += ";$mvnBin"
mvn -version
```

## 2. Create User in Local Oracle Free AI DB
```powershell
Get-Service -Name "Oracle*"
sqlplus sys/YOUR_ORACLE_PASSWORD@localhost:1521/FREEPDB1 as sysdba
```
```sql
CREATE USER ems_user IDENTIFIED BY ems_password;
GRANT CONNECT, RESOURCE, CREATE VIEW TO ems_user;
ALTER USER ems_user QUOTA UNLIMITED ON USERS;
EXIT;
```

## 3. Open in VS Code & Run
```powershell
code .
mvn clean spring-boot:run
```
Open **http://localhost:8080** in your browser and sign in with the initial administrator credentials. Defaults are `admin` / `admin123`; set `ADMIN_USERNAME` and `ADMIN_PASSWORD` in `.env` before first startup to use different credentials. Replace the defaults for any environment beyond a local demo.
