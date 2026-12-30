# 📌 Note Importante pentru Prezentarea la Profesor (PAW)

Acest fișier păstrează ideile tehnice cheie pe care să le menționezi la susținerea proiectului:

---

### 1. Separarea responsabilităților între Flyway și JPA/Hibernate (`ddl-auto: validate` vs `ddl-auto: update`)
* **Flyway (Flyway DB)** creează și versionează tabelele prin scripturi SQL separate (`V1__...` până la `V5__...` în `src/main/resources/db/migration/`).
* **Cu ce ajută migrațiile Flyway:**
  1. **Menține istoricul versiunilor bazei de date (`flyway_schema_history`):** Flyway creează automat în PostgreSQL tabela `flyway_schema_history`, unde salvează ce versiuni (`V1`..`V5`) au fost rulate, când au fost aplicate și un *checksum* (amprentă) al fiecărui fișier SQL, prevenind modificarea accidentală a migrațiilor deja aplicate.
  2. **Reproductibilitate 100% automată (fără scripturi rulate manual):** Oricine descarcă proiectul (coleg, profesor, server) și pornește aplicația Spring Boot primește automat exact aceeași structură de tabele și date inițiale (`V1` -> `V5`), rulate în ordinea corectă, fără a executa scripturi manual în pgAdmin.
  3. **Evoluție fără pierdere de date (când adăugăm tabele sau coloane noi):** Dacă adăugăm ulterior un fișier `V6__...sql`, la repornire Flyway verifică `flyway_schema_history`, vede că `V1`..`V5` sunt deja aplicate, le sare și execută **doar `V6`**, păstrând toate datele existente intacte.
  4. **Control mult mai bun (`ddl-auto: validate` vs `hibernate.ddl-auto: update`):**
     * Cu **`hibernate.ddl-auto: update`** (folosit des în proiecte școlare simple), Hibernate încearcă să ghicească și să modifice singur tabelele — nu creează indecși optimizați (`CREATE INDEX`), nu gestionează constrângeri complexe (`ON DELETE CASCADE`) sau populări de date și este interzis în producție deoarece poate corupe schema.
     * Cu **`Flyway` + `spring.jpa.hibernate.ddl-auto: validate`**, avem control 100% asupra SQL-ului în fișierele Flyway, iar Hibernate doar **validează la pornirea aplicației** că entitățile Java (`@Entity`) se potrivesc 100% cu schema reală din PostgreSQL (aruncând eroare imediat la startup dacă o coloană din Java nu corespunde cu cea din DB).

---

### 2. Utilizarea DTO-urilor (Data Transfer Objects) pentru Securitate și Decuplare
* Nu am expus niciodată direct entitățile JPA (`@Entity`) în răspunsurile JSON ale serviciilor REST, ci am creat **DTO-uri** dedicate (`UserSummaryDto`, `AppFeatureDto`, `CyclingChallengeDto`, `ChallengeEntryDto`) folosind `record`-uri Java imutabile.
* **Motivul 1 (Securitate):** Previne expunerea datelor private/sensibile în JSON — de exemplu, `UserSummaryDto` expune doar `id`, `username`, `email`, `firstName`, `lastName` și `role`, ascunzând complet câmpul **`passwordHash`** din entitatea `User`.
* **Motivul 2 (Arhitectură & Performanță):** Aplatizează relațiile dintre entități (`@ManyToOne` / `@OneToMany`), evitând buclele infinite la serializarea JSON și erorile de tip `LazyInitializationException` (având `spring.jpa.open-in-view: false`).

---

### 3. Dependency Injection (DI) în Spring Boot — Cum și în ce fel l-am folosit
* Am folosit **Constructor-based Dependency Injection** (injectarea dependențelor prin constructor), care este practica oficială recomandată de echipa Spring (în locul adnotării `@Autowired` pusă direct pe câmpuri):
  * În stratul **Service** (`UserService`, `AppFeatureService`, `CyclingChallengeService` adnotate cu `@Service`), am declarat repository-urile ca atribute `private final` și le-am injectat prin constructorul clasei.
  * În stratul **Controller** (`UserController`, `AppFeatureController`, `CyclingChallengeController` adnotate cu `@RestController`), am declarat serviciile ca atribute `private final` și le-am injectat tot prin constructor.
* **De ce prin constructor?**
  1. Câmpurile pot fi declarate **`final`** (imutabilitate — referința nu mai poate fi schimbată după instanțiere).
  2. Garantează că un obiect `@Service` sau `@RestController` nu poate fi creat fără toate dependențele sale (previne `NullPointerException`).
  3. Permite testarea unitară ușoară (se pot pasa mock-uri direct în constructor).

---

### 4. Comunicare Asincronă Frontend <-> Backend (JavaScript + REST API)
* Frontend-ul va consuma serviciile REST în mod **asincron** (folosind JavaScript `async/await` și `fetch` API către endpoint-urile `/api/features`, `/api/challenges`, etc.), actualizând interfața dinamic fără reîncărcarea paginii.

---

