package dev.vlad.socialmenu;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AtomicFile;
import java.io.*;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** One private, bounded image shared by every card. Never retain the picker URI. */
final class WallpaperSource {
    static final int MAX_EDGE=1536;
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static final List<WeakReference<WallpaperCard>> cards=new ArrayList<>();
    private static volatile Bitmap cached;
    private static volatile boolean loaded;

    private static AtomicFile image(Context app){
        return new AtomicFile(new File(app.getNoBackupFilesDir(),"card-background.png"));
    }
    static Bitmap current(){return cached;}
    static boolean hasImage(Context app){return loaded?cached!=null:image(app).getBaseFile().isFile();}
    static boolean usePhoto(Context app){
        SharedPreferences prefs=app.getSharedPreferences("appearance",0);
        return !prefs.getBoolean("solid-dark",true)&&!prefs.getBoolean("match-wallpaper",false);
    }
    static void setPhoto(Context app,boolean selected){
        app.getSharedPreferences("appearance",0).edit().remove("match-wallpaper")
            .putBoolean("solid-dark",!selected).apply();
        invalidate();
    }
    static void register(Context context,WallpaperCard card){
        synchronized(cards){
            cards.removeIf(ref->ref.get()==null);
            cards.add(new WeakReference<>(card));
        }
        request(context);
    }
    static void request(Context context){
        if(loaded)return;
        Context app=context.getApplicationContext();
        worker.execute(()->{
            if(loaded)return;
            try(InputStream in=image(app).openRead()){
                cached=BitmapFactory.decodeStream(in);
            }catch(IOException|RuntimeException unavailable){cached=null;}
            loaded=true;
            invalidate();
        });
    }
    static void choose(Context context,Uri uri,Consumer<Boolean> done){
        Context app=context.getApplicationContext();
        worker.execute(()->{
            AtomicFile file=image(app);
            FileOutputStream output=null;
            try{
                if(!"content".equals(uri.getScheme()))throw new IOException("Expected a picked image");
                Bitmap photo=ImageDecoder.decodeBitmap(ImageDecoder.createSource(app.getContentResolver(),uri),
                    (decoder,info,source)->{
                        int w=info.getSize().getWidth(),h=info.getSize().getHeight();
                        float scale=Math.min(1f,(float)MAX_EDGE/Math.max(w,h));
                        decoder.setTargetSize(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB));
                    });
                output=file.startWrite();
                if(!photo.compress(Bitmap.CompressFormat.PNG,100,output))throw new IOException("Cannot save wallpaper");
                file.finishWrite(output);
                cached=photo;
                loaded=true;
                setPhoto(app,true);
                main.post(()->done.accept(true));
            }catch(IOException|RuntimeException failure){
                if(output!=null)file.failWrite(output);
                main.post(()->done.accept(false));
            }
        });
    }
    static void remove(Context context,Runnable done){
        Context app=context.getApplicationContext();
        worker.execute(()->{
            image(app).delete();
            cached=null;
            loaded=true;
            setPhoto(app,false);
            main.post(done);
        });
    }
    private static void invalidate(){
        main.post(()->{
            synchronized(cards){
                cards.removeIf(ref->ref.get()==null);
                for(WeakReference<WallpaperCard> ref:cards){
                    WallpaperCard card=ref.get();
                    if(card!=null)card.refreshPhoto();
                }
            }
        });
    }
    static void draw(Canvas canvas,RectF bounds,Paint paint){
        Bitmap photo=cached;
        if(photo==null)return;
        float scale=Math.max(bounds.width()/photo.getWidth(),bounds.height()/photo.getHeight());
        float x=photo.getWidth()*scale/2f,y=photo.getHeight()*scale/2f;
        RectF dest=new RectF(bounds.centerX()-x,bounds.centerY()-y,bounds.centerX()+x,bounds.centerY()+y);
        canvas.drawBitmap(photo,null,dest,paint);
        canvas.drawColor(0x73000000);
    }
}
