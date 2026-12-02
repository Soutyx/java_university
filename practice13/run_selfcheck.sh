#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name '*.java' -print > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
java -Dfile.encoding=UTF-8 -cp out ru.edu.pr13.SelfCheck
