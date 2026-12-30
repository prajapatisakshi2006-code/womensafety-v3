# SafeRoute — Spring Boot REST API Backend (College Project Guide)

This is the enterprise **Java Spring Boot 3.3.4** backend for the **SafeRoute Women's Safety Navigation System**. It handles Emergency Contacts management, live GPS SOS distress dispatching, and safe spot geolocation services connected to the existing Supabase PostgreSQL database.

---

## 🏛️ System Architecture

```text
SafeRoute Frontend (HTML5 / Leaflet / JS)
        │
        ├── Direct Supabase Client (Auth & Offline LocalStorage Fallback)
        │
        └── REST API HTTP Requests (JSON)
                │
                ▼
┌────────────────────────────────────────────────────────┐
│             Spring Boot REST Backend (:8080)           │
│                                                        │
│  [Controller Layer]                                    │
│   • EmergencyContactController   (/api/contacts)       │
│   • SosAlertController           (/api/sos/alerts)     │
│   • SafeSpotController           (/api/safespots)      │
│   • HealthController             (/api/health)         │
│                                                        │
│  [Service Layer - Business Logic]                      │
│   • EmergencyContactService (validation & sync)        │
│   • SosAlertService         (alert dispatch & logging) │
│   • SafeSpotService         (Haversine Geo-distance)   │
│                                                        │
│  [Repository Layer - Spring Data JPA]                  │
│   • EmergencyContactRepository                         │
│   • SosEventRepository                                 │
│   • SafeSpotRepository                                 │
│   • ProfileRepository                                  │
└───────────────────────┬────────────────────────────────┘
                        │ JDBC (HikariCP Pool)
                        ▼
┌────────────────────────────────────────────────────────┐
│             Supabase PostgreSQL Database               │
│   • public.profiles                                    │
│   • public.emergency_contacts                          │
│   • public.sos_events                                  │
│   • public.safe_spots                                  │
└────────────────────────────────────────────────────────┘
```

---

## 🚀 How to Run the Backend in VS Code

### Prerequisites
- **Java**: JDK 17, 21, or 24 installed (`java -version`).
- **Maven**: Included via `mvnw.cmd` wrapper (no manual installation needed!).

### Option 1: Run via Terminal (Easiest)

1. Open VS Code terminal in the `backend` folder:
   ```powershell
   cd backend
   ```

2. **For Local Offline Demo (Recommended for quick testing & offline Viva):**
   ```powershell
   .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
   ```
   *(Pre-loads sample police helpdesks, hospitals, and demo contacts in memory)*

3. **For Live Supabase PostgreSQL Connection:**
   Set your Supabase database password in your terminal:
   ```powershell
   $env:SPRING_DATASOURCE_PASSWORD="your-supabase-db-password"
   .\mvnw.cmd spring-boot:run
   ```

### Option 2: Run via VS Code Spring Boot Dashboard
1. Open the project folder in VS Code.
2. In the left activity bar, click the **Spring Boot Dashboard** icon (leaf icon).
3. Right-click `SafeRouteApplication` and click **Run** or **Debug**.

---

## 📖 Interactive API Documentation (Swagger UI)

Once the backend is running, open your browser to:
👉 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

You can test all endpoints directly in Swagger with interactive "Try it out" buttons!

Also visit the **Visual Control Center**:
👉 Open `backend-test.html` in your browser.

---

## 📡 REST API Reference

### 1. Emergency Contacts (`/api/contacts`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/contacts` | List all contacts (or filter by `?userId=UUID`) |
| `GET` | `/api/contacts/{id}` | Get contact by ID |
| `POST` | `/api/contacts` | Add new emergency contact (validated) |
| `PUT` | `/api/contacts/{id}` | Update existing contact |
| `DELETE` | `/api/contacts/{id}` | Delete emergency contact |

#### Sample Request (`POST /api/contacts`):
```json
{
  "name": "Sister (Emergency)",
  "phone": "+919876543210"
}
```

---

### 2. Emergency SOS Alerts (`/api/sos`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/sos/alerts` | Dispatches live GPS distress coordinates to PostgreSQL |
| `GET` | `/api/sos/alerts` | List all SOS distress history |
| `GET` | `/api/sos/alerts/recent?hours=24` | Get alerts from last 24 hours |
| `GET` | `/api/sos/alerts/{id}` | Get single alert details |

#### Sample Request (`POST /api/sos/alerts`):
```json
{
  "lat": 28.6194,
  "lng": 77.2132
}
```

#### Sample Response:
```json
{
  "success": true,
  "message": "SOS alert dispatched successfully",
  "data": {
    "id": 1,
    "lat": 28.6194,
    "lng": 77.2132,
    "status": "ACTIVE_EMERGENCY_DISPATCH",
    "googleMapsLink": "https://maps.google.com/?q=28.619400,77.213200",
    "contactsNotifiedCount": 2,
    "dispatchMessage": "EMERGENCY DISPATCH TRIGGERED: Distress coordinates logged to cloud."
  }
}
```

---

### 3. Safe Spots & Havens (`/api/safespots`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/safespots` | List all safe spots (optional `?type=police` or `hospital`) |
| `GET` | `/api/safespots/nearby?lat=...&lng=...&radiusKm=25` | **Haversine Geo-Search**: Returns nearest police desks & hospitals sorted by distance |
| `POST` | `/api/safespots` | Add safe haven spot |
| `PUT` | `/api/safespots/{id}` | Update spot |
| `DELETE` | `/api/safespots/{id}` | Remove safe spot |

---

### 4. System Health & Viva Info (`/api/health`, `/api/info`)
- `GET /api/health`: Health status & PostgreSQL live connectivity check.
- `GET /api/info`: Technology stack metadata for project presentation.

---

## 🔒 Security & Supabase Compatibility

- **Zero Schema Disruption**: `spring.jpa.hibernate.ddl-auto=none` is used in production mode. This guarantees Hibernate will **never** drop, alter, or duplicate tables, maintaining existing Row-Level-Security (RLS) policies and triggers (`handle_new_user`).
- **Externalized Credentials**: Database passwords are never hardcoded; they are passed via environment variables or `.env`.
- **CORS Configured**: Allows cross-origin requests from VS Code Live Server (`5500`), Capacitor mobile apps, and local browsers.

---

## 🎓 College Viva & Defense Questions

| Question | Strong Technical Answer |
| :--- | :--- |
| **Why use Spring Boot with Supabase?** | Supabase provides managed PostgreSQL and Auth, while Spring Boot provides a robust, decoupled enterprise REST API layer for business logic, custom geocoding calculations, validation, and third-party alert integrations. |
| **How does nearby safe haven calculation work?** | In `SafeSpotService`, we implement the **Haversine Formula** to calculate great-circle distances over Earth's curvature between user coordinates and verified safety spots, sorting them in $O(n \log n)$ time. |
| **How did you prevent Hibernate from breaking Supabase?** | By setting `spring.jpa.hibernate.ddl-auto=none`, JPA maps directly to the existing Supabase tables without modifying constraints, triggers, or row-level-security policies. |
| **What happens if the backend is down?** | The frontend uses dual-sync architecture (`backend-api.js` + `auth.js`). If the Spring Boot service is offline, the app seamlessly falls back to offline `localStorage` and direct Supabase auth without throwing user-facing errors. |
