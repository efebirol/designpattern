# REST-Applikation – Layered Architecture mit Repository Pattern

Referenzstruktur für eine REST-Applikation mit **Java 21**, **Jakarta EE (JAX-RS, CDI, JPA, Bean Validation)**, **Maven**, **JUnit 5** und **IntelliJ IDEA**.

## Gewähltes Design Pattern

**Geschichtete Architektur (Layered Architecture) mit Repository Pattern**, ergänzt um **DTO + Mapper**.

| Schicht | Aufgabe | Pattern |
|---|---|---|
| `api` | HTTP, Validierung, Statuscodes, DTOs | Resource (Controller), DTO, Exception Mapper |
| `service` | Fachlogik, Transaktionen | Service Layer |
| `domain` | Entitäten, Fachregeln | Domain Model |
| `repository` | Datenzugriff | Repository Pattern |

**Abhängigkeitsrichtung:** `api → service → repository → domain`. Keine Schicht kennt die darüberliegende.

### Warum dieses Pattern?

- Standard in der Jakarta-Welt, jedes Team versteht es sofort.
- Klare Trennung: HTTP-Details landen nicht in der Fachlogik, SQL/JPA nicht im Service.
- Gut testbar: Services lassen sich mit gemocktem Repository unit-testen, Resources mit gemocktem Service.
- DTOs entkoppeln die öffentliche API vom Datenbankmodell – die API bleibt stabil, wenn sich Entitäten ändern.

### Alternative

Bei komplexer Fachlogik oder mehreren Adaptern (REST + Messaging + Batch) bietet sich **Hexagonale Architektur (Ports & Adapters)** an. Für eine typische CRUD-/Business-REST-API ist Layered der bessere Start.

## Packagestruktur

Basis-Package: `com.birol.lernwas.dpattern`. Beispiel-Domäne: `Customer` (im Code als Referenz umgesetzt).
Die älteren Pattern-Beispiele (`singleton`, `dpbirol`) liegen unverändert daneben.

Technologie: Open Liberty (Jakarta EE 10, WAR), PostgreSQL, JPA.

```
restapp/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/restapp/
    │   │   ├── RestApplication.java          # @ApplicationPath("/api")
    │   │   │
    │   │   ├── api/                          # Präsentationsschicht
    │   │   │   ├── resource/                 # JAX-RS Resources (z. B. CustomerResource)
    │   │   │   ├── dto/                      # Request-/Response-DTOs (Java Records)
    │   │   │   ├── mapper/                   # Entity <-> DTO
    │   │   │   └── exception/                # ExceptionMapper -> HTTP-Fehlerantworten
    │   │   │
    │   │   ├── service/                      # Fachlogik, @ApplicationScoped, @Transactional
    │   │   │
    │   │   ├── domain/                       # Domänenmodell
    │   │   │   ├── model/                    # JPA-Entitäten
    │   │   │   └── exception/                # Fachliche Exceptions (NotFoundException, ...)
    │   │   │
    │   │   ├── repository/                   # Repository-Interfaces + JPA-Implementierungen
    │   │   │
    │   │   └── config/                       # CDI-Producer, Konfiguration, Filter
    │   │
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── persistence.xml
    │       │   └── beans.xml
    │       └── application.properties        # je nach Runtime
    │
    └── test/
        ├── java/com/example/restapp/
        │   ├── api/resource/                 # Resource-Tests (Service gemockt)
        │   ├── service/                      # Unit-Tests (Repository gemockt)
        │   └── repository/                   # Integrationstests (H2 / Testcontainers)
        └── resources/
```

### Konventionen

- **Resources** enthalten keine Fachlogik: nur Parameter lesen, Service aufrufen, `Response` bauen.
- **DTOs als `record`** (Java 21), validiert mit Bean Validation (`@NotBlank`, `@Size`, …).
- **Entitäten verlassen nie die API-Schicht** – immer über Mapper auf DTOs abbilden.
- **Transaktionen** (`@Transactional`) gehören in den Service, nicht in Resource oder Repository.
- **Repository-Interface + Implementierung** getrennt, damit Services nur gegen das Interface programmieren.
- **Fehlerbehandlung zentral** über `ExceptionMapper` (z. B. `NotFoundException` → `404`).

## Beispiel-Ablauf: `GET /api/customers/42`

```
CustomerResource  ──►  CustomerService  ──►  CustomerRepository  ──►  DB
      │                      │                       │
  CustomerDto  ◄── CustomerMapper ◄──── Customer (Entity)
```

## Maven-Abhängigkeiten (Auszug)

```xml
<properties>
    <maven.compiler.release>21</maven.compiler.release>
</properties>

<dependencies>
    <!-- Jakarta EE Web Profile (API) -->
    <dependency>
        <groupId>jakarta.platform</groupId>
        <artifactId>jakarta.jakartaee-web-api</artifactId>
        <version>10.0.0</version>
        <scope>provided</scope>
    </dependency>

    <!-- Tests -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.11.0</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <version>5.12.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Teststrategie (JUnit 5)

| Ebene | Art | Werkzeuge |
|---|---|---|
| Service | Unit-Test | JUnit 5 + Mockito |
| Resource | Unit-/Slice-Test | JUnit 5 + Mockito |
| Repository | Integrationstest | JUnit 5 + H2 oder Testcontainers |

Namenskonvention: `<Klasse>Test` für Unit-Tests, `<Klasse>IT` für Integrationstests (Maven Failsafe).

## Bauen, testen, starten

```bash
mvn test                      # Unit-Tests
mvn liberty:dev               # Open Liberty im Dev-Modus (Port 9080)
```

PostgreSQL-Verbindung über Liberty-Variablen (Defaults in `src/main/liberty/config/server.xml`):
`db.host`, `db.port`, `db.name`, `db.user`, `db.password`, z. B. `mvn liberty:dev -Ddb.host=localhost`.
Die Datenbank `dpattern` muss existieren; die Tabelle wird beim Start angelegt (nur für Entwicklung).

Beispiel: `curl -X POST localhost:9080/api/customers -H 'Content-Type: application/json' -d '{"name":"Max","email":"max@example.com"}'`

## Einrichtung in IntelliJ

1. *File → New → Project from Existing Sources…* → `pom.xml` wählen (Maven-Projekt).
2. *Project Structure → SDK*: JDK 21 einstellen, Language Level 21.
3. Packages unter `src/main/java` anlegen (Struktur oben); Test-Packages spiegeln die Main-Packages.
4. Tipp: In der Projektansicht *Flatten Packages* deaktivieren, damit die Hierarchie sichtbar bleibt.

## Annahmen

- Runtime ist Open Liberty mit Jakarta EE 10 (Java 21).
- Persistenz über JPA (Jakarta Persistence) mit PostgreSQL; Mapping manuell oder mit MapStruct.
- Einzelnes Maven-Modul. Bei wachsender Größe kann man die Schichten in Maven-Module aufteilen (`api`, `service`, `domain`, `persistence`).
