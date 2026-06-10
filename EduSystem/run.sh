#!/bin/bash
# ─────────────────────────────────────────────────────
#  Скрипт збірки та запуску EduSystem
# ─────────────────────────────────────────────────────
set -e

ROOT="$(cd "$(dirname "$0")" && pwd)"
SRC="$ROOT/src/main/java"
OUT="$ROOT/out"

echo ">>> Компіляція..."
mkdir -p "$OUT"
find "$SRC" -name "*.java" | xargs javac -d "$OUT" -encoding UTF-8

echo ">>> Запуск..."
cd "$ROOT"
java -cp "$OUT" edu.Main
