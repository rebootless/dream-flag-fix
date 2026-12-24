#!/usr/bin/env bash

# Requirement: bash, curl, tar, unzip
# 1.20.1 (forge 47)

set -euo pipefail
cd "$(dirname "$0")"

TOOLS=.tools
JDK_DIR="$TOOLS/jdk"
GRADLE_VER=8.5
GRADLE_DIR="$TOOLS/gradle-$GRADLE_VER"

case "$(uname -s)" in Linux) os=linux;; Darwin) os=mac;; *) echo "Unsupported OS"; exit 1;; esac
case "$(uname -m)" in x86_64|amd64) arch=x64;; aarch64|arm64) arch=aarch64;; *) echo "Unsupported arch"; exit 1;; esac

mkdir -p "$TOOLS"

if [ ! -x "$JDK_DIR/bin/java" ] && [ ! -x "$JDK_DIR/Contents/Home/bin/java" ]; then
    echo ">> Downloading JDK 17"
    rm -rf "$JDK_DIR" && mkdir -p "$JDK_DIR"
    cos=$os; [ "$os" = mac ] && cos=macos
    curl -fL -o "$TOOLS/jdk.tar.gz" "https://api.adoptium.net/v3/binary/latest/17/ga/$os/$arch/jdk/hotspot/normal/eclipse" \
        || curl -fL -o "$TOOLS/jdk.tar.gz" "https://corretto.aws/downloads/latest/amazon-corretto-17-$arch-$cos-jdk.tar.gz"
    tar -xzf "$TOOLS/jdk.tar.gz" -C "$JDK_DIR" --strip-components=1 && rm "$TOOLS/jdk.tar.gz"
fi
if [ -d "$JDK_DIR/Contents/Home" ]; then export JAVA_HOME="$PWD/$JDK_DIR/Contents/Home"; else export JAVA_HOME="$PWD/$JDK_DIR"; fi
export PATH="$JAVA_HOME/bin:$PATH"

if [ ! -x "$GRADLE_DIR/bin/gradle" ]; then
    echo ">> Downloading Gradle $GRADLE_VER"
    curl -fL -o "$TOOLS/gradle.zip" "https://services.gradle.org/distributions/gradle-$GRADLE_VER-bin.zip"
    unzip -q "$TOOLS/gradle.zip" -d "$TOOLS" && rm "$TOOLS/gradle.zip"
fi

echo ">> Building..."
"$GRADLE_DIR/bin/gradle" --no-daemon build "$@"
echo ">> Done:"; ls build/libs/*.jar
