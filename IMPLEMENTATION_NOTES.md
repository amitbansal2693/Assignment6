# Implementation Notes

## Project Structure

```
src/main/java/lv/bootcamp/shelter/
├── ShelterApplication.java              (Entry point)
├── config/
    │   ├── SecurityConfig.java              (Spring Security - custom login + HTTP Basic)
│   └── OpenApiConfig.java               (Task B - Swagger UI config)
├── controller/
│   ├── AnimalApiController.java         (REST API - /api/animals)
│   └── AnimalPageController.java        (Thymeleaf page controller)
├── dto/
│   ├── AnimalCreateRequest.java         (JSON request body for API)
│   └── AnimalResponse.java              (JSON response for API)
├── form/
│   └── AnimalForm.java                  (Form-backing object for Thymeleaf pages)
├── model/
│   ├── AdoptionDetails.java
│   ├── Animal.java
│   ├── AnimalStatus.java                (AVAILABLE / ADOPTED)
│   └── AnimalType.java                  (CAT / DOG / OTHER)
├── repository/
│   └── AnimalRepository.java            (In-memory store, pre-seeded)
└── service/
    └── AnimalService.java               (Business logic + findAllByType filter)

src/main/resources/
├── application.properties
├── templates/
│   ├── fragments/
│   │   └── nav.html                     (Bonus E - Shared nav fragment)
│   ├── index.html                       (Home page)
│   ├── animals.html                     (Animal list + filter + inline add form)
│   ├── animals-new.html                 (Standalone add-animal form)
│   ├── animal.html                      (Bonus A - Animal detail page)
│   └── login.html                       (Bonus H - Custom login page)
└── static/
    ├── index.html                       (Original static draft - kept for reference)
    ├── animals.html                     (Original static draft - kept for reference)
    ├── animals-new.html                 (Original static draft - kept for reference)
    └── images/                          (Animal photos + fallback images)
```

---

## Tasks Completed

### Task A — Thymeleaf UI (All Required Steps)

| Step | What was done |
|------|---------------|
| 1 | Uncommented `spring-boot-starter-thymeleaf` in `pom.xml` |
| 2 | Created `AnimalPageController.java` with `@Controller` + `@RequiredArgsConstructor`, injecting `AnimalService` |
| 3 | `GET /` — home page with links to list and form |
| 4 | `GET /animals` — list page showing all animals with photo, name, type, breed, age, description |
| 5 | `GET /animals/new` — form page with bound `AnimalForm` object + `AnimalType.values()` as `"types"` |
| 6 | `POST /animals` — calls service, redirects to `/animals` |
| 7 | `<nav>` with Home / All animals / Add animal links on all three pages (via shared fragment) |
| 8 | Images at consistent size: `width="300" height="200" style="object-fit: cover;"` |

### Task A Bonus Tasks

| Bonus | What was done |
|-------|---------------|
| A | `GET /animals/{id}` — detail page with all fields; 404 if absent; list page links each name |
| B | `@Valid` on POST, `BindingResult` check, `<span th:errors>` below each input |
| C | Flash message "Animal added!" via `RedirectAttributes` (PRG pattern) |
| D | `th:classappend` for `.badge-adopted` / `.badge-available` CSS classes |
| E | `templates/fragments/nav.html` with `th:fragment="nav"`; all pages use `th:replace` |
| F | Filter by type: `@RequestParam AnimalType type`, filter links (All / Cats / Dogs / Other) |
| H | Custom login page at `/login` with own styling, `?error` message handling |

### Task B — Springdoc / Swagger UI

| Step | What was done |
|------|---------------|
| 1 | Uncommented `springdoc-openapi-starter-webmvc-ui` in `pom.xml` |
| 2 | Created `OpenApiConfig.java` with `@OpenAPIDefinition` |
| 3 | Swagger UI paths permitted in SecurityConfig |
| 4 | Link to Swagger UI added in nav bar |

---

## How to Test

### Prerequisites
- Java 21
- Maven

### Run the Application

```bash
cd basic-ui-training-project
JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn spring-boot:run
```

The app starts at **http://localhost:8080**

### Demo Accounts

| Username | Password | Role |
|----------|----------|------|
| `user` | `user123` | USER (can adopt) |
| `admin` | `admin123` | ADMIN (can add animals) |

### Test Scenarios

#### 1. Anonymous browsing (no login)
- Visit http://localhost:8080 → Home page with navigation
- Visit http://localhost:8080/animals → Animal list with 300×200 images
- "Add animal" link is **hidden**
- "Adopt" buttons are **hidden**
- Filter links (All / Cats / Dogs / Other) work

#### 2. Admin login
- Go to http://localhost:8080/login (custom login page)
- Login as `admin` / `admin123` → redirects to `/animals`
- "Add animal" link visible in nav, inline form visible on list page
- Submit the form → flash message "Animal added!" appears
- Adopted animals show adoption note
- Click animal name → detail page with all info

#### 3. User login
- Login as `user` / `user123`
- "Adopt" buttons visible on AVAILABLE animals
- Click "Adopt" → redirects back to list, status updated
- "Add animal" is **hidden**

#### 4. Swagger UI (Task B)
- Visit http://localhost:8080/swagger-ui.html
- Use "Authorize" with HTTP Basic to test protected endpoints

#### 5. Validation (Bonus B)
- Login as admin, submit empty form → error messages shown below fields

#### 6. API via curl

```bash
# List all animals (public)
curl http://localhost:8080/api/animals

# Create animal (admin only)
curl -X POST http://localhost:8080/api/animals \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"name":"Milo","type":"CAT","breed":"Siamese","age":3,"description":"Friendly cat"}'

# Adopt animal (user only)
curl -X POST http://localhost:8080/api/animals/1/adopt -u user:user123
```
