#!/usr/bin/env bash
# Compila el código principal y ejecuta la demostración del patrón Prototype.
set -euo pipefail

# Se ubica la raíz del repositorio sin importar desde dónde se llame el script.
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

if command -v javac >/dev/null 2>&1; then
  COMPILADOR=(javac)
else
  COMPILADOR=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi

rm -rf out/main
mkdir -p out/main
find src/main/java -name "*.java" > out/fuentes-main.txt
"${COMPILADOR[@]}" -encoding UTF-8 -d out/main @out/fuentes-main.txt

java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/main universidad.prototipo.Demostracion
