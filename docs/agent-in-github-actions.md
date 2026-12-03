# Agent in GitHub Actions: OpenCode per Issue-Kommentar (Demo)

Statt lokal mit `ralph.sh` arbeitet der Agent hier auf einem GitHub-Runner: Ein Kommentar `/oc` (oder `/opencode`)
unter einem Issue startet den Workflow [`.github/workflows/opencode.yml`](../.github/workflows/opencode.yml).
Der Workflow lässt OpenCode mit einem kostenlosen Modell aus OpenCode Zen das Issue bearbeiten, führt
`./mvnw verify` aus und legt nur bei grünem Build einen Branch und einen Pull Request mit `Closes #<nr>` an.

Stand der Recherche: 21.11.2026, OpenCode CLI 2.3.2.

## Wichtig: keine fertige Action mehr

Die Seite https://opencode.ai/docs/github beschreibt noch die Action `anomalyco/opencode/github@latest`,
die Einrichtung per `opencode github install` und die OpenCode-GitHub-App. Diese Seite gehört inzwischen zur
Doku von OpenCode 1 (die Adresse leitet auf `/v1/docs/github` um). Laut Changelog von **v2.2.0 (27.10.2026)** gilt:

> The OpenCode GitHub Action is no longer published. Remove it from your workflows. (#59032)

Die alte Action ruft `opencode github run` auf; diesen Befehl hat die aktuelle CLI 2.x nicht mehr.
`opencode github install` gibt es in 2.x ebenfalls nicht. Deshalb ruft dieser Workflow die CLI direkt auf, so wie es die
aktuelle Doku für CI vorsieht (https://opencode.ai/docs/cli/commands, Abschnitt *run → CI*):
`npm install --global @opencode/cli` und `opencode run --standalone --model … "<Prompt>"`.

Den Teil, den früher die Action übernommen hat (Kommentar auswerten, Branch, Commit, PR, Rückmeldung im Issue),
erledigen im Workflow ein paar Zeilen `git` und `gh`.

## Einrichtung (einmalig, ca. 5 Minuten)

1. **API-Key für OpenCode Zen anlegen**: https://opencode.ai/console öffnen, anmelden, im Kontomenü **Account** →
   **Personal API keys** → **Add API key**, Workspace wählen, Namen vergeben, **Create**. Der Key wird nur einmal angezeigt.
   Die Zen-Doku beschreibt dafür auch das Hinterlegen von Zahlungsdaten bzw. Guthaben; die Gratismodelle selbst
   werden nicht berechnet. Vorher prüfen, ob Ihr Konto ohne Guthaben einen Key bekommt.
2. **Secret im Repo hinterlegen** (Name `OPENCODE_API_KEY`, so heißt die Variable in der Zen/Console-Doku):

   ```bash
   gh secret set OPENCODE_API_KEY
   ```

   (Den Key bei der Abfrage einfügen; er landet nicht in der Shell-History.)
3. **Actions dürfen PRs anlegen**: Repo → *Settings* → *Actions* → *General* → *Workflow permissions* →
   Haken bei **Allow GitHub Actions to create and approve pull requests**. Ohne diesen Haken scheitert `gh pr create`.
4. Optional **anderes Modell**: Repo-Variable `OPENCODE_MODEL` setzen, z. B.
   `gh variable set OPENCODE_MODEL --body opencode/big-pickle`. Standard im Workflow ist
   `opencode/deepseek-v4.1-flash-free`.
5. Labels und Issues wie in [`lokaler-agent-loop.md`](lokaler-agent-loop.md) anlegen.

## Demo-Ablauf

1. Issue öffnen (z. B. aus `docs/fallback-issues/`).
2. Kommentar schreiben: `/oc Bitte dieses Issue umsetzen.`
3. Der Workflow quittiert im Issue mit einem Link auf den laufenden Job.
4. Nach einigen Minuten: Kommentar mit Link auf den PR, oder Hinweis auf Abbruch (z. B. roter Build).
5. Im PR startet die CI nicht sofort: GitHub zeigt den Hinweis, dass der Workflow auf die Freigabe durch einen
   Maintainer wartet. Klicken Sie auf den Button zur Freigabe, dann baut und testet die CI den PR.
   Grund: PRs, die `github-actions[bot]` (also der Workflow mit `GITHUB_TOKEN`) anlegt, dürfen seit 2026
   Workflows nur nach Freigabe ausführen. Generierter Code soll nicht von selbst Workflows mit Zugriff auf
   Secrets starten, wie bei PRs von Copilot (https://github.blog/changelog/2026-06-11-bot-created-pull-requests-can-run-workflows-if-approved/).
   Bewusst so gelassen: Die Freigabe ist der Punkt, an dem ein Mensch entscheidet, ob Agenten-Code in die CI darf.

## Was im Workflow steckt

| Thema | Umsetzung in `opencode.yml` | Quelle |
|---|---|---|
| Auslöser | `issue_comment` (`created`), Kommentar enthält `/oc` oder `/opencode`, nur Issues (keine PRs) | Trigger-Wörter wie in der alten Action: https://opencode.ai/docs/github |
| Wer darf auslösen | `author_association` ist `OWNER`, `MEMBER` oder `COLLABORATOR`, sonst startet der Job nicht | https://docs.github.com/en/webhooks/webhook-events-and-payloads#issue_comment |
| Berechtigungen | oben `permissions: {}`, im Job nur `contents: write`, `pull-requests: write`, `issues: write` | https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/controlling-permissions-for-github_token |
| CLI | `npm install --global @opencode/cli@2.3.2` (Version fest, statt „latest“) | https://opencode.ai/docs (Installation), https://www.npmjs.com/package/@opencode/cli |
| Aufruf | `opencode run --standalone --auto --archived --model "$MODEL" "$prompt"` | https://opencode.ai/docs/cli/commands |
| Modell | `opencode/<model-id>`, Standard `opencode/deepseek-v4.1-flash-free` | https://opencode.ai/docs/zen |
| Secret | `OPENCODE_API_KEY`, nur im Schritt des Agenten | https://opencode.ai/docs/console/harnesses |
| Was der Agent darf | `--auto` genehmigt alles, was nicht ausdrücklich verboten ist; Verbote stehen in `opencode.jsonc` (kein `git commit`/`push`, kein `gh pr`) | https://opencode.ai/docs/permissions |
| Actions gepinnt | `actions/checkout` v7.0.1 und `actions/setup-java` v6.3.0 per Commit-SHA wie in VL4 | |

Schutzmaßnahmen gegen Missbrauch:

- Issue-Titel, Issue-Text und Kommentar gelangen nur über Umgebungsvariablen in die Skripte, nie per `${{ }}`
  direkt in `run:` (Script Injection).
- `actions/checkout` mit `persist-credentials: false`; `GH_TOKEN` gibt es nur in den Schritten ohne Agent.
  Der Agent sieht nur `OPENCODE_API_KEY`.
- Änderungen an `.github/workflows/` kann der Workflow mit `GITHUB_TOKEN` nicht pushen (dafür fehlt die Berechtigung
  `workflows`); ein Agent kann sich so nicht selbst mehr Rechte verschaffen.
- `concurrency` pro Issue verhindert parallele Läufe für dasselbe Issue; `timeout-minutes: 30` begrenzt die Laufzeit.

## Hinweise für die Vorführung

- **Gratismodelle wechseln** häufig; manche werden „deprecated“ oder sind nur in bestimmten Ländern verfügbar.
  Vor der Vorlesung die Liste unter https://opencode.ai/docs/zen prüfen und ggf. `OPENCODE_MODEL` umstellen.
  Einige Gratismodelle verwenden Eingaben für Training (Abschnitt *Privacy* der Zen-Doku);
  DeepSeek V4.1 Flash Free arbeitet laut Doku ohne Speicherung.
- Ob die Gratismodelle in CI auch **ganz ohne** `OPENCODE_API_KEY` erreichbar sind, ist in der Doku nicht eindeutig
  beschrieben. Der dokumentierte Weg ist ein Key, daher setzt der Workflow ihn.
- Vor der Demo einmal mit einem kleinen Issue testen (Laufzeit, Modell, Rechte).
- Zum Nachbauen im eigenen Fork brauchen Studierende einen eigenen OpenCode-API-Key als Secret `OPENCODE_API_KEY`.
  In Forks sind Actions zunächst deaktiviert: im Fork unter *Actions* die Workflows erlauben.

## Quellen

- OpenCode CLI, `run` und Abschnitt CI: https://opencode.ai/docs/cli/commands
- OpenCode Zen, Modell-IDs, Gratismodelle, Privacy: https://opencode.ai/docs/zen
- Console-API-Key: https://opencode.ai/docs/console/harnesses
- Berechtigungen (V2-Format): https://opencode.ai/docs/permissions
- Alte GitHub-Integration (OpenCode 1): https://opencode.ai/docs/github
- Entfernung der Action, Changelog v2.2.0: https://github.com/anomalyco/opencode/blob/dev/CHANGELOG.md
- npm-Paket: https://www.npmjs.com/package/@opencode/cli
- GitHub: PRs von `github-actions[bot]` brauchen Freigabe: https://github.blog/changelog/2026-06-11-bot-created-pull-requests-can-run-workflows-if-approved/
- GitHub: Ereignis `issue_comment`: https://docs.github.com/en/actions/writing-workflows/choosing-when-your-workflow-runs/events-that-trigger-workflows#issue_comment
- GitHub: Script Injection vermeiden: https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions#understanding-the-risk-of-script-injections
