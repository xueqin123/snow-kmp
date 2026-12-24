#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

java_major() {
    local java_bin="$1/bin/java"
    [[ -x "$java_bin" ]] || return 1
    "$java_bin" -version 2>&1 | awk -F'"' '/version/ { split($2, v, "."); print v[1]; exit }'
}

# Gradle 9 需要 JDK 17+。优先使用已有的 JAVA_HOME，否则尝试 IDE 自带的 JBR。
if [[ -z "${JAVA_HOME:-}" ]] || ! [[ -x "$JAVA_HOME/bin/java" ]] || (( $(java_major "$JAVA_HOME") < 17 )); then
    for candidate in \
        "/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
        "$HOME/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home" \
        "/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"; do
        if [[ -x "$candidate/bin/java" ]] && (( $(java_major "$candidate") >= 17 )); then
            export JAVA_HOME="$candidate"
            break
        fi
    done
fi

if [[ -z "${JAVA_HOME:-}" ]] || (( $(java_major "$JAVA_HOME") < 17 )); then
    echo "需要 JDK 17+ 才能运行 Gradle，请先设置 JAVA_HOME。" >&2
    exit 1
fi

exec ./gradlew :imsdkCommon:generateCommonMainProtos "$@"
