# Citizen Complaint Management System

Citizen Complaint Management System is a full-stack web application that allows citizens to report public issues (such as potholes, damaged roads, faulty streetlights, garbage overflow, and water leaks) directly to local authorities. It is built using Java Spring Boot on the backend and React on the frontend.

The system uses Google Gemini AI to automatically assign the complaint to the right department based on the description, detects duplicate reports in the same area, stores photo evidence using Cloudinary, and verifies user mobile numbers with SMS OTP.

---

## Live Demo

- **Frontend:** https://citizen-complaints.vercel.app
- **Swagger UI:** https://citizen-complaint-9o0c.onrender.com/swagger-ui.html

---

## How It Works

- A citizen logs in with an OTP-verified phone number, selects their area, describes the issue, and uploads a photo.
- Gemini AI reads the problem description, automatically assigns it to the appropriate department (such as Roads, Water, Electricity, or Sanitation), and groups nearby duplicate reports into a single incident.
- The complaint is assigned to the on-duty field officer responsible for that department and area.
- The officer inspects the site, updates the status to `IN_PROGRESS`, and marks it `RESOLVED` with work notes once completed.
- The citizen checks complaint status and officer updates on their dashboard.
- The admin views dashboard statistics and analytics charts across departments and areas.

---

## User Roles

- **Citizen**: Submits complaints with photos and location details, tracks live progress, and reads officer updates.
- **Officer**: Views complaints assigned to their department and area, inspects the site, updates status (`PENDING` -> `IN_PROGRESS` -> `RESOLVED`), and submits work remarks.
- **Admin**: Monitors live dashboard statistics (total complaints, resolution rates, and department performance), assigns tasks, and manages accounts and areas.

---

## Tech Stack

### Frontend
- React
- Vite
- Tailwind CSS
- Axios
- Recharts
- Lucide React

### Backend
- Java 17 and Spring Boot 3.4
- Spring Security (JWT & Cookies)
- Spring Data JPA
- Google Gemini AI
- Lombok
- Swagger / OpenAPI

### Database, Testing & DevOps
- PostgreSQL (Neon Cloud)
- Cloudinary
- 2Factor.in SMS API
- JUnit 5 & Mockito
- Docker & Docker Compose
- GitHub Actions

---

## Running Locally

### Requirements
- Java 17
- Node.js 22+
- PostgreSQL database
- Keys for Google Gemini AI, Cloudinary, and 2Factor.in SMS

### Backend (`ccms-backend`)
Set the environment variables defined in `ccms-backend/src/main/resources/application.yaml` (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `GEMINI_API_KEY`, `JWT_SECRET`, `API_KEY`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_FIRSTNAME`, `ADMIN_LASTNAME`, `ADMIN_PHONE`, `ADMIN_ADDRESS`) and run:

```bash
cd ccms-backend
./mvnw spring-boot:run
```

API docs once running:
- Swagger UI: `http://localhost:8090/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8090/v3/api-docs`

### Frontend (`ccms-frontend`)
Create `ccms-frontend/.env` using `ccms-frontend/.env.example` (`API_BASE_URL`, `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_UPLOAD_PRESET`) and run:

```bash
cd ccms-frontend
npm install
npm run dev
```

### Docker Compose
```bash
docker compose up --build
```

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8090`

---

## Tests

```bash
cd ccms-backend
./mvnw test
```

```bash
cd ccms-frontend
npm run lint
npm run build
```
