## Was gebaut werden soll

Aufgaben können einen GTD-Kontext haben, z. B. `@Büro`, `@Telefon`, `@Unterwegs`, und lassen sich danach filtern.

## Akzeptanzkriterien

- [ ] `Task` hat ein optionales Feld `context` (Text, max. 50 Zeichen, muss mit `@` beginnen).
- [ ] `POST` und `PUT` unter `/api/tasks` akzeptieren `"context"`; ungültige Werte liefern 400 mit Feldfehler.
- [ ] `GET /api/tasks?context=@Büro` liefert nur passende Aufgaben (Groß-/Kleinschreibung egal).
- [ ] Das Formular „Neue Aufgabe“ hat ein Feld „Kontext“; die Liste zeigt den Kontext an.
- [ ] Neue Tests für Service, API und Oberfläche; `./mvnw verify` ist grün.

## Nicht Teil dieses Tickets

Mehrere Kontexte pro Aufgabe, eigene Tabelle für Kontexte.
