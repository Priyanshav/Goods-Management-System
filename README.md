# GoodsFlow — Goods Management System

A full-stack, deployment-ready **Java 21 + Spring Boot** inventory, customer storefront, order management, and **iText PDF** billing web application.

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/Priyanshav/Goods-Management-System)

- **Live Deployment (Render Free Tier):** https://goods-management-system.onrender.com
- **GitHub Repository:** https://github.com/Priyanshav/Goods-Management-System
- **Production Branch:** `main`
- **Health Check Endpoint:** https://goods-management-system.onrender.com/actuator/health

---

## Features

### Role-Based Access Control (RBAC)
- **SuperAdmin**
  - Full access to Dashboard KPIs, Admin User directory (`/users`), Categories (`/categories`), Products (`/products`), Customers (`/customers`), POS Order Builder (`/orders/new`), Order History (`/orders`), and Storefront Preview (`/shop`).
- **Admin**
  - Access to Categories, Products, Customers, POS Order Builder, and Order History (blocked from `/users`).
- **Customer**
  - Self-registration (`/register`) and dedicated **Customer Storefront** (`/shop`) with category filter pills, live search, product cards with photos, cart checkout, and private **My Orders & Bills** (`/my-orders`).
  - Strict isolation: customers cannot access staff routes or view/download other customers' PDF invoices.

### Inventory, Photos & PDF Billing
- **Category & Product Photos:** Upload image files (up to 2 MB, stored portably in the database and served via [`MediaController`](src/main/java/com/goodsmanagement/controller/MediaController.java)) or specify image URLs. Includes 5 starter categories, 10 products, and 5 customers seeded idempotently by [`DataInitializer`](src/main/java/com/goodsmanagement/config/DataInitializer.java).
- **Atomic Stock Management:** [`OrderService`](src/main/java/com/goodsmanagement/service/OrderService.java) validates stock availability, deducts inventory transactionally, and stores order line-item snapshots (`order_item`) so bills never depend on ephemeral container filesystems.
- **In-Memory PDF Invoices:** [`PdfBillService`](src/main/java/com/goodsmanagement/service/PdfBillService.java) generates official PDF invoices on demand with iText 5 at `/orders/{orderId}/pdf`.

---

## Screenshots

### 1. Authentication & Customer Registration
| Sign-In Portal (`/login`) | Customer Self-Registration (`/register`) |
| :---: | :---: |
| ![GoodsFlow Login Page](docs/screenshots/login.png) | ![GoodsFlow Customer Register Page](docs/screenshots/register.png) |

### 2. Staff & Admin Back-Office
| Executive Dashboard (`/`) | Categories & Photo Uploads (`/categories`) |
| :---: | :---: |
| ![GoodsFlow Admin Dashboard](docs/screenshots/dashboard.png) | ![GoodsFlow Categories](docs/screenshots/categories.png) |

| Products & Stock Management (`/products`) | Staff POS Order Builder (`/orders/new`) |
| :---: | :---: |
| ![GoodsFlow Products Inventory](docs/screenshots/products.png) | ![GoodsFlow Create Order POS](docs/screenshots/create-order.png) |

### 3. Order Ledger & Customer Storefront (`/shop` & `/my-orders`)
| Staff Order History & Bills (`/orders`) | Customer Storefront Catalog (`/shop`) |
| :---: | :---: |
| ![GoodsFlow Staff Order History](docs/screenshots/orders.png) | ![GoodsFlow Customer Shop Catalog](docs/screenshots/shop-browse.png) |

| Customer Cart Checkout (`/shop`) | Customer Private Orders (`/my-orders`) |
| :---: | :---: |
| ![GoodsFlow Customer Cart](docs/screenshots/shop-cart.png) | ![GoodsFlow Customer My Orders](docs/screenshots/my-orders.png) |

### 4. In-Memory PDF Invoice & Live Cloud Deployment
| Generated iText PDF Invoice (`/orders/{id}/pdf`) | Render Cloud Docker Deployment |
| :---: | :---: |
| ![GoodsFlow PDF Invoice](docs/screenshots/pdf-bill.png) | ![GoodsFlow Render Deployment](docs/screenshots/render-deploy.png) |

---

## Tech Stack & Project Structure

| Layer | Technology / File |
| :--- | :--- |
| Language & Runtime | Java 21, Maven 3.9+ ([`pom.xml`](pom.xml)) |
| Framework | Spring Boot 3.4.5 (Web, Thymeleaf, Data JPA, Security, Validation, Actuator) |
| PDF Engine | iText 5 (`com.itextpdf:itextpdf:5.5.13.4`) |
| Database Support | PostgreSQL, MySQL 8, SQL Server, Embedded H2 fallback ([`DatabaseUrlEnvironmentPostProcessor`](src/main/java/com/goodsmanagement/config/DatabaseUrlEnvironmentPostProcessor.java)) |
| Frontend Assets | Separated HTML templates ([`templates/`](src/main/resources/templates)), CSS ([`app.css`](src/main/resources/static/css/app.css)), JS ([`app.js`](src/main/resources/static/js/app.js), [`order-builder.js`](src/main/resources/static/js/order-builder.js), [`shop.js`](src/main/resources/static/js/shop.js)) |
| Containerization | Multi-stage [`Dockerfile`](Dockerfile), [`docker-compose.yml`](docker-compose.yml) |
| Cloud Blueprints | [`render.yaml`](render.yaml), [`railway.toml`](railway.toml) |