### 5. Echivalența cu modelul de notare (Provocări de Ciclism în Timp Real)
* Tabela `cycling_challenges` conține atât `expires_at` (pentru **Timer-ul de expirare**), cât și `current_total_km` / `participants_count` (valorile care se actualizează concurent și se sincronizează în timp real prin **WebSockets** când un ciclist înregistrează kilometri noi în `challenge_entries`).

---

### 6. Gestionarea Securizată a Parolei în Memorie (`char[]` vs `String` - pentru Etapa 4: Security)
* Când vom prelua parola în clar la autentificare/înregistrare (în DTO-ul de Login/Register), vom folosi un tablou de caractere **`char[]`** în loc de `String`.
* **Motivul de securitate:** În Java, obiectele `String` sunt **imutabile** (stocate în *String Pool* / Heap) și rămân în memoria RAM în clar până când **Garbage Collector-ul** decide să elibereze memoria (timp în care un *memory dump* ar putea expune parola). Folosind `char[]`, putem suprascrie/șterge explicit caracterele din memorie (`Arrays.fill(password, '\0')`) imediat după ce am generat/verificat hash-ul BCrypt, fără să depindem de Garbage Collector.

---

### 7. Ce sunt Rutele API / Endpoint-urile REST (`/api/features`, `/api/challenges`, `/api/users`)
* Adresele precum `/api/features`, `/api/challenges`, `/api/challenges/{id}/entries` sau `/api/users` se numesc **Rute API** sau **Endpoint-uri REST**.
* **Rolul lor:** Frontend-ul (browserul sau aplicația mobilă) nu se conectează niciodată direct la baza de date PostgreSQL din motive de securitate. În schimb, apelează aceste endpoint-uri REST expuse de clasele `@RestController` (prin `@RequestMapping` și `@GetMapping` / `@PostMapping`), care trec prin stratul `@Service` și `@Repository` (JPA) și returnează datele sub formă de DTO-uri serializate în **JSON**.

---

### 8. Spring Security & JWT (Întrebările de verificare din Laboratorul 4)
* **De ce am ales JWT în loc de Sesiune (`JSESSIONID`)?**
  * Cu **Sesiune**, identitatea stă pe server în memorie și browserul trimite automat un cookie (`JSESSIONID`).
  * Cu **JWT (Stateless)**, serverul nu ține sesiuni în memorie: la `POST /api/auth/login`, serverul semnează criptografic (`HMAC-SHA256`) un token care conține `sub` (emailul), `roles` (`USER` / `ADMIN`) și `exp` (timpul de expirare). Clientul (JavaScript asincron sau aplicația mobilă de ciclism) îl trimite explicit în header-ul `Authorization: Bearer <token>`.
* **De ce API-ul cu JWT NU are nevoie de protecție CSRF (`csrf.disable()`)?**
  * Atacul **CSRF (Cross-Site Request Forgery)** profită de faptul că browserul atașează **automat** cookie-urile de sesiune (`JSESSIONID`) când un site străin trimite un formular ascuns către serverul nostru.
  * La **JWT**, nu folosim cookie-uri de sesiune — token-ul JWT este pus manual din JavaScript în header-ul `Authorization: Bearer ...`, iar un site străin nu poate atașa acel header automat.
* **Diferența dintre `401 Unauthorized` și `403 Forbidden`:**
  * **`401 Unauthorized` (Neautentificat):** „Nu știm cine ești” — lipsește token-ul JWT, este expirat sau are semnătura invalidă (de ex. când accesezi `/api/challenges/1/entries` fără să fii logat).
  * **`403 Forbidden` (Acces interzis):** „Știm cine ești, dar nu ai voie” — token-ul JWT este valid (ești logat ca `USER`), dar încerci o operație permisă doar pentru `ADMIN` (de ex. `GET /api/users` sau `POST /api/challenges`).
* **Dubla linie de apărare (`SecurityConfig` + `@PreAuthorize`):**
  * Prima verificare se face în filtrul HTTP (`SecurityConfig`) pe baza URL-ului (`requestMatchers`).
  * A doua linie de apărare este adnotarea `@PreAuthorize("hasRole('ADMIN')")` / `@PreAuthorize("isAuthenticated()")` pusă direct pe metodele din `@Service`, care protejează operația indiferent de unde este apelată.

---

### 9. Web Session (Stateful — „tichetul de la garderobă”)
* **Cum funcționează:**
  1. Utilizatorul completează formularul `/login` (email + parolă).
  2. Spring Security verifică parola (hash-uită cu **BCrypt**) în PostgreSQL.
  3. Serverul creează o **sesiune în memoria lui** (în care ține utilizatorul și rolul `USER`/`ADMIN`) și trimite browserului un cookie `JSESSIONID`.
  4. La fiecare pagină deschisă, browserul trimite automat cookie-ul `JSESSIONID`, iar serverul verifică sesiunea.
  5. La `/logout`, serverul șterge sesiunea imediat.
* **Când se folosește:** aplicații server-side rendered precum **Thymeleaf**.
* **Avantaje:** foarte puțin cod, logout instant, browserul gestionează tot automat, protecție CSRF integrată de Spring + Thymeleaf.




