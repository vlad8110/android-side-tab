package dev.vlad.socialmenu;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AtomicFile;
import java.io.*;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Only a user-selected, downscaled image is stored. System wallpaper pixels are never read. */
final class WallpaperSource {
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final List<WeakReference<WallpaperCard>> cards=new ArrayList<>();
 private static volatile Bitmap cached;
 private static volatile int tint=0xff181818;
 private static boolean initialized,loaded;

 private static AtomicFile image(Context context){return new AtomicFile(new File(context.getNoBackupFilesDir(),"card-background.png"));}
 static boolean hasImage(Context context){return image(context).getBaseFile().isFile();}
 static Bitmap current(){return cached;}
 static int color(){return tint;}
 enum Mode { PHOTO_OR_DEFAULT, MATCH, SOLID }

 static Mode mode(Context context){
  SharedPreferences prefs=context.getSharedPreferences("appearance",0);
  boolean match=prefs.getBoolean("match-wallpaper",false);
  if(prefs.getBoolean("solid-dark",false)){
   // Older builds allowed both. Solid dark was the visible style.
   if(match)prefs.edit().putBoolean("match-wallpaper",false).apply();
   return Mode.SOLID;
  }
  return match?Mode.MATCH:Mode.PHOTO_OR_DEFAULT;
 }

 static void setMode(Context context,Mode mode){
  context.getSharedPreferences("appearance",0).edit()
      .putBoolean("match-wallpaper",mode==Mode.MATCH)
      .putBoolean("solid-dark",mode==Mode.SOLID).apply();
 }
 static boolean supported(Context context){
  try{return WallpaperManager.getInstance(context).isWallpaperSupported();}catch(RuntimeException ignored){return false;}
 }
 static synchronized void register(Context context,WallpaperCard card){
  cards.removeIf(reference->reference.get()==null);cards.add(new WeakReference<>(card));
  initialize(context.getApplicationContext());request(context,false);
 }
 private static synchronized void initialize(Context context){
  if(initialized)return;initialized=true;
  try{WallpaperManager.getInstance(context).addOnColorsChangedListener((colors,which)->{if((which&WallpaperManager.FLAG_SYSTEM)!=0)request(context,true);},main);}catch(RuntimeException ignored){/* Devices without wallpaper support keep the dark fallback. */}
 }
 static void request(Context context,boolean force){
  Context app=context.getApplicationContext();initialize(app);
  worker.execute(()->{
   if(loaded&&!force)return;
   try{WallpaperColors colors=WallpaperManager.getInstance(app).getWallpaperColors(WallpaperManager.FLAG_SYSTEM);tint=colors==null?0xff181818:darkTint(colors.getPrimaryColor().toArgb());}catch(RuntimeException ignored){tint=0xff181818;}
   if(!loaded){try(InputStream stream=image(app).openRead()){cached=BitmapFactory.decodeStream(stream);}catch(IOException ignored){cached=null;}loaded=true;}
   invalidate();
  });
 }
 private static int darkTint(int color){return Color.rgb(Math.round(24*.82f+Color.red(color)*.18f),Math.round(24*.82f+Color.green(color)*.18f),Math.round(24*.82f+Color.blue(color)*.18f));}
 static void choose(Context context,Uri uri,Consumer<Boolean> done){
  Context app=context.getApplicationContext();worker.execute(()->{
   AtomicFile file=image(app);FileOutputStream stream=null;boolean success=false;
   try{
    Bitmap bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(app.getContentResolver(),uri),(decoder,info,source)->{
     int width=info.getSize().getWidth(),height=info.getSize().getHeight();float scale=Math.min(1f,1024f/Math.max(width,height));
     decoder.setTargetSize(Math.max(1,Math.round(width*scale)),Math.max(1,Math.round(height*scale)));decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB));
    });
    stream=file.startWrite();if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,stream))throw new IOException("Image encoding failed");file.finishWrite(stream);stream=null;
    setMode(app,Mode.PHOTO_OR_DEFAULT);cached=bitmap;loaded=true;success=true;invalidate();
   }catch(IOException|RuntimeException e){if(stream!=null)file.failWrite(stream);}
   boolean saved=success;main.post(()->done.accept(saved));
  });
 }
 static void remove(Context context,Runnable done){
  Context app=context.getApplicationContext();worker.execute(()->{image(app).delete();cached=null;loaded=true;request(app,true);main.post(done);});
 }
 private static void invalidate(){main.post(()->{synchronized(WallpaperSource.class){cards.removeIf(reference->reference.get()==null);for(WeakReference<WallpaperCard> reference:cards){WallpaperCard card=reference.get();if(card!=null)card.invalidateSelf();}}});}
}
