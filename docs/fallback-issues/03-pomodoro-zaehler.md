## Was gebaut werden soll

Pro Aufgabe wird gezählt, wie viele Pomodoros (Arbeitsblöcke à 25 Minuten) schon investiert wurden.

## Akzeptanzkriterien

- [ ] `Task` hat ein Feld `pomodoros` (ganze Zahl, Start 0).
- [ ] `POST /api/tasks/{id}/pomodoro` erhöht den Zähler um 1 und liefert die Aufgabe zurück; unbekannte ID liefert 404.
- [ ] Erledigte Aufgaben lassen sich nicht mehr erhöhen: Antwort 409 Conflict als Problem Detail.
- [ ] Die HTML-Liste zeigt den Zähler und einen Button „+1 Pomodoro“ bei offenen Aufgaben.
- [ ] Neue Tests in `TaskServiceTests`, `TaskRestControllerTests` und `TaskPageControllerTests`; `./mvnw verify` ist grün.

## Nicht Teil dieses Tickets

Timer im Browser, Zähler zurücksetzen.
