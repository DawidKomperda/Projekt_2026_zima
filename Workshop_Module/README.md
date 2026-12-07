# Workshop Module — Moduł Zarządzania Częściami Warsztatowymi

Moduł odpowiedzialny za obsługę magazynu części warsztatowych, zaprojektowany w architekturze **Portów i Adapterów (Hexagonal Architecture)** z wykorzystaniem **Java 25** oraz **JBang** do szybkiego uruchamiania i prototypowania.

---

## Struktura projektu

```text
Workshop_Module/
├── pom.xml
├── README.md
├── test_warsztat.mv.db
└── src/
    ├── main/java/workshop/
    │   ├── BazaWarsztat.java
    │   ├── dto/
    │   │   └── WorkshopPartDTO.java
    │   ├── port/
    │   │   ├── CrudPort.java
    │   │   └── WorkshopPartPort.java
    │   ├── service/
    │   │   └── WorkshopPartService.java
    │   └── adapter/
    │       ├── DatabaseAdapter.java
    │       └── JdbcHelper.java
    └── test/java/workshop/
        ├── dto/
        │   └── WorkshopPartDTOTest.java
        ├── service/
        │   └── WorkshopPartServiceTest.java
        └── adapter/
            ├── DatabaseAdapterTest.java
            └── JdbcHelperTest.java
```

| Plik | Rola w architekturze |
| :--- | :--- |
| `pom.xml` | Konfiguracja Mavena (H2, JUnit 5, Maven Surefire). |
| `src/main/java/workshop/BazaWarsztat.java` | Punkt wejścia CLI oraz **Composition Root** (składa zależności, zachowuje również dyrektywy JBang). |
| `src/main/java/workshop/dto/WorkshopPartDTO.java` | Niemutowalny model danych (Java `record`) reprezentujący pojedynczą część (`id`, `nazwa`, `ilosc`). |
| `src/main/java/workshop/port/CrudPort.java` | Generyczny port bazowy (`CrudPort<T, ID>`) definiujący wspólny kontrakt CRUD bez zależności od SQL/JDBC. |
| `src/main/java/workshop/port/WorkshopPartPort.java` | Dedykowany port dla domeny części rozszerzający `CrudPort<WorkshopPartDTO, Integer>`. |
| `src/main/java/workshop/service/WorkshopPartService.java` | Warstwa logiki biznesowej — walidacja danych wejściowych i orkiestracja operacji na `WorkshopPartPort`. |
| `src/main/java/workshop/adapter/DatabaseAdapter.java` | Adapter bazodanowy implementujący `WorkshopPartPort` — zapytania SQL dla tabeli `czesci` i mapowanie `ResultSet` ↔ `WorkshopPartDTO`. |
| `src/main/java/workshop/adapter/JdbcHelper.java` | Klasa narzędziowa we wzorcu `JdbcTemplate` — zarządza połączeniami JDBC, `try-with-resources`, `RowMapper`, `StatementBinder` i tłumaczeniem `SQLException`. |
| `test_warsztat.mv.db` | Lokalny plik bazy danych H2 (używany w fazie rozwojowej). |

### Uruchamianie testów i aplikacji

```bash
# Testy jednostkowe (Maven + JUnit 5)
mvn test

# Szybkie uruchomienie CLI (JBang)
jbang src/main/java/workshop/BazaWarsztat.java "Filtr oleju" "Klocki hamulcowe"
```

---

## Aktualna architektura i przepływ procesu

```mermaid
flowchart TD
    User["Użytkownik / CLI (args)"] --> Main["BazaWarsztat (Composition Root)"]
    Main -->|"tworzy i wywołuje"| Service["WorkshopPartService (Logika i walidacja)"]
    Main -.->|"składa zależność"| Adapter["DatabaseAdapter (SQL + mapowanie DTO)"]

    Service -->|"zależy od interfejsu"| PartPort["WorkshopPartPort (Port części)"]
    PartPort -->|extends| CrudPort["CrudPort&lt;T, ID&gt; (Wspólny port CRUD)"]

    Adapter -.->|implements| PartPort
    Adapter -->|"deleguje obsługę JDBC"| Helper["JdbcHelper (wzorzec JdbcTemplate)"]
    Helper -->|"JDBC (Connection / PreparedStatement / ResultSet)"| DB[("Baza H2 (test_warsztat.mv.db)")]

    Service -.->|"przekazuje"| DTO["WorkshopPartDTO (Java record)"]
    PartPort -.->|"operuje na"| DTO
    Adapter -.->|"mapuje wiersze na"| DTO
```

