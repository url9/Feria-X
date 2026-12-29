#!/usr/bin/env sh
# Local verification: API-4 floor compile, pure-Java tests, static invariants.
set -eu

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$ROOT/tools/.build"
STUBS="$BUILD/stubs"
CLASSES="$BUILD/classes"

rm -rf "$STUBS" "$CLASSES"
mkdir -p "$STUBS" "$CLASSES"

find "$ROOT/tools/api4_stubs/src" -name '*.java' > "$BUILD/stub-sources.txt"
javac --release 8 -d "$STUBS" @"$BUILD/stub-sources.txt"
jar cf "$BUILD/api4-stubs.jar" -C "$STUBS" .

find "$ROOT/app/src/base/java" "$ROOT/app/src/test/java" -name '*.java' > "$BUILD/base-sources.txt"
# Compiling base against API-4 stubs only is the compile-time floor: any method
# introduced after Android 1.6 fails here even if guarded by an SDK_INT check.
javac --release 8 -Xlint:all,-deprecation -cp "$BUILD/api4-stubs.jar" \
    -d "$CLASSES" @"$BUILD/base-sources.txt"

java -cp "$CLASSES:$BUILD/api4-stubs.jar" feria.base.TestRunner
python3 "$ROOT/tools/check_sources.py" "${1:-}"
