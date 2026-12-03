# ccdo-vl5-agentic-todo

[![CI](https://github.com/lars-gentsch-thb/ccdo-vl5-agentic-todo/actions/workflows/ci.yml/badge.svg)](https://github.com/lars-gentsch-thb/ccdo-vl5-agentic-todo/actions/workflows/ci.yml)

Übungs-Repo zur Vorlesung 5 von **Cloud Computing: Entwicklung und Betrieb (CCDO)** an der TH Brandenburg (Thema Agentic Workflows).
Sie lassen einen Coding-Agenten (OpenCode mit einem kostenlosen Modell) eine kleine GTD-Todo-App erweitern:
Anforderung klären, Tickets schneiden, Agent im Loop arbeiten lassen, Pull Requests reviewen.
Die App ist absichtlich klein, damit Agenten mit Gratismodellen wenig Tokens brauchen.
Alles mit Java 21 und Maven Wrapper, Spring Boot 4.1 wie in [ccdo-vl4-code-quality](https://github.com/lars-gentsch-thb/ccdo-vl4-code-quality).

## Aufbau

```
src/main/java/de/thb/ccdo/todo/task/   Task, Repository, Service, REST-API, HTML-Controller
src/main/resources/templates/          Thymeleaf-Oberfläche (tasks.html)
src/test/java/de/thb/ccdo/todo/        Unit-, MockMvc- und Kontext-Tests (Muster für Erweiterungen)
AGENTS.md                              Regeln für Coding-Agenten
PROMPT.md                              Auftrag an den Agenten pro Issue
ralph.sh                               Lehrbeispiel Ralph-Loop: Issue → Agent → verify → PR
opencode.jsonc                         Was der Agent nicht darf (commit, push, PR …)
docs/lokaler-agent-loop.md            Übung: Lokaler Agent-Loop, Schritt für Schritt
docs/fallback-issues/                  fertige Tickets, falls @to-tickets nicht klappt
docs/agent-in-github-actions.md        Demo: OpenCode als Agent in GitHub Actions
.github/workflows/ci.yml               Build + Tests, Trivy-Scan (fs)
.github/workflows/opencode.yml         Agent in GitHub Actions: per Kommentar /oc
```

## Schnellstart

Sie brauchen nur ein JDK 21; Maven lädt der Wrapper (`./mvnw`) beim ersten Aufruf selbst.

```bash
./mvnw verify            # bauen und alle Tests ausführen
./mvnw spring-boot:run   # App starten
```

| Adresse | Inhalt |
|---|---|
| http://localhost:8080 | HTML-Oberfläche: Liste, „Neue Aufgabe“, Erledigt-Button |
| http://localhost:8080/api/tasks | JSON-API |
| http://localhost:8080/actuator/health | Health-Check |
| http://localhost:8080/actuator/prometheus | Metriken für Prometheus |

Die Daten liegen in einer H2-Datenbank im Speicher und sind nach einem Neustart weg.

### REST-API

| Methode | Pfad | Ergebnis |
|---|---|---|
| GET | `/api/tasks` | alle Aufgaben (offene zuerst) |
| GET | `/api/tasks/{id}` | eine Aufgabe, 404 wenn unbekannt |
| POST | `/api/tasks` | neue Aufgabe `{"title": "…"}`, 201; 400 bei leerem oder zu langem Titel (max. 200) |
| PUT | `/api/tasks/{id}` | Titel und optional `done` ändern |
| POST | `/api/tasks/{id}/done` | als erledigt markieren |
| DELETE | `/api/tasks/{id}` | löschen, 204 |

```bash
curl -s -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' -d '{"title":"Steuererklärung"}'
curl -s localhost:8080/api/tasks
```

Fehler kommen als Problem Details (RFC 9457), Validierungsfehler zusätzlich mit `errors` pro Feld.

## Übung und Demo

- Übung (Lokaler Agent-Loop): [`docs/lokaler-agent-loop.md`](docs/lokaler-agent-loop.md)
- Regeln für Agenten: [`AGENTS.md`](AGENTS.md)
- Agent in GitHub Actions (Demo): [`docs/agent-in-github-actions.md`](docs/agent-in-github-actions.md)

`ralph.sh` und der Workflow `opencode.yml` sind Lehrbeispiele. Der Agent läuft dort ohne Rückfragen;
verwenden Sie beides nur in einem Übungs-Repo ohne Secrets.

## CI

`ci.yml` baut bei jedem Push nach `main` und bei jedem Pull Request mit `./mvnw -B verify` und scannt das Repo mit
Trivy (`scan-type: fs`, bricht bei CRITICAL/HIGH mit verfügbarem Fix ab). Die Actions sind wie in VL4 per Commit-SHA gepinnt.