**Przepływ jednego żądania (np. dodanie części):**
1. `BazaWarsztat` tworzy `DatabaseAdapter` (jako `WorkshopPartPort`) i wstrzykuje go do `WorkshopPartService`.
2. `WorkshopPartService.addPart(...)` waliduje nazwę (`trim`, niepusta) oraz ilość (`>= 0`), tworzy `WorkshopPartDTO` i wywołuje `partPort.save(...)`.
3. `DatabaseAdapter` przekazuje zapytanie `INSERT` oraz lambdę `StatementBinder` do `JdbcHelper.insertAndReturnKey(...)`.
4. `JdbcHelper` otwiera połączenie H2, wykonuje `PreparedStatement`, zamyka zasoby w `try-with-resources` i zwraca wygenerowane `id`.
5. `DatabaseAdapter` zwraca nowy rekord `WorkshopPartDTO` z uzupełnionym `id` z powrotem przez serwis do CLI.

---

## Co zostało zrealizowane i dlaczego (uproszczone ADR)

- [x] **ADR-01: Architektura Port–Adapter (Hexagonal)**
  - *Dlaczego:* Odseparowanie logiki biznesowej od szczegółów H2/JDBC. Pozwala podmienić bazę danych na inną oraz pisać szybkie testy jednostkowe bez prawdziwej bazy.
- [x] **ADR-02: Generyczny `CrudPort<T, ID>` + dedykowany `WorkshopPartPort`**
  - *Dlaczego:* Ujednolicenie podstawowych operacji CRUD pod przyszłe encje (pracownicy, zlecenia) przy jednoczesnym zachowaniu zasady segregacji interfejsów (ISP) — każda domena może dodawać własne metody.
- [x] **ADR-03: Migracja na Java 25 i `WorkshopPartDTO` jako `record`**
  - *Dlaczego:* Współczesny LTS z obsługą `record` — krótszy, czytelniejszy i domyślnie niemutowalny model danych bez ręcznego pisania `equals`, `hashCode`, `toString` i getterów.
- [x] **ADR-04: Wydzielenie warstwy serwisu (`WorkshopPartService`)**
  - *Dlaczego:* Reguły walidacji i logika aplikacji nie powinny mieszkać ani w `main` (CLI), ani w adapterze bazodanowym.
- [x] **ADR-05: Wydzielenie `JdbcHelper` we wzorcu `JdbcTemplate`**
  - *Dlaczego:* Usunięcie duplikacji kodu JDBC (`Connection`, `PreparedStatement`, `ResultSet`, obsługa `SQLException`) z adaptera. Jedną instancję `JdbcHelper` będzie można współdzielić między kolejnymi adapterami.
- [x] **ADR-06: Pozostanie przy JBang i odłożenie silnika migracji bazy**
  - *Dlaczego:* Na obecnym etapie liczy się szybkość iteracji, a lokalna baza może być stratna. Pełne wersjonowanie schematu i warstwa stagingowa po `UUID` (pod eksport do centralnej hurtowni analitycznej) zostaną wprowadzone dopiero przy powstawaniu wielu instancji warsztatów.

---

## Co należy zbudować w następnej kolejności

### Etap 1 — Domknięcie modułu części
- [x] **Testy jednostkowe `WorkshopPartService`** — z lekką implementacją `WorkshopPartPort` w pamięci (weryfikacja walidacji: pusta nazwa, ujemna ilość, niepoprawne ID, `trim()`).
- [x] **Testy integracyjne `DatabaseAdapter` i `JdbcHelper`** — uruchamiane na bazie H2 w pamięci (`jdbc:h2:mem:`), sprawdzające `save`, `findAll`, `findById`, `deleteById` oraz generowanie kluczy.
- [ ] **Uzupełnienie logiki domenowej części** — m.in. aktualizacja stanu magazynowego (`updateQuantity`), wyszukiwanie po nazwie (`findByNazwa`), obsługa braku rekordu przy usuwaniu/edycji.

### Etap 2 — Kolejne domeny warsztatu (ten sam wzorzec)
- [ ] **Moduł Pracowników** — `EmployeeDTO` (`record`), `EmployeePort extends CrudPort<EmployeeDTO, Integer>`, `EmployeeService`, `EmployeeDatabaseAdapter` (współdzielący `JdbcHelper`).
- [ ] **Moduł Zleceń** — `OrderDTO` (`record`), `OrderPort extends CrudPort<OrderDTO, Integer>`, `OrderService`, `OrderDatabaseAdapter` (powiązanie zleceń z pracownikami i częściami).

### Etap 3 — Skalowanie, produkcja i hurtownia danych (DWH)
- [x] **Przejście z JBang na Maven/Gradle** — ustrukturyzowanie pakietów (`dto`, `port`, `service`, `adapter`) oraz uruchomienie pełnego zestawu testów JUnit 5.
- [ ] **Migracja silnika bazy danych** — podmiana H2 na docelowy system bazodanowy (np. PostgreSQL + pula połączeń HikariCP).
- [ ] **Przygotowanie pod centralną hurtownię analityczną (DWH)** — wprowadzenie identyfikatorów `UUID` / `workshop_id`, osobnej bazy stagingowej oraz kontrolowanego wersjonowania schematu (np. Flyway + strategia Expand & Contract).
