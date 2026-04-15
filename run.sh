#!/usr/bin/env bash
# run.sh — Avvia Rubrica in Docker con X11 forwarding automatico
#          In entrambe le modalità (FILE e DB) avvia i test automatici in parallelo
#
# Comportamento intelligente al secondo avvio:
#   - container fermo (stessa modalità) → riavvio rapido senza rebuild
#   - container in esecuzione           → avviso (l'app è già aperta)
#   - container assente / cambio modo   → build completa
#
# Uso:
#   ./run.sh           → modalità FILE: avvia app + test in parallelo
#   ./run.sh --file    → come sopra (esplicito)
#   ./run.sh --db      → modalità DATABASE (MySQL); app + test in parallelo
#   ./run.sh --rebuild → forza ricostruzione immagine (modalità FILE)
#   ./run.sh --stop    → ferma e rimuove i container
#   ./run.sh --reset   → ferma, rimuove container E volumi (cancella tutti i dati)
#   ./run.sh --logs    → mostra i log dell'ultimo avvio
#   ./run.sh --help    → mostra questo messaggio

set -uo pipefail
# Nota: -e (exit-on-error) volutamente assente — avvia_app usa `return 1` come
# segnale "già in esecuzione", non come errore fatale.

DB_MODE=false
FORCE_REBUILD=false
COMPOSE_BASE="docker-compose.yml"
COMPOSE_DB="docker-compose.db.yml"

# ─── Parsing argomenti ────────────────────────────────────────────────────────
case "${1:-}" in
  --db)
    DB_MODE=true
    ;;
  --file)
    DB_MODE=false   # esplicito (equivale al default)
    ;;
  --rebuild)
    FORCE_REBUILD=true
    ;;
  --stop)
    echo "Fermo i container..."
    docker-compose -f "$COMPOSE_BASE" -f "$COMPOSE_DB" down 2>/dev/null || \
      docker-compose -f "$COMPOSE_BASE" down
    echo "Container fermati."
    exit 0
    ;;
  --reset)
    echo "⚠ Questo comando cancella tutti i dati (volumi Docker inclusi)."
    read -rp "Sei sicuro? [s/N] " risposta
    if [[ "$risposta" =~ ^[sS]$ ]]; then
      docker-compose -f "$COMPOSE_BASE" -f "$COMPOSE_DB" down -v 2>/dev/null || \
        docker-compose -f "$COMPOSE_BASE" down -v
      echo "Container e volumi rimossi."
    else
      echo "Annullato."
    fi
    exit 0
    ;;
  --logs)
    docker-compose -f "$COMPOSE_BASE" logs --tail=50
    exit 0
    ;;
  --help|-h)
    grep '^#' "$0" | sed 's/^# \?//'
    exit 0
    ;;
  "")
    # default: modalità file
    ;;
  *)
    echo "Argomento non riconosciuto: $1"
    echo "Usa ./run.sh --help per la guida."
    exit 1
    ;;
esac

# ─── Verifica prerequisiti ────────────────────────────────────────────────────
if ! command -v docker >/dev/null 2>&1; then
  echo "ERRORE: docker non trovato. Installa Docker Desktop o Docker Engine."
  exit 1
fi
if ! command -v docker-compose >/dev/null 2>&1; then
  echo "ERRORE: docker-compose non trovato."
  exit 1
fi

# ─── Controlla display X11 ────────────────────────────────────────────────────
if [[ -z "${DISPLAY:-}" ]]; then
  echo "ERRORE: la variabile DISPLAY non è impostata."
  echo ""
  echo "Soluzioni:"
  echo "  • Desktop Linux nativo: apri un terminale grafico (es. GNOME Terminal)"
  echo "  • SSH con X11:          connettiti con  ssh -X utente@host"
  echo "  • WSL2:                 avvia VcXsrv o X410, poi:  export DISPLAY=:0"
  exit 1
fi

# ─── Permessi X11 ─────────────────────────────────────────────────────────────
# Monta il socket X11 e ~/.Xauthority: nessun xhost necessario.
if [[ ! -f "${HOME}/.Xauthority" ]]; then
  echo "Avviso: ~/.Xauthority non trovato — la finestra potrebbe non aprirsi."
  echo "  Prova: touch ~/.Xauthority  poi riavvia la sessione grafica."
fi

