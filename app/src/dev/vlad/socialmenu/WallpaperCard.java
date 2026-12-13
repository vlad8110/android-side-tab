package dev.vlad.socialmenu;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
final class WallpaperCard extends Drawable {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);private final boolean solidDark;private final float radius;private final float stroke;
 WallpaperCard(Context context){solidDark=WallpaperSource.solidDark(context);if(!solidDark)WallpaperSource.register(context,this);radius=22*context.getResources().getDisplayMetrics().density;stroke=context.getResources().getDisplayMetrics().density;}
 public void draw(Canvas canvas){Bitmap wallpaper=solidDark?null:WallpaperSource.current();RectF bounds=new RectF(getBounds());Path clip=new Path();clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);int checkpoint=canvas.save();canvas.clipPath(clip);canvas.drawColor(solidDark?0xff181818:WallpaperSource.color());if(wallpaper!=null){float scale=Math.max(bounds.width()/wallpaper.getWidth(),bounds.height()/wallpaper.getHeight());float w=wallpaper.getWidth()*scale,h=wallpaper.getHeight()*scale;canvas.drawBitmap(wallpaper,null,new RectF(bounds.centerX()-w/2,bounds.centerY()-h/2,bounds.centerX()+w/2,bounds.centerY()+h/2),paint);}if(wallpaper!=null)canvas.drawColor(0x33000000);canvas.restoreToCount(checkpoint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setColor(solidDark?0xff666666:0xff525252);bounds.inset(stroke/2,stroke/2);canvas.drawRoundRect(bounds,radius,radius,paint);paint.setStyle(Paint.Style.FILL);}
 public void setAlpha(int alpha){}public void setColorFilter(ColorFilter filter){}@SuppressWarnings("deprecation") public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
