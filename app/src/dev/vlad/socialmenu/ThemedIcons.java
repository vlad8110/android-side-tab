package dev.vlad.socialmenu;
import android.content.*;
import android.content.pm.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import org.xmlpull.v1.XmlPullParser;
final class ThemedIcons {
 private static final android.util.LruCache<String,Bitmap> cache=new android.util.LruCache<String,Bitmap>(4*1024*1024){protected int sizeOf(String key,Bitmap bitmap){return bitmap.getByteCount();}};
 static void clear(){cache.evictAll();}
 static final int BACKGROUND=0xff202020,FOREGROUND=0xffc4c4c4;
 @android.annotation.SuppressLint("DiscouragedApi") // Optional third-party icon packs expose names, not this app's generated resource IDs.
 static Drawable lawnchair(Context c,String pkg){try{
  Resources res=c.getPackageManager().getResourcesForApplication("app.lawnchair.lawnicons.play");int id=res.getIdentifier("appfilter","xml","app.lawnchair.lawnicons.play");if(id==0)return null;
  try(XmlResourceParser xml=res.getXml(id)){while(xml.next()!=XmlPullParser.END_DOCUMENT)if(xml.getEventType()==XmlPullParser.START_TAG&&"item".equals(xml.getName())){
   String component=xml.getAttributeValue(null,"component");if(component!=null&&component.contains("{"+pkg+"/")){int icon=res.getIdentifier(xml.getAttributeValue(null,"drawable"),"drawable","app.lawnchair.lawnicons.play");if(icon!=0)return res.getDrawable(icon,null);}
  }}
 }catch(Exception ignored){}return null;}
 static Bitmap render(Context c,String pkg,int size){String key=pkg+":"+size;Bitmap hit=cache.get(key);if(hit!=null)return hit;if(ScriptShortcuts.macro(pkg)!=null){Bitmap bitmap=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(BACKGROUND);canvas.drawCircle(size/2f,size/2f,size/2f,paint);Drawable icon=c.getDrawable(pkg.equals("shortcut:photos-to-devlog")?R.drawable.shortcut_photos:R.drawable.shortcut_screenshots).mutate();icon.setTint(FOREGROUND);int pad=Math.round(size*.17f);icon.setBounds(pad,pad,size-pad,size-pad);icon.draw(canvas);cache.put(key,bitmap);return bitmap;}try{
  Drawable original=c.getPackageManager().getApplicationIcon(pkg),symbol=null;boolean adaptive=false;
  if(original instanceof AdaptiveIconDrawable){Drawable mono=((AdaptiveIconDrawable)original).getMonochrome();if(mono!=null){symbol=mono.getConstantState()==null?mono:mono.getConstantState().newDrawable();adaptive=true;}}
  if("com.zhiliaoapp.musically".equals(pkg)){Drawable alternate=lawnchair(c,pkg);if(alternate!=null){symbol=alternate;adaptive=false;}}
  if(symbol==null)symbol=lawnchair(c,pkg);
  if("com.zhiliaoapp.musically".equals(pkg)||"com.termux".equals(pkg)){symbol=null;adaptive=false;}
  Bitmap bitmap=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(BACKGROUND);canvas.drawCircle(size/2f,size/2f,size/2f,paint);
  Path clip=new Path();clip.addCircle(size/2f,size/2f,size/2f,Path.Direction.CW);canvas.clipPath(clip);
  if(symbol!=null){symbol=symbol.mutate();symbol.setTint(FOREGROUND);if(adaptive){Drawable icon=new AdaptiveIconDrawable(new ColorDrawable(BACKGROUND),symbol);icon.setBounds(0,0,size,size);icon.draw(canvas);}else{int pad=Math.round(size*.21f);symbol.setBounds(pad,pad,size-pad,size-pad);symbol.draw(canvas);}}
  else {Drawable icon=original.mutate();ColorMatrix gray=new ColorMatrix();gray.setSaturation(0);icon.setColorFilter(new ColorMatrixColorFilter(gray));icon.setBounds(0,0,size,size);icon.draw(canvas);}
  cache.put(key,bitmap);return bitmap;
 }catch(Exception e){return Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);}}
}