# ─── Funzione avvio smart (gestisce container già esistenti) ──────────────────
# Uso: avvia_app <container> [--force] <compose_args...>
#   --force  → ricrea sempre il container (es. cambio modalità FILE↔DB)
avvia_app() {
  local container="$1"; shift
  local forza=false
  if [[ "${1:-}" == "--force" ]]; then forza=true; shift; fi
  local compose_args=("$@")

  if docker ps --format '{{.Names}}' | grep -q "^${container}$"; then
    # Container già in esecuzione: l'app è già aperta
    echo "  Il container '${container}' è già in esecuzione."
    echo "  Chiudi prima la finestra Rubrica oppure usa: ./run.sh --stop"
    return 1
  elif [[ "$forza" == false ]] && [[ "$FORCE_REBUILD" == false ]] \
       && docker ps -a --format '{{.Names}}' | grep -q "^${container}$"; then
    # Container fermo: controlla se la modalità corrisponde a quella richiesta.
    # Se il container era in DB mode ma ora vogliamo FILE (o viceversa), ricrea.
    local container_mode
    container_mode=$(docker inspect "${container}" \
      --format '{{range .Config.Env}}{{println .}}{{end}}' 2>/dev/null \
      | grep "^PERSISTENCE_TYPE=" | cut -d= -f2)
    # modalità corrente: se DB_MODE=true → "db", altrimenti "file" (o vuoto)
    local requested_mode="file"
    [[ "$DB_MODE" == true ]] && requested_mode="db"

    if [[ "${container_mode:-file}" != "$requested_mode" ]]; then
      echo "  Container '${container}' era in modalità '${container_mode:-file}', richiesta '${requested_mode}' — ricreazione..."
      docker-compose "${compose_args[@]}" rm -f 2>/dev/null || true
      docker-compose "${compose_args[@]}" up --build
    else
      # Stessa modalità: riavvio rapido senza rebuild
      echo "  Container '${container}' trovato fermo — riavvio rapido (no rebuild)..."
      docker start -ai "${container}"
    fi
  else
    # Ricreazione necessaria: cambio modalità, --rebuild, o prima esecuzione.
    # Rimuovi prima per evitare KeyError:'ContainerConfig' su docker-compose
    # 1.29.2 con Docker Engine ≥ 25 (campo rimosso dall'API).
    docker-compose "${compose_args[@]}" rm -f 2>/dev/null || true
    docker-compose "${compose_args[@]}" up --build
  fi
}

# ─── Funzione test in background ─────────────────────────────────────────────
avvia_test_bg() {
  (
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "  TEST AUTOMATICI — avvio alle $(date '+%H:%M:%S')"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    if command -v mvn >/dev/null 2>&1; then
      if mvn verify -B 2>&1 | tee test-output.log | grep -E "Tests run:|BUILD|ERROR|FAILURE" ; then
        echo ""
        echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
        echo "  [TEST] Completati — log completo: test-output.log"
        echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
      fi
    else
      echo "  [TEST] mvn non trovato — test saltati."
      echo "         Installa JDK 21 + Maven 3.8 per eseguire i test automatici."
    fi
  ) &
  TEST_PID=$!
}

# ─── Avvio ────────────────────────────────────────────────────────────────────
if [[ "$DB_MODE" == true ]]; then
  echo ""
  echo "╔══════════════════════════════════════════════════════════╗"
  echo "║  Rubrica — modalità DATABASE                             ║"
  echo "║  App e test automatici avviati in parallelo              ║"
  echo "╚══════════════════════════════════════════════════════════╝"
  echo ""
  echo "  → Il container viene sempre ricreato per applicare la modalità DB."
  echo "  → Prima avvio: attendi ~20s per l'inizializzazione del database"
  echo "  [TEST] mvn verify in background — output in test-output.log"
  echo ""

  avvia_test_bg

  # --force: ricrea sempre — il container file-mode non ha le variabili DB
  avvia_app "rubrica-app" --force -f "$COMPOSE_BASE" -f "$COMPOSE_DB"

  if kill -0 "$TEST_PID" 2>/dev/null; then
    echo ""
    echo "  [TEST] Attendo il completamento dei test automatici..."
    wait "$TEST_PID"
  fi
else
  echo ""
  echo "╔══════════════════════════════════════════════════════════╗"
  echo "║  Rubrica — modalità FILE                                 ║"
  echo "║  App e test automatici avviati in parallelo              ║"
  echo "╚══════════════════════════════════════════════════════════╝"
  echo ""
  if [[ "$FORCE_REBUILD" == true ]]; then
    echo "  [REBUILD] Ricostruzione forzata dell'immagine Docker..."
  fi
  echo "  [APP]  avvio container Docker..."
  echo "  [TEST] mvn verify in background — output in test-output.log"
  echo ""

  avvia_test_bg

  # ─── App Docker ───────────────────────────────────────────────────────────
  # FORCE_REBUILD=true (flag globale) fa scattare la ricreazione in avvia_app
  avvia_app "rubrica-app" -f "$COMPOSE_BASE"

  # Quando l'app si chiude, aspetta il completamento dei test se ancora in corso
  if kill -0 "$TEST_PID" 2>/dev/null; then
    echo ""
    echo "  [TEST] Attendo il completamento dei test automatici..."
    wait "$TEST_PID"
  fi
fi