---

## Default & Demo Accounts

On first startup (when no `SuperAdmin` exists), [`DataInitializer`](src/main/java/com/goodsmanagement/config/DataInitializer.java) seeds:

| Role | Email | Default Password | Landing Route |
| :--- | :--- | :--- | :--- |
| `SuperAdmin` | `admin@goodsmanagement.com` (override via `APP_ADMIN_EMAIL`) | `manager` (override via `APP_ADMIN_PASSWORD`) | `/` |
| `Customer` (demo) | `customer@example.com` (when `APP_SEED_SAMPLE_DATA=true`) | `customer123` | `/shop` |

Customers can also self-register anytime at `/register`.

---

## Cloud Deployment

### Option 1: Deploy to Render (Free Tier — $0, One-Click Blueprint)
1. Click the **Deploy to Render** button at the top of this README or open:  
   https://render.com/deploy?repo=https://github.com/Priyanshav/Goods-Management-System
2. Sign in to Render and authorize access to `Priyanshav/Goods-Management-System` (`main` branch).
3. Render automatically reads [`render.yaml`](render.yaml) to deploy the free Docker web service (`goods-management-system`, `plan: free`) with `/actuator/health` health checks and an embedded H2 database out of the box (avoiding Render's 1-free-database-per-workspace limit).
4. *(Optional)* For persistent cloud database storage across free-tier sleep/redeploys, add a `DATABASE_URL` environment variable pointing to any PostgreSQL or MySQL database (e.g., Supabase, Neon, or an existing Render Postgres instance).
5. Open your web service's **Environment** tab in the Render dashboard to copy the auto-generated `APP_ADMIN_PASSWORD` and sign in as `admin@goodsmanagement.com`.

### Option 2: Deploy to Railway
1. In [Railway](https://railway.app), create **New Project -> Deploy from GitHub repo** and select `Priyanshav/Goods-Management-System` (`main` branch).
2. Railway automatically detects [`railway.toml`](railway.toml) and [`Dockerfile`](Dockerfile).
3. Add a **PostgreSQL** or **MySQL** service in the same project and link `DATABASE_URL` or `MYSQL_URL` in the app's Variables tab.
4. Set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` and deploy.

---

## Run Locally

### Option 1: Docker Compose (App + MySQL 8)
> Maps the container MySQL port to host **`3307`** by default (`MYSQL_HOST_PORT`) to avoid conflicting with a local MySQL installation on `3306`.
```bash
docker compose up --build
```
Open http://localhost:8080.

### Option 2: Standalone Maven (Embedded H2 Database)
```bash
mvn spring-boot:run
```
Open http://localhost:8080 (or pass `-Dspring-boot.run.arguments="--server.port=8085"` if port `8080` is occupied).

### Option 3: Local MySQL 8.0 (`localhost:3306`)
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/goods?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your-mysql-password"
mvn spring-boot:run
```

### Option 4: Local PostgreSQL 18 (`localhost:5432`)
Create a `goods` database, then run:
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/goods"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="your-postgres-password"
mvn spring-boot:run
```

---

## Environment Variables

| Variable | Description | Default |
| :--- | :--- | :--- |
| `PORT` | HTTP server port | `8080` |
| `DATABASE_URL` | Render/Railway PostgreSQL or MySQL connection URI (auto-converted to JDBC) | Embedded H2 (`./data/goods`) |
| `MYSQL_URL` | Railway MySQL URI (auto-converted to JDBC) | — |
| `SPRING_DATASOURCE_URL` | Explicit JDBC URL override | — |
| `SPRING_DATASOURCE_USERNAME` | Explicit DB username | — |
| `SPRING_DATASOURCE_PASSWORD` | Explicit DB password | — |
| `APP_ADMIN_EMAIL` | Initial `SuperAdmin` email | `admin@goodsmanagement.com` |
| `APP_ADMIN_PASSWORD` | Initial `SuperAdmin` password | `manager` |
| `APP_SEED_SAMPLE_DATA` | Seed starter categories, products, customers & demo customer | `true` |

---

## Testing

Run the integration test suite ([`GoodsManagementApplicationTests`](src/test/java/com/goodsmanagement/GoodsManagementApplicationTests.java)):
```bash
mvn test
```
Covers actuator health check, RBAC route protection (`SuperAdmin`, `Admin`, `Customer`), atomic order placement & stock deduction, insufficient-stock rejection, iText PDF invoice generation & ownership checks, and multipart category/product photo uploads.
