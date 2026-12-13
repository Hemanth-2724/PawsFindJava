# 🐾 PawsFind - Pet Adoption Management System

A full-stack Pet Adoption platform built in **Java Spring Boot**, **React (with normal CSS)**, and **MySQL**, preserving 100% of the original UI design, animations, and business workflows.

---

## ⚡ Quick Start

### Option A: Using Quick-Start Scripts
- **Start Backend with MySQL**: Double-click [`start-backend.bat`](file:///e:/9.%20Pet%20Adoptation/start-backend.bat)
- **Start Backend with In-Memory H2** (no MySQL setup required): Double-click [`start-backend-h2.bat`](file:///e:/9.%20Pet%20Adoptation/start-backend-h2.bat)
- **Start React Frontend**: Double-click [`start-frontend.bat`](file:///e:/9.%20Pet%20Adoptation/start-frontend.bat)

---

### Option B: Using Command Line

#### 1. MySQL Setup
1. Ensure your MySQL server service is running on port `3306`.
2. Check your MySQL password in [`backend/src/main/resources/application.properties`](file:///e:/9.%20Pet%20Adoptation/backend/src/main/resources/application.properties):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/pawsfind_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   *(Update `spring.datasource.password` to match your local MySQL root password, e.g. empty `""` or your custom password).*

3. Run the schema script if you want manual setup:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   *(Or let Spring Boot auto-create and seed tables on start).*

#### 2. Start Backend
```bash
cd backend
mvn spring-boot:run
```
*Or with H2 in-memory mode:*
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

#### 3. Start Frontend
```bash
cd frontend
npm run dev
```

---

## 🔑 Pre-Configured Demo Accounts

| Role | Email | Password |
| :--- | :--- | :--- |
| **Shelter Admin** | `shelter@pawsfind.com` | `shelter123` |
| **Adopter** | `adopter@pawsfind.com` | `adopter123` |
