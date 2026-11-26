## Was gebaut werden soll

Die Anzahl offener Aufgaben wird als Micrometer-Metrik veröffentlicht, damit Prometheus sie abfragen kann.

## Akzeptanzkriterien

- [ ] Es gibt eine Gauge `todo.tasks.open` (in Prometheus: `todo_tasks_open`), die die Anzahl der Aufgaben mit `done = false` liefert.
- [ ] Die Zählung steht im `TaskService` oder `TaskRepository` (z. B. `countByDoneFalse()`), nicht im Controller.
- [ ] Ein Test prüft mit einer `SimpleMeterRegistry`, dass die Gauge nach Anlegen und Erledigen von Aufgaben stimmt.
- [ ] `/actuator/prometheus` enthält beim laufenden Programm `todo_tasks_open`.
- [ ] Keine neuen Abhängigkeiten nötig (Micrometer ist schon da); `./mvnw verify` ist grün.

## Nicht Teil dieses Tickets

Grafana-Dashboard, weitere Metriken.
