#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
JAR="SIGEP-911-1.0.0.jar"
[ -f "$JAR" ] || JAR="target/SIGEP-911-1.0.0.jar"
if [ ! -f "$JAR" ]; then
  echo "No se encontro SIGEP-911-1.0.0.jar. Ejecute: mvn clean package"
  exit 1
fi
exec java -Dsigep.home="$PWD" -jar "$JAR"
