# Arhitectura de Securitate — Cycling Portal (P4)

## 1. Mecanismul ales: Autentificare Stateless cu **JWT (JSON Web Token)**

Pentru platforma web de prezentare și comunitate a aplicației mobile de ciclism am ales **autentificarea bazată pe token-uri JWT (`OAuth2 Resource Server` cu `HMAC-SHA256`)**, din următoarele motive:
1. **Comunicare asincronă (REST API + JavaScript `fetch`):** Frontend-ul comunică asincron cu backend-ul Spring Boot prin cereri HTTP REST, atașând explicit header-ul `Authorization: Bearer <token>`.
2. **Compatibilitate directă cu Aplicația Mobilă de Ciclism:** Aceleași endpoint-uri REST (`/api/**`) pot fi consumate atât de portalul web, cât și direct de aplicația mobilă de ciclism (care nu folosește sesiuni/cookie-uri de browser).
3. **Stateless (`SessionCreationPolicy.STATELESS`):** Serverul nu păstrează sesiuni în memorie (`JSESSIONID`); identitatea (`sub` = email) și rolurile (`roles`) sunt verificate criptografic la fiecare cerere prin semnătura `HMAC-SHA256`.
4. **Protecție parolă în RAM (`char[]`):** În `LoginRequestDto` și `RegisterRequestDto`, parola este preluată ca `char[]` și suprascrisă imediat cu `'\0'` în blocul `finally`, fără a aștepta Garbage Collector-ul, iar în PostgreSQL este stocată exclusiv ca hash **BCrypt** (`{bcrypt}$2a$10$...`).

---

## 2. Rolurile din Aplicație

| Rol în DB (`users.role`) | Autoritate Spring Security | Descriere |
| :--- | :--- | :--- |
| *(Neautentificat)* | `ROLE_ANONYMOUS` | Vizitator care explorează pagina de prezentare a aplicației mobile și lista de trasee/provocări. |
| `USER` | `ROLE_USER` | Ciclist înregistrat în aplicație; își poate vedea profilul, poate vedea turele altor cicliști și poate înregistra kilometri la provocările active. |
| `ADMIN` | `ROLE_ADMIN` | Administratorul platformei; poate adăuga/șterge funcționalități ale aplicației mobile, crea/șterge provocări de ciclism și vizualiza toți utilizatorii. |

### Conturi de test preconfigurate (Migrarea `V5` + `V6`)
| Username | Email | Parolă | Rol |
| :--- | :--- | :--- | :--- |
| `admin_marco` | `marco.admin@veloapp.ro` | `admin1234` | `ADMIN` |
| `alex_rider` | `alex.ionescu@veloapp.ro` | `client1234` | `USER` |
| `elena_mtb` | `elena.radulescu@veloapp.ro` | `client1234` | `USER` |

---

## 3. Matricea de Autorizare: Resursă × Rol → Permis / Interzis

Apărarea este dublă:
1. **În filtrul HTTP (`SecurityConfig`):** reguli pe URL (`requestMatchers`).
2. **La nivel de metodă (`@PreAuthorize` în `@Service`):** a doua linie de apărare.

| Metodă & Rută API | Descriere | Anonim (fără token) | Ciclist (`USER`) | Administrator (`ADMIN`) |
| :--- | :--- | :---: | :---: | :---: |
| `GET /api` | Indexul rutelor API | ✅ **Permis (200)** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `POST /api/auth/login` | Autentificare și obținere JWT | ✅ **Permis (200)** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `POST /api/auth/register` | Înregistrare cont nou (`USER`) | ✅ **Permis (201)** | ✅ **Permis (201)** | ✅ **Permis (201)** |
| `GET /api/features` | Lista funcționalităților aplicației mobile | ✅ **Permis (200)** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `GET /api/challenges` | Lista și căutarea provocărilor de ciclism | ✅ **Permis (200)** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `GET /api/auth/me` | Datele utilizatorului curent din JWT | ❌ **401 Unauthorized** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `GET /api/challenges/{id}/entries` | Vizualizare ture înregistrate la provocare | ❌ **401 Unauthorized** | ✅ **Permis (200)** | ✅ **Permis (200)** |
| `POST /api/challenges/{id}/entries` | Înregistrare kilometri la o provocare activă | ❌ **401 Unauthorized** | ✅ **Permis (201)** | ✅ **Permis (201)** |
| `GET /api/users` | Lista tuturor utilizatorilor din DB | ❌ **401 Unauthorized** | ⛔ **403 Forbidden** | ✅ **Permis (200)** |
| `POST /api/challenges` | Creare provocare nouă de ciclism | ❌ **401 Unauthorized** | ⛔ **403 Forbidden** | ✅ **Permis (201)** |
| `DELETE /api/challenges/{id}` | Ștergere provocare de ciclism | ❌ **401 Unauthorized** | ⛔ **403 Forbidden** | ✅ **Permis (204)** |
| `POST /api/features` | Adăugare funcționalitate aplicație mobilă | ❌ **401 Unauthorized** | ⛔ **403 Forbidden** | ✅ **Permis (201)** |
| `DELETE /api/features/{id}` | Ștergere funcționalitate aplicație mobilă | ❌ **401 Unauthorized** | ⛔ **403 Forbidden** | ✅ **Permis (204)** |
