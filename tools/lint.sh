#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h:h}"
SIDE_TAB_ROOT="$PWD"
source tools/env.sh
mkdir -p build/reports/lint release/lint-project
cp release/AndroidManifest.xml release/lint-project/AndroidManifest.xml
for variant in core standalone; do
  if [[ "$variant" == core ]]; then project=app; classes=build/classes; else project=release/lint-project; classes=release/build/classes; fi
  "$SIDE_TAB_SDK/cmdline-tools/latest/bin/lint" --exitcode -Werror --showall --nolines --compile-sdk-version 36 --sdk-home "$SIDE_TAB_SDK" --java-language-level 8 --sources "$PWD/app/src" --classpath "$PWD/$classes" --resources "$PWD/app/res" --text "build/reports/lint/$variant.txt" --xml "build/reports/lint/$variant.xml" "$project"
done
