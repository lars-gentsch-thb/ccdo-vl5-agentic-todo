# AGENTS.md

Hinweise für Coding-Agenten (OpenCode, Claude Code, Codex …) in diesem Repository.

## Zweck

Kleine GTD-Todo-App (Spring Boot 4.1, Java 21) als Übungsobjekt für Agentic Workflows
in der Vorlesung CCDO an der TH Brandenburg. Der Code ist bewusst klein gehalten.

## Aufbau

- `src/main/java/de/thb/ccdo/todo/TodoApplication.java` – Startklasse
- `src/main/java/de/thb/ccdo/todo/task/` – alles zum Thema Aufgabe (package by feature):
  - `Task` (JPA-Entität), `TaskRepository` (Spring Data)
  - `TaskService` (Fachlogik; Controller rufen nur den Service auf)
  - `TaskRequest` (Eingabe mit Bean Validation), `TaskNotFoundException`
  - `TaskRestController` (JSON-API `/api/tasks`), `ApiExceptionHandler` (400/404 als Problem Details)
  - `TaskPageController` + `src/main/resources/templates/tasks.html` (HTML-Oberfläche unter `/`)
- `src/test/java/de/thb/ccdo/todo/` – Tests im gleichen Paket wie der getestete Code:
  - `TaskServiceTests` (Unit-Test mit Mockito), `TaskRestControllerTests` und
    `TaskPageControllerTests` (`@WebMvcTest`), `TodoApplicationTests` (`@SpringBootTest`)
- Neue Fachthemen bekommen ein eigenes Paket nach demselben Muster.

## Befehle

```bash
./mvnw -B verify          # bauen und alle Tests ausführen – muss grün sein
./mvnw spring-boot:run    # App auf http://localhost:8080
```

## Konventionen

- Tests zuerst: erst ein fehlschlagender Test, dann die Implementierung.
- Testklassen enden auf `Tests`, Testmethoden beschreiben das Verhalten auf Deutsch.
- Nur ein Issue pro Durchlauf; keine Änderungen außerhalb des Issues.
- Kleine Commits; Commit nur bei grünem Build (`./mvnw -B verify`).
- Agenten committen und pushen nicht selbst (siehe `opencode.jsonc`), das machen `ralph.sh` bzw. der Workflow.
- Keine neuen Abhängigkeiten in der `pom.xml` ohne zwingenden Grund; falls doch, im Ergebnis begründen.
- Keine Secrets, Passwörter oder Tokens in Code, Konfiguration oder Tests.
- Neue Felder: `Task` → `TaskRequest` → `TaskService` → Controller → Template, jeweils mit Test.
- Spring Boot 4: Web-Starter heißt `spring-boot-starter-webmvc`; `@WebMvcTest` und
  `@AutoConfigureMockMvc` liegen im Paket `org.springframework.boot.webmvc.test.autoconfigure`,
  Mocks per `@MockitoBean`.
- Sprache in UI-Texten und Fehlermeldungen: Deutsch.
