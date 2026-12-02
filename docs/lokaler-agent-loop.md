# Übung VL5: Lokaler Agent-Loop mit OpenCode und Ralph

Sie erweitern die GTD-Todo-App in diesem Repo nicht selbst, sondern lassen einen Coding-Agenten arbeiten.
Ihre Aufgabe ist das, was dabei Menschen bleibt: klären, was gebaut werden soll, die Arbeit in kleine Tickets schneiden
und das Ergebnis prüfen.

Ablauf (ca. 80 Minuten):

| Zeit | Schritt | Werkzeug |
|---|---|---|
| vorab | Fork, Labels, Skills einrichten | `gh`, `npx` |
| 20 min | Anforderung klären und als Spec-Issue festhalten | `/grill-me`, `/to-spec` |
| 15 min | Spec in kleine Tickets schneiden | `/to-tickets` |
| 30 min | Agent arbeitet die Tickets ab | `./ralph.sh` |
| 15 min | Pull Requests reviewen | Checkliste unten |

## 0. Voraussetzungen

Bitte vor der Übung installieren und testen:

- GitHub-Konto und die GitHub CLI, angemeldet: `gh auth login`, Test mit `gh auth status`
- JDK 21 (Maven müssen Sie nicht installieren, das erledigt `./mvnw`)
- Node.js (für `npx`)
- OpenCode 2 (macOS, Linux, Windows über WSL): `curl -fsSL https://opencode.ai/v2/install | bash`
  (weitere Wege: https://opencode.ai/docs), danach Terminal neu öffnen und mit `opencode --version` testen
- Ein kostenloses Modell über OpenCode Zen: `opencode` starten, `/connect` eingeben, **OpenCode** wählen und anmelden.
  Danach mit `/models` ein Modell mit „Free“ im Namen wählen, z. B. *DeepSeek V4.1 Flash Free*.
  Die Liste der Gratismodelle wechselt, aktuell steht sie unter https://opencode.ai/docs/zen.

Windows: Bitte WSL verwenden; `ralph.sh` ist ein Bash-Skript.

### Datenschutz

Manche Gratismodelle dürfen Ihre Eingaben speichern und zum Training verwenden (laut Zen-Doku z. B. Big Pickle,
Iceman Free, Flint 40B Free; die NVIDIA-Modelle sind „Trial use only“). Andere, etwa DeepSeek V4.1 Flash Free,
arbeiten laut Doku ohne Speicherung. Prüfen Sie den Abschnitt „Privacy“ unter https://opencode.ai/docs/zen,
bevor Sie ein Modell wählen. Geben Sie in dieser Übung keine personenbezogenen oder vertraulichen Daten ein
und arbeiten Sie nur in diesem Übungs-Repo.

## 1. Fork anlegen und einrichten

```bash
gh repo fork lars-gentsch-thb/ccdo-vl5-agentic-todo --clone
cd ccdo-vl5-agentic-todo

# gh soll mit IHREM Fork arbeiten, nicht mit dem Original (Platzhalter ersetzen)
gh repo set-default <IHR-KONTO>/ccdo-vl5-agentic-todo

# In Forks sind Issues standardmäßig ausgeschaltet
gh repo edit --enable-issues

./mvnw verify            # muss grün sein, bevor der Agent loslegt
```

Öffnen Sie im Fork auf GitHub einmal den Reiter **Actions** und bestätigen Sie, dass Workflows laufen dürfen.
Dann prüft die CI auch die Pull Requests des Agenten.

### Labels anlegen

```bash
gh label create ready-for-agent --color 0E8A16 --description "Ticket ist bereit für den Agenten"
gh label create spec --color 5319E7 --description "Spezifikation / Eltern-Issue, nicht für den Agenten"
```

`ralph.sh` nimmt nur offene Issues mit `ready-for-agent` und überspringt alle mit `spec`.

### Skills installieren

Die Skills von Matt Pocock bringen dem Agenten bei, Sie zu befragen, eine Spec zu schreiben und Tickets zu schneiden.

```bash
npx skills@latest add mattpocock/skills -a opencode
```

Nehmen Sie bei der Auswahl mindestens `grill-me`, `to-spec`, `to-tickets` und `setup-matt-pocock-skills`.
Starten Sie danach `opencode` im Repo-Ordner und geben Sie ein:

```text
/setup-matt-pocock-skills
```

Antworten Sie: Issue-Tracker **GitHub**, Label für fertige Tickets **ready-for-agent**, Doku-Ordner **docs**.
Falls OpenCode den Befehl nicht anbietet, schreiben Sie stattdessen `@setup-matt-pocock-skills`
(so lädt OpenCode 2 einen Skill laut https://opencode.ai/docs/skills).
Committen und pushen Sie die erzeugten Dateien (z. B. `docs/agents/`, Ergänzung in `AGENTS.md`).

## 2. Anforderung klären (20 min)

Suchen Sie sich eine Erweiterung aus der Liste unten aus. Starten Sie in OpenCode:

```text
/grill-me Ich möchte die Todo-App um <Erweiterung> erweitern.
```

Der Agent stellt Ihnen Fragen, eine nach der anderen. Beantworten Sie sie knapp und entscheiden Sie sich.
Halten Sie den Umfang klein: Was in 30 Minuten Agentenzeit nicht fertig wird, gehört in „später“.

Danach:

```text
/to-spec
```

Der Agent legt ein Spec-Issue an. Markieren Sie es als Spec, damit der Loop es nicht selbst bearbeitet:

```bash
gh issue list
gh issue edit <NR-DES-SPEC-ISSUES> --add-label spec
```

## 3. Tickets schneiden (15 min)

```text
/to-tickets #<NR-DES-SPEC-ISSUES>
```

Der Agent zerlegt die Spec in kleine, durchgehende Tickets („tracer bullets“) mit Label `ready-for-agent`.
Prüfen Sie die Tickets auf GitHub: Ist jedes Ticket allein umsetzbar und testbar? Zu große Tickets teilen,
Unklares nachschärfen. Drei bis fünf Tickets sind für 30 Minuten genug.

Klappt `/to-tickets` nicht, nehmen Sie die fertigen Tickets aus `docs/fallback-issues/` (siehe unten).

## 4. Agent arbeiten lassen (30 min)

```bash
./ralph.sh        # höchstens 5 Durchläufe
./ralph.sh 2      # oder weniger
```

Pro Durchlauf holt das Skript das älteste passende Issue, startet `opencode run` mit `PROMPT.md` und dem Issue-Text,
führt `./mvnw verify` aus und legt nur bei grünem Build einen Branch `agent/issue-<nr>` und einen Pull Request mit
`Closes #<nr>` an. Ist der Build rot, bricht es ab; der Branch bleibt lokal liegen.
Das Protokoll steht in `progress.txt`, die Ausgaben des Agenten in `.ralph/`.

Ein anderes Modell wählen Sie so: `OPENCODE_MODEL=opencode/big-pickle ./ralph.sh 1`
(Modell-IDs: https://opencode.ai/docs/zen).

Hängen Tickets voneinander ab („Blocked by“), mergen Sie den ersten PR nach dem Review und starten Sie
`./ralph.sh` erneut. Jeder Durchlauf beginnt beim aktuellen `main`.

Bricht der Loop ab: Log lesen, Issue präzisieren oder kleiner schneiden, lokalen Branch löschen
(`git switch main && git branch -D agent/issue-<nr>`), neu starten.

## 5. Pull Requests reviewen (15 min)

Gehen Sie jeden PR mit dieser Checkliste durch, bevor Sie mergen:

- [ ] Die CI ist grün (Build und Trivy).
- [ ] Der PR löst genau das Issue, nicht mehr und nicht weniger.
- [ ] Es gibt neue Tests, und sie prüfen das Verhalten aus dem Issue (nicht nur, dass Code läuft).
- [ ] Die Tests würden ohne die Änderung fehlschlagen (Test lesen; im Zweifel lokal ausprobieren).
- [ ] Keine neuen Abhängigkeiten in der `pom.xml`, oder sie sind begründet.
- [ ] Keine Secrets, keine auskommentierten Tests, keine gelöschten Tests.
- [ ] Der Code folgt dem Muster der vorhandenen Klassen (Service, Controller, Template).
- [ ] UI-Texte und Fehlermeldungen sind deutsch und verständlich.
- [ ] Sie würden den Code auch von einem menschlichen Kollegen so annehmen.

Mergen Sie gute PRs. Bei schlechten: Kommentar schreiben, PR schließen, Ticket verbessern und neu laufen lassen.

## Erweiterungen zur Auswahl

1. **GTD-Status**: Jede Aufgabe hat einen Status *Inbox*, *Nächste Aktion*, *Warten auf* oder *Irgendwann*;
   Filter in der Liste.
2. **Kontexte / Tags**: Aufgaben bekommen Kontexte wie `@Büro`, `@Telefon`; Filter nach Kontext.
3. **Pomodoro-Zähler**: Pro Aufgabe zählen, wie viele Pomodoros (25 min) schon investiert wurden.
4. **Ansicht „Heute“**: Fälligkeitsdatum pro Aufgabe; eine Ansicht zeigt alles, was heute oder früher fällig ist.
5. **Eisenhower-Matrix**: Aufgaben nach *wichtig* und *dringend* in vier Quadranten anzeigen.
6. **Metrik „offene Aufgaben“**: Micrometer-Gauge, sichtbar unter `/actuator/prometheus`.

## Fallback: fertige Tickets

Wenn `/grill-me`, `/to-spec` oder `/to-tickets` mit Ihrem Modell nicht klappen, legen Sie fertige Tickets an.
Beispiel für den Pomodoro-Zähler:

```bash
gh issue create --title "Pomodoro-Zähler pro Aufgabe" \
  --body-file docs/fallback-issues/03-pomodoro-zaehler.md --label ready-for-agent
```

Alle Dateien und Titel stehen in [`docs/fallback-issues/README.md`](fallback-issues/README.md).
Wenn auch `ralph.sh` mit dem Gratismodell nicht vorankommt: anderes Gratismodell probieren
(`OPENCODE_MODEL=...`), Ticket kleiner schneiden oder den Agenten interaktiv in `opencode` mit
dem Inhalt von `PROMPT.md` und dem Issue-Text arbeiten lassen.
