package dev.vlad.socialmenu;

import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.MediaStore;
import java.io.*;

/** Synthetic local media only; never reads a developer's photo library. */
final class TestImages {
 static Uri create(Context context)throws IOException {return create(context,Color.rgb(50,100,160));}
 static Uri create(Context context,int color)throws IOException {
  ContentValues values=new ContentValues();values.put(MediaStore.Images.Media.DISPLAY_NAME,"SideTab-release-check.png");values.put(MediaStore.Images.Media.MIME_TYPE,"image/png");values.put(MediaStore.Images.Media.IS_PENDING,1);
  Uri uri=context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);if(uri==null)throw new IOException("Media insert failed");
  Bitmap bitmap=Bitmap.createBitmap(2048,1536,Bitmap.Config.ARGB_8888);bitmap.eraseColor(color);
  try(OutputStream output=context.getContentResolver().openOutputStream(uri)){if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,output))throw new IOException("Fixture encoding failed");}finally{bitmap.recycle();}
  values.clear();values.put(MediaStore.Images.Media.IS_PENDING,0);context.getContentResolver().update(uri,values,null,null);return uri;
 }
}
