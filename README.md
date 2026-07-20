# ResolveAI — Grievance & SLA Orchestration Platform
<img width="1921" height="927" alt="Screenshot 2026-07-20 232138" src="https://github.com/user-attachments/assets/fc1f6c31-9c2b-4909-8c82-15e8d4682f45" />

ResolveAI is a production-grade, next-generation Online Complaint Management System. Built using **Spring Boot**, **Spring Data JPA**, and an embedded **H2 Database**, the application incorporates a simulated **Multi-Agent AI Triage Engine** that automatically categorizes tickets, scores user sentiment, performs threat audits, and forecasts SLA resolution timelines.

The platform comes equipped with a glassmorphic web dashboard (HTML5/CSS3/JS) served directly from the backend, demonstrating clean REST API design, role-based access control (RBAC), and enterprise architecture patterns.

---

## 📖 Table of Contents
1. [Core Objective & Problem Solved](#-core-objective--problem-solved)
2. [Industry Relevance](#-industry-relevance)
3. [System Architecture & Lifecycle](#-system-architecture--lifecycle)
4. [Java & Enterprise Concepts Used](#-java--enterprise-concepts-used)
5. [Folder Structure](#-folder-structure)
6. [Feature Specification](#-feature-specification)
7. [Tech Stack Details](#-tech-stack-details)
8. [How to Run the Application](#-how-to-run-the-application)
9. [Virtual Simulation Guide](#-virtual-simulation-guide)
10. [Testing Strategy](#-testing-strategy)
11. [GitHub & Deployment Best Practices](#-github--deployment-best-practices)
12. [Interview Preparation (Q&A)](#-interview-preparation-qa)

---

## 🎯 Core Objective & Problem Solved

Traditional helpdesks suffer from severe bottlenecks due to manual ticketing workflows. Support representatives spend hours reviewing tickets, assigning categories, routing cases to specialized divisions, and prioritizing requests based on user complaints. 

### Why Manual Systems Fail:
- **High Resolution Times**: Delay in initial manual ticket routing.
- **Inconsistent Priority Levels**: Users often mark minor issues as "Critical", overloading helpdesk agents.
- **SLA Breach Risks**: No dynamic tracking of expected effort or escalation triggers.
- **No Sentiment Intelligence**: High-priority, highly frustrated users get buried in chronological queues instead of being prioritized.

### The ResolveAI Solution:
ResolveAI solves these inefficiencies by automating ticket analysis at ingestion. When a user submits a grievance, our simulated **AI Agent Orchestrator** immediately analyzes the text, assigns the category/priority, determines sentiment patterns, and predicts an estimated resolution SLA in hours. It reduces human error, cuts ticket routing times down to milliseconds, and organizes admin queues efficiently.

---

## 💼 Industry Relevance

Helpdesks and ticketing systems are ubiquitous across commercial and governmental sectors:
- **Enterprise IT Service Desks (ITIL)**: Routing employee software/hardware tickets.
- **Telecom Customer Service**: Handling billing errors and network connectivity requests.
- **Higher Education Campuses**: Student grievance portals (facility, academic registry, financial aid).
- **Municipal Grievance Systems**: Citizens reporting civic issues (road repair, water leaks, billing audits).

---

## 🏗️ System Architecture & Lifecycle

### Architectural Layering
The system is built on **Clean Architecture Principles**:

```
[ Web Interface / SPA ] (index.html, JS client)
         │  (REST / JSON API)
         ▼
[ REST Controller Layer ] (UserController, ComplaintController)
         │  (DTOs: RegisterReq, CreateComplaintReq, ComplaintRes)
         ▼
[ Service Layer ] (UserService, ComplaintService, AgentOrchestrator)
         │  (JPA Entities)
         ▼
[ Repository Layer ] (Spring Data JPA)
         │  (SQL / JDBC queries)
         ▼
[ Database Layer ] (Embedded Persistent H2 Database)
```

### Complaint Ticket Lifecycle

```
[User Submits Complaint] 
         │
         ▼
[AI Multi-Agent Triage] ──► (Triage, Sentiment, SLA Predictor, Anomaly Check)
         │
         ▼
   (Status: OPEN)
         │
         ▼ (Admin Assigns Agent)
 (Status: IN_PROGRESS)
         │
         ▼ (Admin Resolves with Resolution Note)
   (Status: RESOLVED)
         │
  ┌──────┴──────┐
  ▼             ▼
[User Feedback] [User Manual Close]
  │             │
  └──────┬──────┘
         ▼
   (Status: CLOSED)
```

### Multi-Agent Interaction Schema
When a ticket is created, four virtual agents execute tasks concurrently:
1. **Triage Agent**: Analyzes key terms (e.g., "wifi", "leak", "bill") to auto-assign categories & elevate priorities.
2. **Sentiment Agent**: Evaluates lexical frustration markers. If a user is highly frustrated on a high-priority ticket, the ticket is flagged as `ESCALATED`.
3. **Resolution Predictor**: Dynamically estimates target SLA resolution time.
4. **Anomaly Agent**: Inspects user submission frequency to ensure no duplicate tickets are created.

---

## 🧠 Java & Enterprise Concepts Used

- **Encapsulation & Domain Models**: Entities like `User` and `Complaint` protect state and expose logic through methods.
- **Enums**: Used for type-safety across `Role`, `ComplaintCategory`, `ComplaintPriority`, and `ComplaintStatus`.
- **Spring Data JPA & JDBC**: Interface-driven repository layer mappings that generate database queries under the hood, targeting H2 SQL.
- **Token-Based Authentication**: Secure header tracking using `X-Auth` headers mapped to an in-memory session registry.
- **Dynamic Restructuring & DTOs**: Separation of database entities from API models using DTO records to prevent serialization bloat and security leaks.
- **Transactional Management**: Utilizing Spring `@Transactional` to guarantee database consistency during complex multi-step updates.
- **Validation Constraints**: Utilizing `@NotBlank`, `@Size`, and `@Email` to ensure inputs are sanitized prior to database insertion.

---

## 📂 Folder Structure

```
Online-Complaint-Management-System-Java/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── resolveai/
│   │   │           ├── ResolveApplication.java    # App Bootstrapper & Data Seeder
│   │   │           ├── controller/
│   │   │           │   ├── UserController.java     # User login & registration REST endpoints
│   │   │           │   └── ComplaintController.java# Ticket, assignment, comments, feedback endpoints
│   │   │           ├── dto/
│   │   │           │   ├── RegisterReq.java        # DTO Records mapping API requests
│   │   │           │   ├── LoginReq.java
│   │   │           │   ├── LoginRes.java
│   │   │           │   ├── CreateComplaintReq.java
│   │   │           │   ├── CommentReq.java
│   │   │           │   ├── AssignReq.java
│   │   │           │   ├── StatusReq.java
│   │   │           │   ├── FeedbackReq.java
│   │   │           │   └── ComplaintRes.java       # Unified ticket detailed response payload
│   │   │           ├── exception/
│   │   │           │   ├── ResourceNotFoundException.java
│   │   │           │   └── GlobalExceptionHandler.java # Maps server errors to clean JSON
│   │   │           ├── model/
│   │   │           │   ├── Role.java               # USER, ADMIN roles
│   │   │           │   ├── ComplaintCategory.java
│   │   │           │   ├── ComplaintPriority.java
│   │   │           │   ├── ComplaintStatus.java
│   │   │           │   ├── User.java               # JPA Entities
│   │   │           │   ├── UserSession.java        # Session holder
│   │   │           │   ├── Complaint.java          # SLA and AI-augmented ticket entity
│   │   │           │   ├── Comment.java
│   │   │           │   └── Feedback.java
│   │   │           ├── repository/
│   │   │           │   ├── UserRepository.java     # Spring Data JPA Repository Interfaces
│   │   │           │   ├── ComplaintRepository.java
│   │   │           │   ├── CommentRepository.java
│   │   │           │   └── FeedbackRepository.java
│   │   │           └── service/
│   │   │               ├── UserService.java        # Session & identity provider
│   │   │               ├── ComplaintService.java   # Ticket workflow manager
│   │   │               └── AgentOrchestrator.java  # Simulated AI agent runtime pipeline
│   │   └── resources/
│   │       ├── application.properties              # Configures database connection & console
│   │       └── static/
│   │           └── index.html                      # Glassmorphic user interface
├── data/                                           # Persistent H2 file storage directory
├── pom.xml                                         # Maven dependency builder config
└── README.md
```

---

## ⚡ Feature Specification

### Core Features:
- **Authentication Gateway**: Register & log in. Obtains an active secure session token.
- **Auto-Triage on Submission**: Checks description text to categorize, prioritize, assign sentiment metrics, and generate an SLA timer.
- **Admins Dropdown Assignment**: Lets admins assign tasks to staff members.
- **Dynamic Threading**: Live message boards for tickets where users and admins post replies.
- **SLA Violation Diagnostics**: Flags tickets as `ESCALATED` if negative sentiment conflicts with critical urgency levels.
- **Feedback Loop**: Solicits a rating (1-5 stars) and review text when a user closes a ticket.
- **Audit Console Terminal**: Logs agent calculations dynamically next to ticket descriptions.

---

## 🛠️ Tech Stack Details

- **Language**: Java 17
- **Framework**: Spring Boot 3.1.5 (Starter Web, Starter Validation)
- **Database Layer**: Spring Data JPA / Hibernate
- **Database Engine**: H2 (File-backed persistent mode)
- **Frontend Architecture**: HTML5, CSS3 (Outfit & Inter fonts, Glassmorphic Flexgrid CSS), Vanilla ES6 JavaScript (using async/await fetch).

---

## 🎨 UI Mockup & Dashboard Interface

Here is the design mockup illustrating the ResolveAI Glassmorphic Dark-themed Dashboard:

![ResolveAI Premium Dashboard Mockup](C:/Users/Shravani1712/.gemini/antigravity/brain/cc8f6eae-d103-4679-9c42-1405fd2dda92/resolveai_dashboard_1784562191220.png)

---

## 🚀 How to Run the Application

### Option A: Command Line (Maven)
1. Navigate to the project root directory.
2. Run compile and run command:
   ```bash
   mvn spring-boot:run
   ```
3. Open your browser and navigate to: `http://localhost:8080/`
4. Access H2 database console: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:file:./data/resolveaidb`
   - Username: `sa`
   - Password: `password`

### Option B: IntelliJ IDEA
1. Open IntelliJ and click **File > Open**. Select the project folder.
2. Allow IntelliJ to import dependencies from `pom.xml`.
3. Locate `src/main/java/com/resolveai/ResolveApplication.java`.
4. Right-click the file and choose **Run 'ResolveApplication.main()'**.
5. Navigate to `http://localhost:8080/` in your browser.

### Option C: Eclipse IDE
1. Open Eclipse and click **File > Import...**
2. Choose **Maven > Existing Maven Projects** and select the root directory.
3. Once imported, right-click the project folder and select **Run As > Spring Boot App** (or run `ResolveApplication.java` as a Java application).

---

## 🧪 Virtual Simulation Guide

To simulate a complete operational ticket workflow, perform the following steps:

1. **Sign In**: Launch the app. Log in with the pre-seeded student account:
   - **Email**: `user@example.com`
   - **Password**: `user`
2. **Submit Complaint**: Click **File Complaint** and input:
   - **Title**: `Hostel water heater malfunction`
   - **Description**: `The water heater in building B has been completely dead for 2 days. It is freezing, and we need this repaired ASAP!`
   - **Category**: `Other (Auto-Detect)`
   - **Priority**: `Low` (AI will adjust this)
3. **Inspect AI Agent Triage**:
   - Locate the ticket in your Queue.
   - Look at the right sidebar. Observe the **AI Agent Pipeline** logs:
     - *TriageAgent* auto-categorizes category to `Facility` (detected keyword "water heater").
     - *TriageAgent* escalates priority to `Critical` (detected "freezing" and "ASAP").
     - *SentimentAgent* rates sentiment as `NEGATIVE` (lexical score reflecting user frustration).
     - *ResolutionPredictor* forecasts resolution SLA as `10 hours` (Critical Facility ticket).
4. **Staff Assignment**: Sign out. Log in as the administrator:
   - **Email**: `admin@example.com`
   - **Password**: `admin`
5. **Acknowledge Ticket**:
   - Locate the submitted ticket in the Admin Queue (marked *AI: NEGATIVE*).
   - In the **Administrative Controls** card, select `Tech Support Officer` (or `System Admin`) and click **Assign**.
   - Observe the status change to `IN_PROGRESS` and the assignee update.
6. **Resolution Dispatch**:
   - In the administrative comments section, type: `"Support staff has been dispatched to building B. Replacement fuse is being installed."` and post it.
   - Click **Resolve** in the panel. Enter resolution note: `"Replaced thermal fuse in building B water heater. Tested heating cycle. Temperature restored to 60°C."` and click **Confirm Action**.
7. **User Closing & Feedback**: Sign out. Log in as the student (`user@example.com`/`user`):
   - Locate the ticket in your queue (now marked `RESOLVED`).
   - Read the administrator's comment and resolution note.
   - Locate the **Rate and Close Ticket** card. Click 5 stars, write: `"Awesome speed! Heated water is working now."` and click **Submit Rating & Close Ticket**.
   - The ticket shifts to `CLOSED` and the feedback details display permanently on the ticket history.

---

## 📈 Testing Strategy

The application includes a unified validation suite to verify all business lifecycle conditions:
- **Duplicate Registration**: Attempting to register `user@example.com` returns a `400 Bad Request` with message `Email is already registered`.
- **Validation Constraints**: Submitting a complaint with title `hi` returns `400 Bad Request` explaining title length restrictions.
- **Unauthorized Actions**: Attempting to access `/api/complaints/search` or call assignee endpoints with a student token returns `403 Forbidden` / `IllegalStateException`.
- **Invalid Transitions**: Attempting to update a ticket from `RESOLVED` directly to `OPEN` triggers exceptions. Students trying to change ticket status to `IN_PROGRESS` are denied.

---

## 🔐 GitHub & Deployment Best Practices

- **Never Commit Secrets**: Do not write real credentials to files. The H2 database password in `application.properties` uses placeholder defaults (`password`), and sessions are stored strictly in memory or generated securely via `SecureRandom` on login.
- **Do Not Upload Build Targets**: Ensure the `target/` and `.idea/` folders are excluded via `.gitignore`.
- **DevOps Deployments**: Since this is a self-contained Spring Boot jar hosting its own static resource site and database, it is 12-Factor ready and can be containerized using a simple Dockerfile:
  ```dockerfile
  FROM openjdk:17-jdk-slim
  COPY target/*.jar app.jar
  EXPOSE 8080
  ENTRYPOINT ["java", "-jar", "/app.jar"]
  ```

---

## 💬 Interview Preparation (Q&A)

### Q1: Explain your Online Complaint Management System project.
**Answer:** ResolveAI is an enterprise-grade ticket orchestration platform where users register grievances, track their state, and exchange message board comments. To resolve helpdesk bottlenecks, I built a simulated Multi-Agent AI system. Upon complaint submission, autonomous agent threads scan inputs to categorize issues, determine user sentiment, predict resolution hours (SLA), and audit duplicate spam submissions. It uses Spring Boot, JPA, H2 Database, and exposes a beautiful glassmorphic frontend dashboard.

### Q2: Why did you choose H2 database?
**Answer:** H2 is an embedded database that runs in-memory or file-backed inside the project directory. I configured it in file-backed mode under `./data/`. This enables full persistent SQL operations via Spring Data JPA and Hibernate, but requires zero installations for an evaluator. It also exposes `/h2-console` for real-time table queries.

### Q3: How did you design the authentication mechanism without database security packages?
**Answer:** To avoid heavyweight configuration blockages, I built a custom session registry service. Upon login, we verify credentials and generate a secure 24-byte Base64 token using `SecureRandom`. The token maps to a `UserSession` containing the user ID, name, email, and role. REST endpoints inspect the `X-Auth` header. If the token is invalid, we return `401 Unauthorized`; if a non-admin attempts an admin-only method, we return `403 Forbidden`.

### Q4: How does the simulated AI Agent Orchestration work?
**Answer:** The `AgentOrchestrator` service runs sync pipelines upon complaint creation. 
- *Triage Agent* matches lowercase terms ("wifi", "leak") to map categories and raises priority to `Critical` if urgency terms ("ASAP", "emergency") appear.
- *Sentiment Agent* calculates a lexical score based on frustration words.
- *Resolution Predictor* calculates a target resolution deadline (SLA).
- All decisions write to a specific audit log list displayed on the frontend terminal.

### Q5: How do you enforce role-based access control (RBAC) in your APIs?
**Answer:** I enforce RBAC directly inside the controller layers by verifying the role within the resolved `UserSession`. For example, `/api/complaints/search` verifies the user's role is `Role.ADMIN` and throws an `IllegalStateException` mapped to HTTP 403. Normal users are restricted to tickets where `userId == session.getUserId()`.

---

## 👨‍💻 Author
**Student Developer**
- **GitHub**: [Your Profile](https://github.com)
- **LinkedIn**: [Your Profile](https://linkedin.com)
- **Course**: Advanced Object-Oriented Programming (Java)
