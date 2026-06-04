# Karaoke Management System

This is a comprehensive full-stack karaoke management application built with Spring Boot and Vue 3.

## Features

- Role-based Access Control (ADMIN, MANAGER, CASHIER, STAFF)
- Room and Booking Management with live timers
- Food and Beverage Ordering
- Real-time Inventory Deductions
- Checkout and Invoice PDF generation
- Advanced reporting and KPI Dashboards

## Architecture

- **Backend:** Java 21, Spring Boot 3.3.x, MySQL, JWT, MapStruct
- **Frontend:** Vue 3 (+ Composition API), Vite, Tailwind CSS, PrimeVue
- **Desktop (Planned):** Tauri

---

## 🛠 Installation & Local Setup

### 1. Database Setup (MySQL)

The system uses MySQL 8.x. Docker is NOT required. You must install MySQL natively on your machine:

- Download and install MySQL from [mysql.com](https://dev.mysql.com/downloads/).
- During installation, note down the `root` password.
- Open MySQL command line or a GUI tool like MySQL Workbench and create the database:
  ```sql
  CREATE DATABASE karaoke_db;
  ```

### 2. Environment Variables Configuration

The backend application relies on the following environment variables:

- `MYSQL_USER` (default: root)
- `MYSQL_PASSWORD` (default: root)

**How to set environment variables:**

- **Windows (Command Prompt):**
  ```cmd
  set MYSQL_USER=your_username
  set MYSQL_PASSWORD=your_password
  ```
- **Windows (PowerShell):**
  ```powershell
  $env:MYSQL_USER="your_username"
  $env:MYSQL_PASSWORD="your_password"
  ```
- **macOS / Linux:**
  ```bash
  export MYSQL_USER=your_username
  export MYSQL_PASSWORD=your_password
  ```

### 3. Redis Setup (Optional)

By default, the application uses Spring's `ConcurrentMapCacheManager` (in-memory) if Redis is not available.
To enable Redis:

1. Install Redis and start the server at `localhost:6379`.
2. Edit `backend/src/main/resources/application.yml` and set:
   ```yaml
   app.cache.use-redis: true
   ```

### 4. Running the Backend

From the current terminal (with the env variables applied):

```bash
cd backend
mvn spring-boot:run
```

_Note: Flyway migrations are enabled by default and will automatically run on startup. It will create all tables and populate the database with seed data (3 sample rooms, admin/cashier accounts, and a sample food menu)._

**Sample Access:**

- Username: `admin` (or `cashier`)
- Password: `admin123` (or `cashier123`)

### 5. Running the Frontend

The frontend requires Node.js (v18+ recommended):

```bash
cd frontend
npm install
npm run dev
```

Access the application at: `http://localhost:5173`

### 6. Building Tauri Desktop App (Planned)

To package the web application as a standalone desktop executable:

```bash
cd frontend
npm run tauri build
```

_(Ensure you have Rust and the Tauri prerequisites installed on your system)._
