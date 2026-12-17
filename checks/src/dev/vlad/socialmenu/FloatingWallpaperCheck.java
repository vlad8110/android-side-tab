package dev.vlad.socialmenu;

import android.app.Instrumentation;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class FloatingWallpaperCheck extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}

    private void choose(int color) throws Exception {
        Context app=getTargetContext();
        Uri photo=TestImages.create(app,color);
        try{
            CountDownLatch saved=new CountDownLatch(1);
            WallpaperSource.choose(app,photo,ok->{if(ok)saved.countDown();});
            if(!saved.await(8,TimeUnit.SECONDS))throw new AssertionError("Wallpaper import failed");
            waitForIdleSync();
        }finally{app.getContentResolver().delete(photo,null,null);}
    }

    private void expect(WallpaperCard card,int w,int h,int expected){
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        runOnMainSync(()->{
            card.setBounds(0,0,w,h);
            card.draw(new Canvas(bitmap));
        });
        for(int x:new int[]{w/8,w/2,w*7/8})for(int y:new int[]{h/4,h/2,h*3/4}){
            int pixel=bitmap.getPixel(x,y);
            if(expected==Color.BLACK?pixel!=Color.BLACK:expected==Color.BLUE?Color.blue(pixel)<100:Color.red(pixel)<100)
                throw new AssertionError("Unexpected card pixel "+Integer.toHexString(pixel));
        }
        bitmap.recycle();
    }

    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            Context app=getTargetContext();
            app.getSharedPreferences("appearance",0).edit().putBoolean("match-wallpaper",true).commit();
            WallpaperCard floating=new WallpaperCard(app,true),preview=new WallpaperCard(app,false);
            expect(floating,300,400,Color.BLACK);
            choose(Color.BLUE);
            expect(floating,300,400,Color.BLUE);
            expect(preview,500,250,Color.BLUE);
            choose(Color.RED);
            expect(floating,500,250,Color.RED);
            expect(preview,300,400,Color.RED);
            WallpaperSource.setPhoto(app,false);waitForIdleSync();
            expect(floating,300,400,Color.BLACK);
            WallpaperSource.setPhoto(app,true);waitForIdleSync();
            expect(preview,300,400,Color.RED);
            result.putString("stream","PASS existing cards update, portrait and landscape, replacement and AMOLED");
            finish(-1,result);
        }catch(Throwable e){result.putString("stream","FAILED "+android.util.Log.getStackTraceString(e));finish(0,result);}
    }
}
