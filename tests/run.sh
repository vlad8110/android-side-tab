#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h}/.."
SIDE_TAB_ROOT="$PWD"
source "$SIDE_TAB_ROOT/tools/env.sh"
rm -rf checks/jvm
mkdir -p checks/jvm
javac -d checks/jvm app/src/dev/vlad/socialmenu/{AppCatalog,SuggestionRanker,RecentAppOrder,EdgePosition,EdgeTouch,NotificationCounter,NotificationLedger,NotificationSwipe,ShortcutOrder}.java tests/*Test.java
for test_file in tests/*Test.java; do java -cp checks/jvm dev.vlad.socialmenu.${test_file:t:r}; done
