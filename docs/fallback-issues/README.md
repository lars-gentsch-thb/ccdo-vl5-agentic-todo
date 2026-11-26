# Fallback-Tickets

Fertig formulierte Tickets, falls `/to-spec` oder `/to-tickets` mit Ihrem Modell nicht klappen.
Jede Datei ist der Text eines GitHub-Issues. Legen Sie ein oder mehrere Tickets in Ihrem Fork an
(vorher `gh repo set-default <IHR-KONTO>/ccdo-vl5-agentic-todo`, Labels siehe `docs/lokaler-agent-loop.md`):

```bash
gh issue create --label ready-for-agent --title "GTD-Status für Aufgaben" \
  --body-file docs/fallback-issues/01-gtd-status.md
gh issue create --label ready-for-agent --title "Kontexte mit Filter" \
  --body-file docs/fallback-issues/02-kontexte-filter.md
gh issue create --label ready-for-agent --title "Pomodoro-Zähler pro Aufgabe" \
  --body-file docs/fallback-issues/03-pomodoro-zaehler.md
gh issue create --label ready-for-agent --title "Metrik: Anzahl offener Aufgaben" \
  --body-file docs/fallback-issues/04-metrik-offene-aufgaben.md
```

Die Tickets sind unabhängig voneinander. `ralph.sh` nimmt das älteste zuerst; legen Sie sie also
in der Reihenfolge an, in der sie bearbeitet werden sollen. Für die 30 Minuten reichen zwei Tickets.
