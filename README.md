# 🚴 VeloApp — Portal Web & Comunitate de Ciclism

[![Maven CI Tests](https://github.com/MarcoMihalca/PAW/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/MarcoMihalca/PAW/actions/workflows/ci.yml)

**VeloApp** este un portal web de prezentare și comunitate pentru cicliștii din România, realizat în cadrul disciplinei *Programarea Aplicațiilor Web (PAW)*. Aplicația prezintă capabilitățile aplicației mobile de ciclism și oferă un modul interactiv de provocări comunitare, unde utilizatorii își pot înregistra turele și pot urmări progresul în timp real.

### Tehnologii folosite

![Java 17](https://img.shields.io/badge/Java_17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI_+_Gemini-4285F4?style=flat-square&logo=googlegemini&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL_16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white)
![Swagger / OpenAPI](https://img.shields.io/badge/Swagger_UI-85EA2D?style=flat-square&logo=swagger&logoColor=black)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white)

---

## ✨ Funcționalități principale

- **Prezentare aplicație mobilă** — catalog de funcționalități filtrabile pe categorii (`NAVIGATION`, `TELEMETRY`, `COMMUNITY`, `SAFETY`).
- **Provocări de ciclism** — căutare și filtrare după dificultate și status (`ACTIVE` / `EXPIRED`), bare de progres comunitar și termen limită.
- **Înregistrare ture** — utilizatorii autentificați adaugă kilometri, viteză medie și comentarii la provocările active.
- **Notificări în timp real (SSE)** — feed live pe pagina principală care actualizează instant statisticile comunității fără reîncărcarea paginii.
- **Panou de administrare** — gestionare provocări, funcționalități și utilizatori, accesibil doar pentru `ADMIN`.
- **Asistent AI VeloApp (Spring AI + Google Gemini)** — chat dedicat (`/assistant`, `POST /api/ai/chat`) care răspunde strict pe baza datelor reale din baza de date despre provocări, cicliști, turele înregistrate și funcționalități.
- **API REST & Swagger UI** — endpoint-uri JSON cu DTO-uri (`/api/features`, `/api/challenges`, `/api/users`, `/api/ai/chat`), erori standard `ProblemDetail` și documentație interactivă la `/swagger-ui.html`.

---

## 📸 Capturi de ecran

### Pagina principală & Feed live SSE
![Pagina principală VeloApp](docs/screenshots/home.png)

### Lista provocărilor de ciclism
![Lista provocărilor](docs/screenshots/challenges.png)

### Detalii provocare & Înregistrare ture
![Detalii provocare](docs/screenshots/challenge-detail.png)

### Panou de administrare (ADMIN)
![Panou Admin](docs/screenshots/admin.png)

---

## 🚀 Cum pornești aplicația local

### Varianta 1 — Complet cu Docker Compose (recomandat)
Ai nevoie doar de **Docker Desktop**:

```bash
# 1. Creează fișierul .env pornind de la șablon (și alege parola DB)
cp .env.example .env

# 2. Pornește baza de date PostgreSQL + backend-ul Spring Boot + frontend-ul Thymeleaf
docker compose up --build
```

> **Notă (schimbare parolă DB):** PostgreSQL setează parola doar la prima inițializare a volumului `cycling_pgdata`. Dacă modifici ulterior `DB_PASSWORD` în `.env`, rulează mai întâi `docker compose down -v` (șterge volumul vechi și reinițializează baza de date cu parola nouă), apoi `docker compose up --build`.
>
> **Notă (activare Asistent AI / Google Gemini la rulare locală):** Aplicația pornește și funcționează complet și **fără** cheie API (toate paginile, autentificarea, provocările, SSE și Swagger UI merg normal). Pentru a activa răspunsurile **Asistentului AI** (`/assistant` și `POST /api/ai/chat`) la rularea locală cu `docker compose up --build`, adaugă cheia ta gratuită din [Google AI Studio](https://aistudio.google.com/apikey) în fișierul `.env` din rădăcina proiectului:
> ```env
> GEMINI_API_KEY=cheia_ta_google_gemini
> ```
> *(Pe varianta live de pe Render, cheia este deja configurată ca variabilă de mediu — Asistentul AI funcționează direct.)*

### Varianta 2 — Dezvoltare locală cu Maven
Ai nevoie de **Docker Desktop**, **Java 17** și **Maven**:

```bash
# 1. Creează .env din .env.example și pornește doar PostgreSQL
cp .env.example .env
docker compose up -d postgres

# 2. Rulează testele automate (7 unitare + 4 de integrare, inclusiv Testcontainers)
mvn test

# 3. Pornește aplicația (migrațiile Flyway V1–V6 rulează automat)
mvn spring-boot:run
```

După pornire, aplicația este disponibilă la:
- **Portal Web (local):** http://localhost:8080
- **Swagger UI (local):** http://localhost:8080/swagger-ui.html
- **Deploy public (Render):** https://veloapp-cycling.onrender.com *(Swagger: https://veloapp-cycling.onrender.com/swagger-ui.html)*

---

## 🔐 Conturi de test

Conturile sunt create automat la prima pornire prin migrațiile Flyway (parole criptate cu BCrypt):

| Rol | Email | Username | Parolă |
| :--- | :--- | :--- | :--- |
| `ADMIN` | `marco.admin@veloapp.ro` | `admin_marco` | `admin1234` |
| `USER` | `alex.ionescu@veloapp.ro` | `alex_rider` | `client1234` |
| `USER` | `elena.radulescu@veloapp.ro` | `elena_mtb` | `client1234` |

---

## 📄 Documentație

Documentația tehnică completă și prezentarea se găsesc în folderul [`docs/`](docs/):
- [`docs/documentatie_veloapp.pdf`](docs/documentatie_veloapp.pdf)
- [`docs/prezentare_veloapp.pptx`](docs/prezentare_veloapp.pptx)
