#!/usr/bin/env bash
# =============================================================================
# ralph.sh – LEHRBEISPIEL für einen "Ralph-Loop" (VL5 CCDO, TH Brandenburg)
#
# Bewusst einfach gehalten, nicht für den produktiven Einsatz gedacht.
# Pro Durchlauf:
#   1. ältestes offenes Issue mit Label "ready-for-agent" holen (ohne Label "spec")
#   2. OpenCode headless mit PROMPT.md + Issue-Text starten (opencode run)
#   3. ./mvnw verify ausführen
#   4. nur bei grünem Build: Branch agent/issue-<nr>, Commit, Push, PR "Closes #<nr>"
#      sonst: abbrechen, der Branch bleibt lokal zur Analyse liegen
# Jeder Schritt wird in progress.txt protokolliert.
#
# Aufruf:   ./ralph.sh          (höchstens 5 Durchläufe)
#           ./ralph.sh 2        (höchstens 2 Durchläufe)
# Optional: OPENCODE_MODEL=opencode/big-pickle ./ralph.sh
#
# Achtung: Der Agent läuft mit --auto, d. h. er darf ohne Rückfrage Dateien ändern und
# Befehle ausführen, soweit opencode.jsonc sie nicht verbietet. Nur in einem Übungs-Repo
# ohne Secrets verwenden.
# =============================================================================
set -euo pipefail

MAX_ITERATIONS="${1:-5}"
MODEL="${OPENCODE_MODEL:-opencode/deepseek-v4.1-flash-free}"
BASE_BRANCH="${BASE_BRANCH:-main}"
READY_LABEL="ready-for-agent"
SPEC_LABEL="spec"
PROGRESS_FILE="progress.txt"
LOG_DIR=".ralph"

log() {
  # Ausgabe auf der Konsole und in progress.txt
  echo "$(date '+%Y-%m-%d %H:%M:%S') $*" | tee -a "$PROGRESS_FILE"
}

fail() {
  log "ABBRUCH: $*"
  exit 1
}

# --- Vorbedingungen prüfen ----------------------------------------------------
cd "$(dirname "$0")"

case "$MAX_ITERATIONS" in
  '' | *[!0-9]*) fail "Argument muss eine Zahl sein (maximale Durchläufe), z. B. ./ralph.sh 3" ;;
esac

for cmd in git gh opencode; do
  command -v "$cmd" > /dev/null || fail "'$cmd' nicht gefunden, siehe docs/lokaler-agent-loop.md (Voraussetzungen)"
done

[ -f PROMPT.md ] || fail "PROMPT.md fehlt"
[ -z "$(git status --porcelain)" ] || fail "Arbeitsverzeichnis nicht sauber, bitte erst committen oder verwerfen"

# Ziel-Repo für gh: in einem Fork sonst womöglich das Original-Repo
REPO="$(gh repo set-default --view 2> /dev/null || true)"
[ -n "$REPO" ] || fail "Kein Standard-Repo für gh, bitte: gh repo set-default <IHR-KONTO>/ccdo-vl5-agentic-todo"

mkdir -p "$LOG_DIR"
log "Start: Repo $REPO, Modell $MODEL, höchstens $MAX_ITERATIONS Durchläufe"

# --- Schleife -----------------------------------------------------------------
for ((i = 1; i <= MAX_ITERATIONS; i++)); do
  log "--- Durchlauf $i von $MAX_ITERATIONS"

  # immer vom aktuellen Stand des Basis-Branches ausgehen
  git switch --quiet "$BASE_BRANCH"
  git pull --quiet --ff-only

  # ältestes offenes Issue mit ready-for-agent, aber ohne spec (Eltern-/Spec-Issue)
  ISSUE="$(gh issue list --repo "$REPO" --label "$READY_LABEL" --state open --limit 100 \
    --json number,createdAt,labels \
    --jq "[.[] | select(all(.labels[]; .name != \"$SPEC_LABEL\"))] | sort_by(.createdAt) | .[0].number // empty")"

  if [ -z "$ISSUE" ]; then
    log "Keine offenen Issues mit Label $READY_LABEL mehr, fertig."
    exit 0
  fi

  TITLE="$(gh issue view "$ISSUE" --repo "$REPO" --json title --jq .title)"
  BODY="$(gh issue view "$ISSUE" --repo "$REPO" --json body --jq .body)"
  BRANCH="agent/issue-$ISSUE"
  log "Issue #$ISSUE: $TITLE -> Branch $BRANCH"

  git switch --quiet -c "$BRANCH" || fail "Branch $BRANCH existiert schon (lokal), bitte prüfen"

  PROMPT="$(cat PROMPT.md)

---
## Issue #$ISSUE: $TITLE

$BODY"

  # Agent headless starten; Ausgabe zusätzlich in .ralph/issue-<nr>.log
  if ! opencode run --auto --archived --model "$MODEL" "$PROMPT" \
    2>&1 | tee "$LOG_DIR/issue-$ISSUE.log"; then
    fail "OpenCode mit Fehler beendet (Log: $LOG_DIR/issue-$ISSUE.log)"
  fi

  if [ -z "$(git status --porcelain)" ]; then
    fail "Agent hat nichts geändert (Issue #$ISSUE), bitte Issue präzisieren"
  fi

  # Rückkopplung: nur ein grüner Build wird committet
  if ! ./mvnw -B -q verify > "$LOG_DIR/verify-$ISSUE.log" 2>&1; then
    fail "Build rot für Issue #$ISSUE (Log: $LOG_DIR/verify-$ISSUE.log), Branch $BRANCH bleibt lokal"
  fi
  log "Build grün für Issue #$ISSUE"

  git add -A
  git commit --quiet -m "Issue #$ISSUE: $TITLE"
  git push --quiet -u origin "$BRANCH"

  PR_URL="$(gh pr create --repo "$REPO" --base "$BASE_BRANCH" --head "$BRANCH" \
    --title "Issue #$ISSUE: $TITLE" \
    --body "Closes #$ISSUE

Automatisch erzeugt von ralph.sh (Modell \`$MODEL\`). \`./mvnw verify\` war lokal grün.
Bitte vor dem Merge reviewen (Checkliste in docs/lokaler-agent-loop.md).")"

  # Label entfernen, damit der nächste Durchlauf das Issue nicht erneut nimmt
  gh issue edit "$ISSUE" --repo "$REPO" --remove-label "$READY_LABEL" > /dev/null
  log "PR angelegt: $PR_URL"
done

git switch --quiet "$BASE_BRANCH"
log "Maximale Anzahl von $MAX_ITERATIONS Durchläufen erreicht, Ende."
