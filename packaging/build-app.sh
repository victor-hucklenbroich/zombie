#!/usr/bin/env bash
# Builds a self-contained executable app for the macOS or Linux.
set -euo pipefail
cd "$(dirname "$0")/.."

APP_NAME="Zombie"
APP_VERSION="1.0.0"
MAIN_JAR="Zombie.jar"
MAIN_CLASS="de.victorhucklenbroich.zombie.Launcher"
ICON_SRC="src/main/resources/images/icon.png"
DEST="dist"

case "$(uname -s)/$(uname -m)" in
    Darwin/arm64)        FX_PLATFORM="mac-aarch64" ;;
    Darwin/x86_64)       FX_PLATFORM="mac" ;;
    Linux/aarch64|Linux/arm64) FX_PLATFORM="linux-aarch64" ;;
    Linux/x86_64)        FX_PLATFORM="linux" ;;
    *)
        echo "Unsupported host '$(uname -s)/$(uname -m)'. On Windows run build-app.ps1." >&2
        exit 1
        ;;
esac

echo ">> Building fat jar for $FX_PLATFORM [mvn -Pdist clean package]"
mvn -Pdist -q -Djavafx.platform="$FX_PLATFORM" clean package

STAGE="target/app-input"
rm -rf "$STAGE" "$DEST"
mkdir -p "$STAGE" "$DEST"
cp "target/$MAIN_JAR" "$STAGE/"

ICON_ARGS=()
case "$(uname -s)" in
    Darwin)
        if [ -f "$ICON_SRC" ]; then
            ICNS="target/$APP_NAME.icns"
            ICONSET="target/$APP_NAME.iconset"
            rm -rf "$ICONSET"
            mkdir -p "$ICONSET"
            for px in 16 32 128 256 512; do
                sips -z "$px" "$px" "$ICON_SRC" --out "$ICONSET/icon_${px}x${px}.png" >/dev/null
                sips -z $((px * 2)) $((px * 2)) "$ICON_SRC" --out "$ICONSET/icon_${px}x${px}@2x.png" >/dev/null
            done
            iconutil -c icns "$ICONSET" -o "$ICNS"
            ICON_ARGS=(--icon "$ICNS")
        fi
        ;;
    Linux)
        [ -f "$ICON_SRC" ] && ICON_ARGS=(--icon "$ICON_SRC")
        ;;
    *)
        echo "Unsupported OS '$(uname -s)'. On Windows run build-app.ps1." >&2
        exit 1
        ;;
esac

echo ">> Running jpackage"
jpackage \
    --type app-image \
    --name "$APP_NAME" \
    --app-version "$APP_VERSION" \
    --input "$STAGE" \
    --main-jar "$MAIN_JAR" \
    --main-class "$MAIN_CLASS" \
    --add-modules java.se,jdk.unsupported \
    --dest "$DEST" \
    "${ICON_ARGS[@]}"

echo ">> Done"
echo ">> App is in: $DEST/"
