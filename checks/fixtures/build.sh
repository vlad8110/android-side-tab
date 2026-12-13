#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h}"
SIDE_TAB_ROOT="${PWD:h:h}"
source "$SIDE_TAB_ROOT/tools/env.sh"
for fixture in notification macrodroid; do
  output="$SIDE_TAB_ROOT/checks/build/fixtures/$fixture"
  rm -rf "$output"
  mkdir -p "$output/classes" "$output/dex"
  "$BT/aapt2" link -I "$JAR" --manifest "$fixture/AndroidManifest.xml" -o "$output/unsigned.apk"
  javac --release 8 -cp "$JAR" -d "$output/classes" "$fixture"/src/**/*.java
  "$BT/d8" --min-api 33 --lib "$JAR" --output "$output/dex" "$output"/classes/**/*.class
  (cd "$output/dex" && zip -q -j ../unsigned.apk classes.dex)
  "$BT/zipalign" -f 4 "$output/unsigned.apk" "$output/aligned.apk"
  source "$SIDE_TAB_ROOT/tools/sign.sh"
  "$BT/apksigner" sign --ks "$SIDE_TAB_KEYSTORE" --ks-key-alias "$SIDE_TAB_KEY_ALIAS" --ks-pass env:SIDE_TAB_STORE_PASSWORD --key-pass env:SIDE_TAB_KEY_PASSWORD --out "$output/fixture.apk" "$output/aligned.apk"
done
