#!/bin/zsh
# Sourced by build/test scripts after SIDE_TAB_ROOT is set.
if [[ -z ${JAVA_HOME:-} ]]; then
  for java_candidate in /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home; do
    if [[ -x "$java_candidate/bin/javac" ]]; then export JAVA_HOME="$java_candidate"; break; fi
  done
fi
if [[ -n ${JAVA_HOME:-} ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
SIDE_TAB_SDK=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}
if [[ -z "$SIDE_TAB_SDK" ]]; then
  if [[ -d "$HOME/Library/Android/sdk" ]]; then SIDE_TAB_SDK="$HOME/Library/Android/sdk"; else SIDE_TAB_SDK="$HOME/Android/Sdk"; fi
fi
BT="$SIDE_TAB_SDK/build-tools/${ANDROID_BUILD_TOOLS_VERSION:-36.0.0}"
JAR="$SIDE_TAB_SDK/platforms/android-${ANDROID_API_LEVEL:-36}/android.jar"
[[ -x "$BT/aapt2" && -f "$JAR" ]] || { print -u2 'Install Android SDK platform 36 and build-tools 36.0.0, or set the SDK version variables.'; return 1; }
