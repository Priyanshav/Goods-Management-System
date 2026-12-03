# Goods Management System

A deployment-ready **Java 21 + Spring Boot** web application for managing inventory categories, products, customers, role-based admin users, orders, and downloadable **iText PDF** invoices.

## Tech Stack & Compatibility
- **Java 21**, **Maven 3.9+** (`Spring Boot 3.4.5`: Web, Thymeleaf, Spring Data JPA, Spring Security, Actuator)
- **iText 5 PDF** (`com.itextpdf:itextpdf`) for in-memory invoice generation
- **Databases supported out of the box**:
  - **MySQL 8.x** (`mysql-connector-j`)
  - **PostgreSQL 18 / managed Postgres** (`postgresql`)
  - **SQL Server Express** (`mssql-jdbc`)
  - **Embedded H2** fallback (`./data/goods`) when no external datasource is configured
- **Docker**: Multi-stage `Dockerfile` + `docker-compose.yml` (compatible with Docker Engine 29+ & Compose v5; MySQL container maps host port `3307` by default so it does not conflict with a local MySQL80 service on `3306`).

## Default Login
On first startup (when no `SuperAdmin` exists), a `SuperAdmin` account is seeded from environment variables:
- `APP_ADMIN_EMAIL` (default: `admin@goodsmanagement.com`)
- `APP_ADMIN_PASSWORD` (default: `manager`)

> **Production note:** Override `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` before deploying.

## Run Locally

### Option 1: Docker Compose (Spring Boot + MySQL)
```bash
docker compose up --build
```
Open `http://localhost:8080`.

### Option 2: Maven with Local MySQL 8.0 (`localhost:3306`)
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/goods?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your-mysql-password"
mvn spring-boot:run
```

### Option 3: Maven with Local PostgreSQL 18 (`localhost:5432`)
Create a `goods` database first, then run:
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/goods"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="your-postgres-password"
mvn spring-boot:run
```

### Option 4: Maven Standalone (Embedded H2)
```bash
mvn spring-boot:run
```
Open `http://localhost:8080`.

## Cloud Deployment (from `main` branch)

### Deploy on Render (Docker + Managed PostgreSQL)
1. In the Render dashboard, select **New -> Blueprint** and connect `Priyanshav/Goods-Management-System` on the **`main`** branch (`render.yaml` provisions both the Docker web service and PostgreSQL database automatically).
2. Check the generated `APP_ADMIN_PASSWORD` in your Render service's **Environment** tab to log in as `SuperAdmin`.

### Deploy on Railway (Docker + MySQL or PostgreSQL)
1. In Railway, click **New Project -> Deploy from GitHub repo** (`main` branch) — `railway.toml` and `Dockerfile` are auto-detected.
2. Add a **MySQL** or **PostgreSQL** service in the same project and link `DATABASE_URL` or `MYSQL_URL` in the app service variables.
3. Set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`.
