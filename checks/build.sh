#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h}"
SIDE_TAB_ROOT="${PWD:h}"
source "$SIDE_TAB_ROOT/tools/env.sh"
rm -rf build/classes build/dex
mkdir -p build/classes build/dex
"$BT/aapt2" compile --dir res -o build/resources.zip
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A assets -o build/unsigned.apk build/resources.zip
javac --release 8 -cp "$JAR:../build/classes" -d build/classes src/dev/vlad/socialmenu/*.java
"$BT/d8" --min-api 33 --lib "$JAR" --classpath ../build/classes --output build/dex build/classes/dev/vlad/socialmenu/*.class
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
source "$SIDE_TAB_ROOT/tools/sign.sh"
"$BT/apksigner" sign --ks "$SIDE_TAB_KEYSTORE" --ks-key-alias "$SIDE_TAB_KEY_ALIAS" --ks-pass env:SIDE_TAB_STORE_PASSWORD --key-pass env:SIDE_TAB_KEY_PASSWORD --out CardFlowCheck.apk build/aligned.apk
