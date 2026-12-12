#!/bin/zsh
# Sourced only when a build is ready to sign.
SIDE_TAB_CUSTOM_KEY=${SIDE_TAB_KEYSTORE:-}
SIDE_TAB_KEYSTORE=${SIDE_TAB_KEYSTORE:-$SIDE_TAB_ROOT/.local/debug.keystore}
SIDE_TAB_KEY_ALIAS=${SIDE_TAB_KEY_ALIAS:-androiddebugkey}
export SIDE_TAB_STORE_PASSWORD=${SIDE_TAB_STORE_PASSWORD:-android}
export SIDE_TAB_KEY_PASSWORD=${SIDE_TAB_KEY_PASSWORD:-$SIDE_TAB_STORE_PASSWORD}
if [[ ! -f "$SIDE_TAB_KEYSTORE" ]]; then
  [[ -z "$SIDE_TAB_CUSTOM_KEY" ]] || { print -u2 'The configured signing keystore does not exist.'; return 1; }
  mkdir -p "$SIDE_TAB_ROOT/.local"
  keytool -genkeypair -keystore "$SIDE_TAB_KEYSTORE" -alias "$SIDE_TAB_KEY_ALIAS" -storepass:env SIDE_TAB_STORE_PASSWORD -keypass:env SIDE_TAB_KEY_PASSWORD -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Android Debug,O=Android,C=US' >/dev/null 2>&1
fi
