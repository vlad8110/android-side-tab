package dev.vlad.socialmenu;
import android.graphics.drawable.*;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import android.graphics.*;
public final class StandaloneIconCheck extends Instrumentation {
 private void checkPackIcon() {
  // An adaptive icon pack can supply an opaque plate behind a much smaller symbol.
  Drawable glyph = new InsetDrawable(new ColorDrawable(Color.BLACK), .40f);
  Drawable pack = new AdaptiveIconDrawable(new ColorDrawable(Color.WHITE), glyph);
  Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
  ThemedIcons.drawSymbol(new Canvas(bitmap), pack, 96);
  if (bitmap.getPixel(48, 48) != ThemedIcons.FOREGROUND ||
      bitmap.getPixel(26, 48) != ThemedIcons.BACKGROUND)
   throw new AssertionError("Themed icon must keep its glyph distinct from the pack background");
 }
 View find(View v){if("Open Dev".equals(v.getContentDescription()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=find(((ViewGroup)v).getChildAt(i));if(found!=null)return found;}return null;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
  checkPackIcon();
  ShortcutMenuActivity card=(ShortcutMenuActivity)startActivitySync(new Intent(getTargetContext(),ShortcutMenuActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();runOnMainSync(()->{ViewGroup cell=(ViewGroup)find(card.getWindow().getDecorView());ImageView image=(ImageView)((ViewGroup)cell.getChildAt(0)).getChildAt(0);Bitmap bitmap=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);image.getDrawable().setBounds(0,0,72,72);image.getDrawable().draw(new Canvas(bitmap));int visible=0;for(int y=0;y<72;y++)for(int x=0;x<72;x++){int p=bitmap.getPixel(x,y);if(Color.alpha(p)>100&&Color.red(p)>120)visible++;}if(visible<20)throw new AssertionError("Dev needs a visible icon without Termux installed");card.finish();});result.putString("stream","PASS standalone Dev icon remains visible without Termux\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAILED "+e);finish(0,result);}}
}
