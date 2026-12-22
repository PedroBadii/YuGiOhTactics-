#!/usr/bin/env bash
set -euo pipefail

# Busca la carpeta donde está guardado este script (la raíz del repo)
CARPETA_REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Entra a esa carpeta para que funcionen las rutas relativas (como config/campeones.csv)
cd "$CARPETA_REPO"

# Compila el proyecto con Maven
mvn -q compile

# Por defecto inicia la interfaz gráfica. Usa --consola para abrir la versión de consola.
if [[ "${1:-}" == "--consola" ]]; then
    shift
    exec java -cp target/classes org.ayed.Main "$@"
fi

exec mvn -q exec:java