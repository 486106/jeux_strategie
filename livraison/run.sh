#!/usr/bin/env bash
# run.sh - Compile, package et lance l'application du CC SINFLA1
# Usage : ./run.sh   (ou depuis n'importe où : bash /chemin/vers/run.sh)

set -e

# --- Se placer dans le répertoire du script (robuste au CWD) ---
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# --- Vérifications préliminaires ---
if ! command -v java >/dev/null 2>&1; then
    echo "Erreur : java n'est pas installé ou n'est pas dans le PATH." >&2
    exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo "Erreur : maven (mvn) n'est pas installé ou n'est pas dans le PATH." >&2
    exit 1
fi

JAR="dist/cc-sinfla1.jar"

# --- Compilation + packaging ---
echo "=== Compilation et packaging (mvn clean package) ==="
mvn -q clean package

# --- Vérification du JAR ---
if [ ! -f "$JAR" ]; then
    echo "Erreur : le JAR '$JAR' n'a pas été généré." >&2
    echo "Vérifie le <outputDirectory> du maven-jar-plugin dans pom.xml." >&2
    exit 1
fi

# --- Lancement ---
echo
echo "=== Lancement de $JAR ==="
java -jar "$JAR"