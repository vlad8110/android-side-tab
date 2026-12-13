#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h}"
SIDE_TAB_ROOT="$PWD"
source "$SIDE_TAB_ROOT/tools/env.sh"
rm -rf build/classes build/dex
mkdir -p build/classes build/dex build/generated
rm -f build/resources.zip
"$BT/aapt2" compile --dir app/res -o build/resources.zip
"$BT/aapt2" link -I "$JAR" --manifest app/AndroidManifest.xml --java build/generated -o build/unsigned.apk build/resources.zip
javac --release 8 -classpath "$JAR" -d build/classes build/generated/dev/vlad/socialmenu/R.java app/src/dev/vlad/socialmenu/*.java
"$BT/d8" --min-api 26 --lib "$JAR" --output build/dex build/classes/dev/vlad/socialmenu/*.class
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
source "$SIDE_TAB_ROOT/tools/sign.sh"
"$BT/apksigner" sign --ks "$SIDE_TAB_KEYSTORE" --ks-key-alias "$SIDE_TAB_KEY_ALIAS" --ks-pass env:SIDE_TAB_STORE_PASSWORD --key-pass env:SIDE_TAB_KEY_PASSWORD --out SocialMenu.apk build/aligned.apk
"$BT/apksigner" verify SocialMenu.apk
