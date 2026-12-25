#!/usr/bin/env bash
# Packages a platform jar with its own Java runtime, so no installed Java is required.
# jpackage can't cross-build: this has to run on the platform the jar is for.
#
# Usage: packaging/standalone.sh <platform> <version>
#   platform: linux, linux-aarch64, mac, mac-aarch64 or win
set -euo pipefail

platform=$1
version=$2
cd "$(dirname "$0")/.."

work=build/standalone
out=build/dist
rm -rf "$work"
mkdir -p "$work/input" "$work/image" "$out"
cp "build/libs/gnuman-$platform-$version.jar" "$work/input/gnuman.jar"

# macOS only accepts numeric versions: 1.0.9a => 1.0.9
app_version=$(printf '%s' "$version" | sed -E 's/^([0-9]+(\.[0-9]+){0,2}).*/\1/')

args=()
case $platform in
    mac*) args+=(--icon packaging/gnuman.icns --mac-package-identifier de.hshannover.inform.gnuman) ;;
    win*) args+=(--icon packaging/gnuman.ico) ;;
    *)    args+=(--icon packaging/gnuman.png) ;;
esac

# The modules are the ones JavaFX and the game need, found with jdeps.
jpackage \
    --type app-image \
    --name Gnuman \
    --app-version "$app_version" \
    --vendor "Marc Herschel" \
    --input "$work/input" \
    --main-jar gnuman.jar \
    --main-class de.hshannover.inform.gnuman.Main \
    --java-options --enable-native-access=ALL-UNNAMED \
    --add-modules java.net.http,java.scripting,jdk.jfr,jdk.jsobject,jdk.unsupported,jdk.unsupported.desktop,jdk.xml.dom \
    --jlink-options "--strip-java-debug-attributes --no-header-files --no-man-pages --strip-native-commands --compress zip-6" \
    --dest "$work/image" \
    "${args[@]}"

name=$PWD/$out/gnuman-$platform-$version-standalone
cd "$work/image"
case $platform in
    mac*) ditto -c -k --keepParent Gnuman.app "$name.zip" ;;
    win*) 7z a -tzip -bso0 "../../../$out/${name##*/}.zip" Gnuman ;;
    *)    tar czf "$name.tar.gz" Gnuman ;;
esac
