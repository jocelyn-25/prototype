#!/usr/bin/env bash
# Compila el código principal y las pruebas, y ejecuta todas las pruebas automatizadas.
# Termina con código 0 si todas pasan y 1 si alguna falla.
set -euo pipefail

# Se ubica la raíz del repositorio sin importar desde dónde se llame el script.
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

# Usa javac si está en el PATH; si solo hay un JRE con el módulo del compilador, lo invoca directamente.
if command -v javac >/dev/null 2>&1; then
  COMPILADOR=(javac)
else
  COMPILADOR=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi

rm -rf out
mkdir -p out/main out/test
find src/main/java -name "*.java" > out/fuentes-main.txt
find src/test/java -name "*.java" > out/fuentes-test.txt
"${COMPILADOR[@]}" -encoding UTF-8 -d out/main @out/fuentes-main.txt
"${COMPILADOR[@]}" -encoding UTF-8 -cp out/main -d out/test @out/fuentes-test.txt

java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/main:out/test universidad.prototipo.pruebas.marco.EjecutorPruebas
