# 📅 EventMate AI

EventMate AI is a comprehensive full-stack event management platform designed to help users discover, book, and review events while allowing administrators to manage the entire ecosystem seamlessly.

## 🚀 Tech Stack

**Frontend:**
* React.js
* Axios (API integration)
* CSS3 (Custom Dashboard & Responsive UI)

**Backend:**
* Java (Spring Boot)
* Spring Security (JWT Authentication & Role-Based Access)
* Spring Data JPA (Hibernate)
* MySQL Database

---

## ✨ Features

### 👤 User Module
* **Authentication:** Secure Login & Registration with JWT.
* **Event Discovery:** Browse upcoming and top-rated events.
* **Booking System:** Select events, choose seats, and confirm bookings.
* **Reviews:** Rate and review attended events.
* **Reminders:** Toggle Email/Push notifications for specific events.
* **Personal Dashboard:** View booking history and active reminders.

### 🛡️ Admin Module
* **Admin Dashboard:** Overview of total users, bookings, events, and pending reviews.
* **Event Management:** Create, edit, and publish new events with images.
* **Booking Management:** View all user reservations and payment status.
* **Review Moderation:** Approve or reject user reviews before they go public.
* **User Management:** View and manage registered users.

---

## 🛠️ Installation & Setup

### 1. Prerequisites
* Node.js & npm installed
* Java JDK 17+ installed
* MySQL Server running
* Maven installed

### 2. Database Setup
1.  Open MySQL Workbench or your terminal.
2.  Create the database:
    ```sql
    CREATE DATABASE eventmate_db;
    ```
3.  (Optional) Configure your username/password in `application.properties` inside the backend folder.

### 3. Backend Setup (Spring Boot)
1.  Navigate to the backend folder:
    ```bash
    cd eventmate-backend
    ```
2.  Run the application (it will automatically create tables):
    ```bash
    mvn spring-boot:run
    ```

### 4. Frontend Setup (React)
1.  Open a new terminal and navigate to the frontend folder:
    ```bash
    cd eventmate-frontend
    ```
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  Start the development server:
    ```bash
    npm start
    ```

---

## 📂 Project Structure

```text
eventmate-project/
├── eventmate-backend/    # Spring Boot Source Code
│   ├── src/main/java     # Controllers, Services, Entities
│   └── src/main/resources # Application properties
│
└── eventmate-frontend/   # React Source Code
    ├── src/
    │   ├── components/   # Reusable UI components
    │   ├── pages/        # Dashboard, Login, Events, etc.
    │   ├── services/     # API connection (Axios)
    │   └── styles/       # CSS files