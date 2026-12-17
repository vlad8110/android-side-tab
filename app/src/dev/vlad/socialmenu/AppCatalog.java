package dev.vlad.socialmenu;
import java.util.*;
import java.util.function.Predicate;
final class AppCatalog {
 static final class Entry {
  final String label,pkg,activity;
  Entry(String label,String pkg){this(label,pkg,null);}
  Entry(String label,String pkg,String activity){this.label=label;this.pkg=pkg;this.activity=activity;}
  String target(){return activity==null?pkg:pkg+"/"+activity;}
  static String packageOf(String target){int slash=target.indexOf('/');return slash<0?target:target.substring(0,slash);}
  static Entry fromTarget(String label,String target){
   int slash=target.indexOf('/');
   return new Entry(label,packageOf(target),slash<0?null:target.substring(slash+1));
  }
 }
 static final List<Entry> CONFIGURED=Collections.unmodifiableList(Arrays.asList(
  new Entry("Instagram","com.instagram.android"),
  new Entry("Facebook","com.facebook.katana"),
  new Entry("Threads","com.instagram.barcelona"),
  new Entry("X","com.twitter.android"),
  new Entry("TikTok","com.zhiliaoapp.musically"),
  new Entry("Reddit","com.reddit.frontpage"),
  new Entry("Messenger","com.facebook.orca"),
  new Entry("WhatsApp","com.whatsapp"),
  new Entry("Truth Social","com.truthsocial.android.app"),
  new Entry("Bumble","com.bumble.app"),
  new Entry("Tinder","com.tinder"),
  new Entry("Plenty of Fish","com.pof.android"),
  new Entry("BLK","com.affinityapps.blk")
 ));
 static final List<Entry> DEVELOPMENT=Collections.unmodifiableList(Arrays.asList(
  new Entry("AutoBridge","dev.autobridge.phone"),
  new Entry("Dev AutoBridge","dev.autobridge.dev.phone"),
  new Entry("FolderSync","dk.tacit.android.foldersync.lite"),
  new Entry("Termux","com.termux"),
  new Entry("GitHub","com.github.android"),
  new Entry("Checkpoint","dev.checkpoint.app"),
  new Entry("Play Console","com.google.android.apps.playconsole"),
  new Entry("Linear","app.linear"),
  new Entry("Tailscale","com.tailscale.ipn"),
  new Entry("MacroDroid","com.arlosoft.macrodroid"),
  new Entry("Home Assistant","io.homeassistant.companion.android"),
  new Entry("LocalSend","org.localsend.localsend_app")
 ));
 static final List<Entry> SETTINGS=Collections.unmodifiableList(Arrays.asList(
  new Entry("Settings","com.android.settings"),
  new Entry("Good Lock","com.samsung.android.goodlock"),
  new Entry("Theme Park","com.samsung.android.themedesigner"),
  new Entry("Keys Cafe","com.samsung.android.keyscafe"),
  new Entry("Sound Assistant","com.samsung.android.soundassistant"),
  new Entry("Sound Assistant","com.samsung.android.setting.multisound"),
  new Entry("One Hand Operation+","com.samsung.android.sidegesturepad"),
  new Entry("One Hand Operation+","com.sec.android.easyonehand"),
  new Entry("Home Up","com.samsung.android.app.homestar"),
  new Entry("QuickStar","com.samsung.android.qstuner"),
  new Entry("LockStar","com.samsung.systemui.lockstar"),
  new Entry("RegiStar","com.samsung.android.app.galaxyregistry"),
  new Entry("NotiStar","com.samsung.systemui.notilus"),
  new Entry("Good Guardians","com.android.samsung.utilityapp"),
  new Entry("Display Assistant","com.samsung.android.displayassistant"),
  new Entry("Camera Assistant","com.samsung.android.app.cameraassistant"),
  new Entry("Good Catch","com.samsung.android.app.goodcatch"),
  new Entry("Modes and Routines","com.samsung.android.app.routines"),
  new Entry("Routines+","com.samsung.android.app.routineplus"),
  new Entry("Smart Launcher","ginlemon.flowerfree"),
  new Entry("Wallpaper","net.smartlauncher.wallpaperstudio"),
  new Entry("Galaxy Themes","com.samsung.android.themestore"),
  new Entry("MacroDroid","com.arlosoft.macrodroid"),
  new Entry("Tailscale","com.tailscale.ipn"),
  new Entry("Mullvad VPN","net.mullvad.mullvadvpn"),
  new Entry("AdGuard","com.adguard.android")
 ));
 static boolean move(List<Entry> apps,String source,String target){
  int from=-1,to=-1;for(int i=0;i<apps.size();i++){if(apps.get(i).pkg.equals(source))from=i;if(apps.get(i).pkg.equals(target))to=i;}
  if(from<0||to<0||from==to)return false;Entry moving=apps.remove(from);apps.add(to,moving);return true;
 }
 static List<Entry> available(List<Entry> choices,Predicate<String> launchable){List<Entry> available=new ArrayList<>();for(Entry entry:choices)if(launchable.test(entry.pkg))available.add(entry);return available;}
}
