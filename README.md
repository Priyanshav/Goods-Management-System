# Goods Management System

A deployment-ready **Java 21 + Spring Boot** web application for managing inventory categories, products, customers, role-based admin users, orders, and downloadable **iText PDF** invoices.

## Tech Stack
- **Java 21**, **Spring Boot 3.4** (Web, Thymeleaf, Spring Data JPA, Spring Security, Actuator)
- **iText 5 PDF** (`com.itextpdf:itextpdf`) for in-memory invoice generation
- **Databases**: MySQL (`mysql-connector-j`), PostgreSQL (`postgresql`), or embedded H2 fallback
- **Build & Packaging**: Maven + multi-stage `Dockerfile`

## Default Login
On first startup (when no `SuperAdmin` exists), a `SuperAdmin` account is seeded from environment variables:
- `APP_ADMIN_EMAIL` (default: `admin@goodsmanagement.com`)
- `APP_ADMIN_PASSWORD` (default: `manager`)

> **Production note:** Override `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` before deploying.

## Run Locally

### Option 1: Maven (embedded H2 database)
```bash
mvn spring-boot:run
```
Open `http://localhost:8080`.

### Option 2: Docker Compose (Spring Boot + MySQL 8)
```bash
docker compose up --build
```
Open `http://localhost:8080`.

## Cloud Deployment

### Deploy on Render (Docker + Managed PostgreSQL)
1. Push this repository to GitHub.
2. In the Render dashboard, select **New -> Blueprint** and connect the repository (`render.yaml` provisions both the Docker web service and a PostgreSQL database automatically).
3. Find the generated `APP_ADMIN_PASSWORD` in your Render service's **Environment** tab to log in as `SuperAdmin`.

### Deploy on Railway (Docker + MySQL or PostgreSQL)
1. Push this repository to GitHub.
2. In Railway, click **New Project -> Deploy from GitHub repo** (`railway.toml` and `Dockerfile` are auto-detected).
3. Add a **MySQL** or **PostgreSQL** service in the same project and reference `DATABASE_URL` or `MYSQL_URL` in the app service variables (auto-converted to JDBC at startup).
4. Set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`.
