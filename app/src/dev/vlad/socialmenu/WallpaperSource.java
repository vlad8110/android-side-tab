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
import android.widget.TextView;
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
 private static volatile WallpaperArtwork artwork;
 private static volatile WallpaperColors palette;
 private static WeakReference<TextView> status=new WeakReference<>(null);
 private static volatile int tint=0xff181818;
 private static boolean initialized,loaded;

 private static AtomicFile image(Context context){return new AtomicFile(new File(context.getNoBackupFilesDir(),"card-background.png"));}
 static boolean hasImage(Context context){return image(context).getBaseFile().isFile();}
 static Bitmap current(){return cached;}
 static int color(){return tint;}
 static Bitmap matchingImage(){
  WallpaperArtwork active=artwork;
  return active==null?null:active.bitmap;
 }
 static void showStatus(TextView label){
  status=new WeakReference<>(label);
  request(label.getContext(),true);
 }
 private static void updateStatus(){
  TextView label=status.get();
  if(label==null)return;
  Context context=label.getContext();
  Mode mode=mode(context);
  if(TabletAppearance.monochrome(context))label.setText(R.string.background_mono);
  else if(mode==Mode.SOLID)label.setText(R.string.background_solid);
  else if(mode!=Mode.MATCH)label.setText(hasImage(context)?R.string.background_fixed:R.string.background_default);
  else label.setText(artwork!=null?R.string.background_shared
      :palette!=null?R.string.background_colors:R.string.background_unavailable);
 }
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
  request(context,true);
 }
 static boolean supported(Context context){
  try{return WallpaperManager.getInstance(context).isWallpaperSupported();}catch(RuntimeException ignored){return false;}
 }
 static synchronized void register(Context context,WallpaperCard card){
  cards.removeIf(reference->reference.get()==null);cards.add(new WeakReference<>(card));
  request(context,mode(context)==Mode.MATCH);
 }
 private static synchronized void initialize(Context context){
  if(initialized)return;initialized=true;
  try{WallpaperManager.getInstance(context).addOnColorsChangedListener((colors,which)->{if((which&WallpaperManager.FLAG_SYSTEM)!=0)request(context,true);},main);}catch(RuntimeException ignored){/* Devices without wallpaper support keep the dark fallback. */}
 }
 static void request(Context context,boolean force){
  Context app=context.getApplicationContext();initialize(app);
  worker.execute(()->{
   if(loaded&&!force)return;
   artwork=mode(app)==Mode.MATCH&&!TabletAppearance.eInk(app)&&!TabletAppearance.monochrome(app)?WallpaperArtwork.refresh(app,artwork):null;
   try{palette=WallpaperManager.getInstance(app).getWallpaperColors(WallpaperManager.FLAG_SYSTEM);}catch(RuntimeException ignored){palette=null;}
   tint=palette==null?0xff181818:darkTint(palette.getPrimaryColor().toArgb());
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
 static void drawMatch(Canvas canvas, RectF bounds, Paint paint){
  Bitmap shared=matchingImage();
  WallpaperColors colors=palette;
  canvas.drawColor(tint);
  if(shared!=null){
   canvas.drawBitmap(shared,null,bounds,paint);
   if(colors==null||(colors.getColorHints()&WallpaperColors.HINT_SUPPORTS_DARK_THEME)==0)
    canvas.drawColor(0x88000000);
  }else if(colors!=null&&colors.getSecondaryColor()!=null){
   int bottom=darkTint(colors.getSecondaryColor().toArgb());
   paint.setShader(new LinearGradient(0,bounds.top,0,bounds.bottom,tint,bottom,Shader.TileMode.CLAMP));
   canvas.drawRect(bounds,paint);
   paint.setShader(null);
  }
 }
 private static void invalidate(){main.post(()->{updateStatus();synchronized(WallpaperSource.class){cards.removeIf(reference->reference.get()==null);for(WeakReference<WallpaperCard> reference:cards){WallpaperCard card=reference.get();if(card!=null)card.invalidateSelf();}}});}
}
