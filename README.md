# SupportDesk Pro

A premium, full-stack customer support ticketing workspace designed for modern enterprise help desks. Built with a high-end glassmorphism **Next.js** frontend and a robust **Spring Boot** secure REST API backend.

---

## 🚀 Key Features

* **Role-Based Access Control (RBAC)**: Personalized workspaces and metrics for **Customers**, **Agents**, and **Administrators**.
* **Ticketing Lifecycle Management**: Seamless ticket creation, category classification, SLA-tracked priorities, comments thread, and status updates.
* **Rich Attachments System**: Customer and Agent upload attachments associated directly with support cases.
* **Customer Feedback Loop**: Interactive star ratings and textual feedback for resolved tickets.
* **Data & Auditing**:
  * Action log history tracking ticket modifications.
  * Admin dashboard CSV export for offline spreadsheet analysis.
* **Email notifications**: Instantly notifies creators and assignees of ticket updates, comments, and resolutions.

---

## 🔑 Demo Test Accounts

You can log in and explore all roles using these default credentials:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Super Administrator** | `admin@example.com` | `Admin123` |
| **Customer** | `pk146812@gmail.com` | `Password123` |

---

## 🛠 Tech Stack

### Backend
* **Java 17** & **Spring Boot 3.5**
* **Spring Security** with JWT-token authentication
* **Spring Data JPA** & **Hibernate**
* **PostgreSQL Database** (supports cloud connections like Neon/Render)
* **Spring Mail** (SMTP client integration)

### Frontend
* **React 19** & **Next.js 16 (App Router)**
* **Tailwind CSS v4** (Slate dark mode & glassmorphism)
* **Axios** (Fully authenticated API requests client)
* **Lucide Icons**

---

## 💻 Local Setup Guide

### 1. Prerequisite Infrastructure
Ensure PostgreSQL is running locally:
* Database: `mydb`
* Port: `5432`

### 2. Launch Backend
Configure your database credentials in `src/main/resources/application.properties`, then compile and start:
```bash
./mvnw spring-boot:run
```
The server will boot on **`http://localhost:8081`**.

### 3. Launch Frontend Next.js Client
Navigate to the frontend folder, install dependencies, and start the development server:
```bash
cd ui
npm install
npm run dev
```
Open **`http://localhost:3001`** in your browser.

---

## ☁ Production Deployment

### Backend (Render Docker Service)
1. Set up a Web Service on Render linking this repository.
2. Select **Docker** as the Runtime environment.
3. Configure the following **Environment Variables**:
   * `SPRING_DATASOURCE_URL` = `jdbc:postgresql://<HOSTNAME>/<DB_NAME>?sslmode=require`
   * `SPRING_DATASOURCE_USERNAME` = `<USERNAME>`
   * `SPRING_DATASOURCE_PASSWORD` = `<PASSWORD>`
   * `SPRING_MAIL_USERNAME` = `<YOUR_EMAIL>`
   * `SPRING_MAIL_PASSWORD` = `<GMAIL_APP_PASSWORD>`
   * `JWT_SECRET` = `<YOUR_JWT_SECRET_STRING>`

### Frontend (Vercel Client)
1. Add a new Vercel project linking this repository.
2. Set the **Root Directory** to `ui`.
3. Set the **Framework Preset** to `Next.js`.
4. Configure the following **Environment Variable**:
   * `NEXT_PUBLIC_BACKEND_URL` = `https://supportdesk-1-1xil.onrender.com`
5. Click **Deploy**.
