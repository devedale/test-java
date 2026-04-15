#!/usr/bin/env bash
# build.sh — Compila il progetto e produce Rubrica.jar
#
# Uso:
#   ./build.sh            compila e produce target/Rubrica.jar
#   ./build.sh test       esegue tutti i test (unit + sistema)
#   ./build.sh run        compila e avvia l'applicazione
#   ./build.sh clean      rimuove i file compilati
#   ./build.sh package    crea il pacchetto di consegna (consegna.zip)

set -e

JAR_NAME="Rubrica.jar"
JAR_PATH="target/$JAR_NAME"

case "${1:-build}" in

  build)
    echo "==> Compilazione in corso..."
    mvn package -DskipTests -q
    echo "==> JAR prodotto: $JAR_PATH"
    ;;

  test)
    echo "==> Esecuzione di tutti i test (unit + sistema)..."
    mvn verify
    ;;

  run)
    if [ ! -f "$JAR_PATH" ]; then
      echo "==> JAR non trovato. Compilazione in corso..."
      mvn package -DskipTests -q
    fi
    echo "==> Avvio Rubrica..."
    java -jar "$JAR_PATH"
    ;;

  clean)
    echo "==> Pulizia..."
    mvn clean -q
    echo "==> Cartella target rimossa."
    ;;

  package)
    echo "==> Creazione pacchetto di consegna..."
    mvn package -DskipTests -q

    # Crea la struttura di consegna base
    DIST_DIR="dist"
    rm -rf "$DIST_DIR"
    mkdir -p "$DIST_DIR"

    cp "$JAR_PATH" "$DIST_DIR/$JAR_NAME"

    # schema_database.sql — obbligatorio per EX-05
    cp "schema_database.sql" "$DIST_DIR/schema_database.sql"

    # credenziali_database.properties:
    #   - se esiste il file reale (con le proprie credenziali) → include quello
    #   - altrimenti → include il template .example da personalizzare
    if [ -f "credenziali_database.properties" ]; then
      cp "credenziali_database.properties" "$DIST_DIR/credenziali_database.properties"
    else
      cp "credenziali_database.properties.example" "$DIST_DIR/credenziali_database.properties"
    fi

    # Crea l'archivio zip e lo rinomina senza estensione per la spedizione via email
    if command -v zip >/dev/null 2>&1; then
      zip -j "consegna.zip" "$DIST_DIR"/* > /dev/null
    else
      (cd "$DIST_DIR" && python3 -c "
import zipfile, os, sys
with zipfile.ZipFile('../consegna.zip', 'w', zipfile.ZIP_DEFLATED) as z:
    for f in os.listdir('.'):
        z.write(f)
print('zip creato')
")
    fi
    cp "consegna.zip" "consegna"

    echo ""
    echo "==> Pacchetto creato:"
    echo "    consegna.zip  — archivio completo"
    echo "    consegna      — stesso file, senza estensione (per invio via email)"
    echo ""
    echo "    Contenuto:"
    ls -lh "$DIST_DIR/"
    ;;

  *)
    echo "Uso: $0 [build|test|run|clean|package]"
    exit 1
    ;;

esac
