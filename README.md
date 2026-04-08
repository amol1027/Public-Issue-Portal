# 🏛️ Public Issue Portal

A full-stack **civic transparency platform** built with Spring Boot, where citizens can report public infrastructure and service issues — and administrators can triage, assign, resolve, and notify.

---

## ✨ Features

### Public / Citizen
- 🔐 **Secure registration & login** — BCrypt-hashed passwords, Spring Security
- 📋 **Submit issues** — Category selection, description, location, contact email
- 📊 **Issue tracker** — View all your submitted reports with live status badges
- 🔍 **Issue detail view** — Full description, metadata, resolution notes
- ✅ **Confirmation screen** — Unique issue reference ID on every submission

### Admin
- 📈 **Dashboard** — Live stats: total, open, in-progress, resolved counts + recent issues
- 🗂️ **Full issue list** — Filter by status (Open / In Progress / Resolved / Closed)
- 🛠️ **Triage & assign** — Update status, set priority, assign to officer/department
- ✔️ **Resolve & notify** — One-click resolve with resolution note; optional email notification to submitter
- 🔒 **Role-based access** — Admins auto-redirect to `/admin/dashboard` on login

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Java 25, Spring Boot 4 |
| **Security** | Spring Security (BCrypt, form login, role-based routing) |
| **ORM** | Spring Data JPA + Hibernate |
| **Database** | MySQL 8+ |
| **Templating** | Thymeleaf + Thymeleaf Spring Security extras |
| **Mail** | Spring Mail (optional, disabled by default) |
| **Frontend** | Vanilla HTML/CSS/JS — no frameworks |
| **Fonts** | Sora (headings) + DM Mono (labels/IDs) via Google Fonts |
| **Build** | Maven Wrapper (`mvnw`) |

---

## 📁 Project Structure

```
src/
└── main/
    ├── java/com/example/Public/Issue/Portal/
    │   ├── config/
    │   │   ├── SecurityConfig.java          # Auth rules, role-based redirect
    │   │   ├── CustomUserDetailsService.java # Loads user by email for Spring Security
    │   │   └── DataInitializer.java         # Seeds default admin account at startup
    │   ├── controller/
    │   │   ├── AuthController.java          # /, /login, /register, /dashboard
    │   │   ├── IssueController.java         # /issues/** (submit, tracker, detail)
    │   │   └── AdminController.java         # /admin/** (dashboard, triage, resolve)
    │   ├── dto/
    │   │   ├── RegisterDTO.java             # Registration form binding
    │   │   ├── IssueSubmitDTO.java          # Issue submission form binding
    │   │   └── IssueUpdateDTO.java          # Admin triage form binding
    │   ├── model/
    │   │   ├── User.java                    # User entity (id, name, email, role)
    │   │   ├── Issue.java                   # Issue entity (full lifecycle)
    │   │   ├── IssueStatus.java             # Enum: OPEN, IN_PROGRESS, RESOLVED, CLOSED
    │   │   └── IssuePriority.java           # Enum: LOW, MEDIUM, HIGH, URGENT
    │   ├── repository/
    │   │   ├── UserRepository.java
    │   │   └── IssueRepository.java
    │   └── service/
    │       ├── UserService.java / UserServiceImpl.java
    │       ├── IssueService.java / IssueServiceImpl.java
    │       └── EmailService.java            # Optional resolution notification
    └── resources/
        ├── application.properties
        ├── templates/
        │   ├── index.html                   # Landing page
        │   ├── login.html
        │   ├── register.html
        │   ├── issues/
        │   │   ├── submit.html              # Issue form
        │   │   ├── confirmation.html        # Success + reference ID
        │   │   ├── tracker.html             # User's issue list
        │   │   └── detail.html              # Single issue view
        │   └── admin/
        │       ├── dashboard.html           # Stats + recent issues
        │       ├── issues.html              # All issues + filter
        │       └── issue-detail.html        # Triage + resolve form
        └── static/
            ├── css/
            │   ├── main.css                 # Full design system
            │   └── auth.css                 # Auth page styles
            └── js/
                └── portal.js               # Filter, copy, flash dismiss
```

---

## ⚙️ Setup & Installation

### Prerequisites
- Java 25+
- MySQL 8+
- Maven (or use the included `mvnw` wrapper)

### 1. Create the Database

Run this in MySQL Workbench or your MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS public_issue_portal;
```

### 2. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/public_issue_portal?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the Application

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Hibernate will automatically create all required tables on first startup.
The default admin account is created/reset by `DataInitializer` on every startup.

### 4. Open in Browser

```
http://localhost:8080
```

---

## 🔑 Default Credentials

| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@portal.com` | `Admin@1234` |
| **User** | Register at `/register` | *your choice* |

> **Note:** The admin password is re-encoded and reset on every startup via `DataInitializer.java`, so it is always in sync regardless of what's in the database.

---

## 🗺️ Routes Reference

### Public (no login required)
| Route | Page |
|-------|------|
| `GET /` | Landing page |
| `GET /login` | Login form |
| `GET /register` | Registration form |

### User (login required)
| Route | Page |
|-------|------|
| `GET /issues` | Your issue tracker |
| `GET /issues/submit` | Submit a new issue |
| `POST /issues/submit` | Process submission |
| `GET /issues/confirmation` | Confirmation & reference ID |
| `GET /issues/{id}` | Issue detail |

### Admin only (`ROLE_ADMIN`)
| Route | Page |
|-------|------|
| `GET /admin/dashboard` | Stats overview |
| `GET /admin/issues` | All issues (filterable) |
| `GET /admin/issues/{id}` | Issue detail + triage form |
| `POST /admin/issues/{id}/update` | Save triage changes |
| `POST /admin/issues/{id}/resolve` | Mark resolved + notify |

---

## 📬 Email Notifications (Optional)

Email is **disabled by default**. To enable resolution notifications:

1. Set credentials in `application.properties`:

```properties
app.mail.enabled=true
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your@gmail.com
spring.mail.password=your_app_password
```

2. Restart the application.

When an admin clicks **Resolve & Notify**, an email is sent to the issue's contact email (or the submitter's account email if no contact was provided).

---

## 🎨 Design System

The portal uses a custom design system defined in `main.css`:

| Token | Value |
|-------|-------|
| Base background | `#0e0f11` (dark gunmetal) |
| Accent | `#f5a623` (amber gold) |
| Heading font | **Sora** |
| Monospace font | **DM Mono** |
| OPEN status | Blue |
| IN_PROGRESS status | Amber |
| RESOLVED status | Green |
| CLOSED status | Grey |

---

## 🔒 Security

- Passwords are hashed using **BCrypt** (strength 10)
- Spring Security form login with a **role-based success handler**:
  - `ROLE_ADMIN` → `/admin/dashboard`
  - `ROLE_USER` → `/issues`
- All admin routes protected with `.hasRole("ADMIN")`
- All issue routes require authentication
- CSRF disabled (can be re-enabled for production with a CSRF token in forms)

---

## 📌 Issue Lifecycle

```
OPEN  →  IN_PROGRESS  →  RESOLVED  →  CLOSED
 ↑              ↑              ↑
 Submitted    Assigned      Admin resolves
 by citizen   by admin      & notifies
```

---

## 🚀 Future Enhancements

- [ ] Pagination on issue lists
- [ ] Search / text filter on admin issue list
- [ ] Public status page (no login) for transparency
- [ ] Image/file attachment on issue submission
- [ ] Admin user management panel
- [ ] Issue comment / activity feed

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
