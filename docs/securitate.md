# Arhitectura de Securitate — VeloApp (`cycling-portal`)

## 1. Mecanismul ales: Spring Security 6 — Web Session (Thymeleaf) + HTTP Basic / Session (REST & Swagger)

Aplicația folosește **Spring Security 6** ([SecurityConfig.java](../src/main/java/ro/paw/cycling/security/SecurityConfig.java)) cu o configurare coerentă atât pentru interfața web Thymeleaf, cât și pentru API-ul REST documentat cu Swagger UI:

1. **Web Session (Stateful) pentru interfața Thymeleaf:**
   - Autentificare prin formular (`/login`, parametri `email` și `password`), validată prin [CustomUserDetailsService.java](../src/main/java/ro/paw/cycling/security/CustomUserDetailsService.java) (acceptă email sau username).
   - Sesiune HTTP cu cookie `JSESSIONID`; la `/logout` sesiunea este invalidată și cookie-ul este șters.
   - **Protecție CSRF activă** pe toate formularele Thymeleaf (`th:action`).
2. **API REST (`/api/**`) & Swagger UI (`/swagger-ui.html`):**
   - Suportă atât sesiunea web activă, cât și autentificarea **HTTP Basic** (butonul **Authorize** din Swagger UI).
   - CSRF este ignorat exclusiv pe `/api/**`, iar erorile de autentificare/autorizare pe `/api/**` returnează răspunsuri standard **RFC 7807 `ProblemDetail`** (`application/problem+json` cu `401 Unauthorized` / `403 Forbidden`), fără redirect HTML către `/login`.
3. **Parole criptate cu BCrypt & zero secrete în cod:**
   - Parolele sunt stocate exclusiv ca hash **BCrypt** (`{bcrypt}$2a$10$...`, prin `PasswordEncoderFactories.createDelegatingPasswordEncoder()`).
   - La înregistrare ([UserService.java](../src/main/java/ro/paw/cycling/service/UserService.java)), parola este copiată într-un `char[]` (`CharBuffer`) și suprascrisă cu `'\0'` în blocul `finally`.
   - Toate credențialele externe (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `GEMINI_API_KEY`) sunt citite exclusiv din variabile de mediu (`.env` local ignorat de Git / Render Environment).
   - **Protecția datelor în Asistentul AI:** [CyclingAiService.java](../src/main/java/ro/paw/cycling/service/CyclingAiService.java) nu include niciodată `passwordHash` sau adresele de email ale utilizatorilor în contextul trimis către LLM.

---

## 2. Rolurile din Aplicație

| Rol în DB (`users.role`) | Autoritate Spring Security | Descriere |
| :--- | :--- | :--- |
| *(Neautentificat)* | `ROLE_ANONYMOUS` | Vizitator: explorează pagina principală, provocările (căutare, filtrare, sortare, paginare), Asistentul AI, feed-ul SSE și Swagger UI. |
| `USER` | `ROLE_USER` | Ciclist înregistrat: vizualizează turele comunității și înregistrează kilometri la provocările active. |
| `ADMIN` | `ROLE_ADMIN` | Administrator: accesează `/admin`, creează/șterge provocări și funcționalități, și vizualizează registrul complet de utilizatori (fără parole). |

### Conturi de test preconfigurate (Migrațiile `V5` + `V6`)
| Username | Email | Parolă | Rol |
| :--- | :--- | :--- | :--- |
| `admin_marco` | `marco.admin@veloapp.ro` | `admin1234` | `ADMIN` |
| `alex_rider` | `alex.ionescu@veloapp.ro` | `client1234` | `USER` |
| `elena_mtb` | `elena.radulescu@veloapp.ro` | `client1234` | `USER` |

---

## 3. Matricea de Autorizare: Resursă × Rol

Apărarea este dublă:
1. **La nivel HTTP (`SecurityConfig`):** reguli declarative prin `requestMatchers`.
2. **La nivel de metodă (`@EnableMethodSecurity` + `@PreAuthorize` în `@Service`):** a doua linie de apărare, verificată indiferent de controller.

| Metodă & Rută | Descriere | Anonim | `USER` | `ADMIN` |
| :--- | :--- | :---: | :---: | :---: |
| `GET /, /challenges, /challenges/{id}, /assistant` | Pagini publice (lista de ture pe `/challenges/{id}` cere login) | ✅ Permis | ✅ Permis | ✅ Permis |
| `GET /sse/feed` | Flux notificări live Server-Sent Events | ✅ Permis | ✅ Permis | ✅ Permis |
| `GET /swagger-ui.html`, `/v3/api-docs/**` | Documentație OpenAPI / Swagger UI | ✅ Permis | ✅ Permis | ✅ Permis |
| `GET/POST /login, /register`, `POST /logout` | Autentificare, creare cont (`USER`) și logout | ✅ Permis | ✅ Permis | ✅ Permis |
| `GET /api/features`, `GET /api/challenges` | Listare publică DTO-uri (paginare, sortare, filtrare) | ✅ 200 OK | ✅ 200 OK | ✅ 200 OK |
| `POST /api/ai/chat` | Chat Asistent AI VeloApp (strict pe date publice VeloApp) | ✅ 200 OK | ✅ 200 OK | ✅ 200 OK |
| `POST /challenges/{id}/entries` | Înregistrare tură (Thymeleaf) | ↪️ Redirect `/login` | ✅ Permis | ✅ Permis |
| `GET/POST /api/challenges/{id}/entries` | Ture comunitate (REST API) | ❌ 401 `ProblemDetail` | ✅ 200 / 201 | ✅ 200 / 201 |
| `/admin/**` | Consolă administrare Thymeleaf | ↪️ Redirect `/login` | ⛔ 403 Forbidden | ✅ Permis |
| `GET /api/users/**`, `POST/DELETE /api/challenges`, `/api/features` | Administrare prin REST API | ❌ 401 `ProblemDetail` | ⛔ 403 `ProblemDetail` | ✅ 200 / 201 / 204 |
