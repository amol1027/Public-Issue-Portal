# Public Issue Portal — Full Feature Build

## Overview

The project is a Spring Boot + Thymeleaf + MySQL app with auth scaffolding already in place (User entity, SecurityConfig, login/register pages). The goal is to extend it into a **complete Public Issue Portal** with two distinct user journeys:

**Public User Flow:** Landing Page → Submit Issue → Confirmation → Issue Tracker (view own issues + status)

**Admin Flow:** Admin Login → Admin Dashboard → Triage & Assign → Resolve & Notify

---

## User Review Required

> [!IMPORTANT]
> The existing `SecurityConfig` redirects `/` → `/dashboard`. This will be changed: `/` will become the public **Landing Page** (no auth required). The old `/dashboard` route will become the **user issue tracker** after login.

> [!IMPORTANT]
> A new `ADMIN` role will be added. The **admin login** will use the same login page but route ADMIN users to `/admin/dashboard`. Admins can be seeded via a `data.sql` startup script (you'll need to set one up or promote a user manually via MySQL).

> [!WARNING]
> Email notifications ("Resolve & Notify") require a mail server. We'll implement the wiring with Spring Mail and use **MailDev / Mailtrap** config placeholders, disabled by default via a feature flag property. The UI will show a "Notify" button regardless.

---

## Proposed Changes

### Database Layer

#### [MODIFY] [schema.sql](file:///d:/Public-Issue-Portal/src/main/resources/schema.sql)
Add `issues` table with fields: id, title, category, description, location, status, priority, assigned_to, submitted_by, created_at, updated_at, resolution_note.

#### [NEW] data.sql
Seed a default admin user (role = ADMIN) so the portal is usable immediately.

---

### Model Layer

#### [NEW] Issue.java — `model/`
JPA entity for issues with enum-backed `status` (OPEN, IN_PROGRESS, RESOLVED, CLOSED) and `priority` (LOW, MEDIUM, HIGH, URGENT).

#### [NEW] IssueStatus.java — `model/`
Java enum: OPEN, IN_PROGRESS, RESOLVED, CLOSED

#### [NEW] IssuePriority.java — `model/`
Java enum: LOW, MEDIUM, HIGH, URGENT

#### [MODIFY] User.java — `model/`
No structural changes; role field already supports "ADMIN".

---

### Repository Layer

#### [NEW] IssueRepository.java — `repository/`
JPA repo with: `findBySubmittedBy(User)`, `findByStatus(IssueStatus)`, `findAllByOrderByCreatedAtDesc()`, `findBySubmittedByOrderByCreatedAtDesc(User)`.

---

### DTO Layer

#### [NEW] IssueSubmitDTO.java — `dto/`
Fields: title, category, description, location, contactEmail (with validation annotations).

#### [NEW] IssueUpdateDTO.java — `dto/`
Fields: status, priority, assignedTo, resolutionNote (used by admin).

---

### Service Layer

#### [NEW] IssueService.java — `service/`
Interface: `submitIssue()`, `getAllIssues()`, `getIssuesByUser()`, `getIssueById()`, `updateIssue()`, `resolveAndNotify()`.

#### [NEW] IssueServiceImpl.java — `service/`
Implements IssueService; handles persistence and optional email notification.

#### [NEW] EmailService.java — `service/`
Wraps JavaMailSender; sends resolution notification email. Disabled gracefully if mail not configured.

---

### Controller Layer

#### [MODIFY] AuthController.java — `controller/`
- Change `/` to serve `index` (landing page) instead of redirecting.
- Route post-login: ADMIN → `/admin/dashboard`, USER → `/issues`.

#### [NEW] IssueController.java — `controller/`
- `GET /issues` — user's issue tracker (authenticated)
- `GET /issues/submit` — issue submission form
- `POST /issues/submit` — handles form submit, redirects to confirmation
- `GET /issues/confirmation` — confirmation screen
- `GET /issues/{id}` — issue detail (authenticated)

#### [NEW] AdminController.java — `controller/`
- `GET /admin/dashboard` — admin dashboard with stats
- `GET /admin/issues` — all issues list with filters
- `GET /admin/issues/{id}` — issue detail + triage form
- `POST /admin/issues/{id}/update` — triage & assign
- `POST /admin/issues/{id}/resolve` — resolve + trigger notify

---

### Security Config

#### [MODIFY] SecurityConfig.java — `config/`
- Permit public routes: `/`, `/css/**`, `/js/**`, `/images/**`, `/issues/submit`, `/issues/confirmation`
- Require authentication: `/issues/**`
- Require ADMIN role: `/admin/**`
- Add role-based success handler (ADMIN → `/admin/dashboard`, USER → `/issues`)

---

### Templates (Thymeleaf)

All pages will share a **common design system**: dark gunmetal background, amber/gold accent, Sora + DM Mono fonts, card-based layout with glass-morphism effects.

#### [MODIFY] `templates/login.html` — Redesigned with new aesthetic
#### [MODIFY] `templates/register.html` — Redesigned with new aesthetic
#### [NEW] `templates/index.html` — Landing page: hero, feature highlights, CTA buttons
#### [NEW] `templates/issues/submit.html` — Multi-field issue submission form
#### [NEW] `templates/issues/confirmation.html` — Success screen with issue reference
#### [NEW] `templates/issues/tracker.html` — User's issues table with status badges
#### [NEW] `templates/issues/detail.html` — Single issue detail view
#### [NEW] `templates/admin/dashboard.html` — Stats cards + recent issues
#### [NEW] `templates/admin/issues.html` — Full issue list with filters/search
#### [NEW] `templates/admin/issue-detail.html` — Triage form + resolve button

---

### Static Assets

#### [NEW] `static/css/main.css` — Global design system (variables, typography, layout)
#### [NEW] `static/css/portal.css` — Portal-specific component styles
#### [NEW] `static/css/auth.css` — Refreshed auth page styles (replaces existing)
#### [NEW] `static/js/portal.js` — Client-side enhancements (filter, toast, etc.)

---

## Verification Plan

### Automated
- App starts without errors (Spring Boot startup check)
- Schema auto-creates `issues` table (`spring.jpa.hibernate.ddl-auto=update`)

### Manual Verification
1. Visit `http://localhost:8080/` → landing page renders
2. Click "Report an Issue" → submission form (no login needed)
3. Submit form → confirmation screen with issue ID
4. Go to `/login`, log in as user → issue tracker shows submitted issue
5. Log out, log in as admin → redirected to `/admin/dashboard`
6. Admin can view, assign, and resolve issues
7. Resolved issues show "RESOLVED" badge on user tracker
