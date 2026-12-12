#!/bin/zsh
set -euo pipefail
cd -- "${0:A:h}"
SIDE_TAB_ROOT="$PWD"
source "$SIDE_TAB_ROOT/tools/env.sh"
mkdir -p release
python3 - <<'PY'
import xml.etree.ElementTree as E
A='{http://schemas.android.com/apk/res/android}';E.register_namespace('android',A);tree=E.parse('app/AndroidManifest.xml');root=tree.getroot();root.set(A+'versionCode','5');root.set(A+'versionName','1.4-tablet')
for permission in list(root.findall('uses-permission')):
 if permission.get(A+'name')=='android.permission.MANAGE_EXTERNAL_STORAGE':root.remove(permission)
E.SubElement(root,'uses-permission',{A+'name':'android.permission.POST_NOTIFICATIONS'})
E.SubElement(root,'supports-screens',{A+'smallScreens':'true',A+'normalScreens':'true',A+'largeScreens':'true',A+'xlargeScreens':'true',A+'anyDensity':'true'})
app=root.find('application');app.set(A+'label','Side Tab');app.set(A+'theme','@style/TabletPopupTheme');app.set(A+'debuggable','false');app.set(A+'icon','@mipmap/side_tab_launcher');app.set(A+'roundIcon','@mipmap/side_tab_launcher');app.set(A+'resizeableActivity','true')
E.SubElement(app,'meta-data',{A+'name':'side_tab_monochrome',A+'value':'true'})
activity=E.SubElement(app,'activity',{A+'name':'.TabletSetupActivity',A+'exported':'true',A+'theme':'@style/TabletSetupTheme'})
f=E.SubElement(activity,'intent-filter');E.SubElement(f,'action',{A+'name':'android.intent.action.MAIN'});E.SubElement(f,'category',{A+'name':'android.intent.category.LAUNCHER'})
for service in app.findall('service'):
 if service.get(A+'name')=='.NotificationTracker':service.set(A+'label','Side Tab notifications')
 if service.get(A+'name')=='.LockScreenTabService':service.set(A+'label','Side Tab on lock screen')
tree.write('release/AndroidManifest.xml',encoding='utf-8',xml_declaration=True)
PY
rm -rf release/build
mkdir -p release/build/classes release/build/dex release/build/generated
"$BT/aapt2" compile --dir app/res -o release/build/resources.zip
"$BT/aapt2" link -I "$JAR" --manifest release/AndroidManifest.xml --java release/build/generated -o release/build/unsigned.apk release/build/resources.zip
javac --release 8 -cp "$JAR" -d release/build/classes release/build/generated/dev/vlad/socialmenu/R.java app/src/dev/vlad/socialmenu/*.java
"$BT/d8" --min-api 33 --lib "$JAR" --output release/build/dex release/build/classes/dev/vlad/socialmenu/*.class
(cd release/build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 release/build/unsigned.apk release/build/aligned.apk
source "$SIDE_TAB_ROOT/tools/sign.sh"
"$BT/apksigner" sign --ks "$SIDE_TAB_KEYSTORE" --ks-key-alias "$SIDE_TAB_KEY_ALIAS" --ks-pass env:SIDE_TAB_STORE_PASSWORD --key-pass env:SIDE_TAB_KEY_PASSWORD --out release/SideTab-tablet.apk release/build/aligned.apk
"$BT/apksigner" verify --verbose release/SideTab-tablet.apk
