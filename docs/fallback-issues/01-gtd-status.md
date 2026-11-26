## Was gebaut werden soll

Jede Aufgabe bekommt einen GTD-Status: `INBOX`, `NAECHSTE_AKTION`, `WARTEN_AUF` oder `IRGENDWANN`.
Neue Aufgaben landen in `INBOX`.

## Akzeptanzkriterien

- [ ] `Task` hat ein Feld `status` (Enum `TaskStatus`), Standard `INBOX`.
- [ ] `POST /api/tasks` und `PUT /api/tasks/{id}` akzeptieren optional `"status"`; ein unbekannter Wert liefert 400.
- [ ] `GET /api/tasks?status=NAECHSTE_AKTION` liefert nur Aufgaben mit diesem Status; ohne Parameter alle.
- [ ] Die HTML-Liste zeigt den Status jeder Aufgabe an.
- [ ] Neue Tests in `TaskServiceTests` und `TaskRestControllerTests`; `./mvnw verify` ist grün.

## Nicht Teil dieses Tickets

Status in der HTML-Oberfläche ändern, Filter in der HTML-Oberfläche.
