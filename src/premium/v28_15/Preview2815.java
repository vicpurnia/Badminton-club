package com.vinayak.badminton.nativepreview;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.util.concurrent.*;

/** Read a single page at a time. Preview and share the same verified private snapshot. */
final class Preview2815 {
 final Activity owner;
 final PremiumV2799PdfShare.Share source;
 final int pages;
 final Dialog dialog;
 final Reader image;
 final TextView position;
 final Button prev,next,send,whats;
 final ExecutorService queue=Executors.newSingleThreadExecutor();
 int index,epoch;
 volatile boolean stopped;
 boolean busy;
 Preview2815(Activity owner,PremiumV2799PdfShare.Share source,int pages,String caption){
  this.owner=owner;this.source=source;this.pages=pages;
  dialog=new Dialog(owner,android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);
  LinearLayout root=new LinearLayout(owner);root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(0xffeff2f7);root.setPadding(dp(8),dp(18),dp(8),dp(16));
  root.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(dp(8)+i.getSystemWindowInsetLeft(),dp(8)+i.getSystemWindowInsetTop(),
      dp(8)+i.getSystemWindowInsetRight(),dp(8)+i.getSystemWindowInsetBottom());return i;
  });
  LinearLayout title=line(root);TextView text=label(caption);text.setTextSize(16);text.setTypeface(Typeface.DEFAULT_BOLD);
  title.addView(text,new LinearLayout.LayoutParams(0,-2,1));title.addView(action("Close",dialog::dismiss));
  image=new Reader(owner);image.setTag("preview:page");root.addView(image,new LinearLayout.LayoutParams(-1,0,1));
  HorizontalScrollView scroll=new HorizontalScrollView(owner);scroll.setFillViewport(true);
  LinearLayout toolbar=new LinearLayout(owner);toolbar.setGravity(Gravity.CENTER);scroll.addView(toolbar);root.addView(scroll);
  prev=action("‹",()->go(index-1));prev.setContentDescription("Previous page");prev.setTag("preview:previous");toolbar.addView(prev);
  position=label("");position.setTag("preview:position");toolbar.addView(position);
  next=action("›",()->go(index+1));next.setContentDescription("Next page");next.setTag("preview:next");toolbar.addView(next);
  toolbar.addView(action("−",()->image.zoom(1/1.5f)));toolbar.addView(action("+",()->image.zoom(1.5f)));
  toolbar.addView(action("Fit",image::reset));
  LinearLayout share=line(root);
  send=action("Share",()->deliver(false));send.setTag("preview:share");
  whats=action("WhatsApp",()->deliver(true));whats.setTag("preview:whatsapp");
  whats.setBackgroundColor(0xff006b60);whats.setTextColor(Color.WHITE);
  share.addView(send,new LinearLayout.LayoutParams(0,-2,1));share.addView(whats,new LinearLayout.LayoutParams(0,-2,1));
  dialog.setContentView(root);
  dialog.setOnDismissListener(d->{
   stopped=true;epoch++;image.setImageDrawable(null);queue.execute(()->source.file.delete());queue.shutdown();
  });
 }
 void show(){
  dialog.show();dialog.getWindow().setLayout(-1,-1);go(0);
 }
 int dp(int n){return Math.round(owner.getResources().getDisplayMetrics().density*n);}
 LinearLayout line(LinearLayout parent){
  LinearLayout l=new LinearLayout(owner);l.setGravity(Gravity.CENTER_VERTICAL);parent.addView(l,new LinearLayout.LayoutParams(-1,-2));return l;
 }
 TextView label(String s){TextView t=new TextView(owner);t.setText(s);t.setTextColor(0xff14243b);t.setTextSize(14);return t;}
 Button action(String name,Runnable call){
  Button b=new Button(owner);b.setAllCaps(false);b.setText(name);b.setTextColor(0xff214aa1);
  b.setTextSize(14);b.setMinHeight(dp(48));b.setMinimumWidth(dp(48));b.setMinWidth(dp(48));b.setPadding(dp(5),0,dp(5),0);
  b.setOnClickListener(v->call.run());return b;
 }
 boolean alive(){return !stopped&&!owner.isDestroyed()&&!owner.isFinishing();}
 void go(int page){
  if(page<0||page>=pages||!alive()||busy)return;
  index=page;int ticket=++epoch;
  prev.setEnabled(page>0);next.setEnabled(page<pages-1);send.setEnabled(false);whats.setEnabled(false);
  position.setText("…");image.setImageDrawable(null);
  queue.execute(()->{
   if(stopped)return;
   try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(source.file,ParcelFileDescriptor.MODE_READ_ONLY);
       PdfRenderer pdf=new PdfRenderer(fd);PdfRenderer.Page p=pdf.openPage(page)){
    float k=Math.min(3f,2200f/Math.max(p.getWidth(),p.getHeight()));
    Bitmap b=Bitmap.createBitmap(Math.max(1,Math.round(k*p.getWidth())),Math.max(1,Math.round(k*p.getHeight())),Bitmap.Config.ARGB_8888);
    b.eraseColor(Color.WHITE);p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
    owner.runOnUiThread(()->{
     if(!alive()||ticket!=epoch){b.recycle();return;}
     image.setImageBitmap(b);image.reset();image.setContentDescription("Document page "+(page+1)+" of "+pages);
     position.setText((page+1)+" / "+pages);send.setEnabled(true);whats.setEnabled(true);
    });
   }catch(Exception|OutOfMemoryError e){owner.runOnUiThread(()->{
    if(alive()&&ticket==epoch){Toast.makeText(owner,"Could not render the selected PDF page",Toast.LENGTH_LONG).show();dialog.dismiss();}
   });}
  });
 }
 void deliver(boolean whatsapp){
  if(!alive()||busy)return;busy=true;send.setEnabled(false);whats.setEnabled(false);
  queue.execute(()->{
   try{
    PremiumV2799PdfShare.verify(source);
    PremiumV2799PdfShare.Share copy=PremiumV2799PdfShare.snapshot(source.file.getParentFile(),source.file);
    PremiumV2799PdfShare.verify(copy);
    if(!java.security.MessageDigest.isEqual(copy.sha256,source.sha256)){copy.file.delete();throw new IOException("Snapshot changed");}
    owner.runOnUiThread(()->{
     if(!alive()){copy.file.delete();return;}
     try{
      Uri uri=FileProvider.getUriForFile(owner,owner.getPackageName()+".files",copy.file);
      Intent payload=new Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM,uri);
      payload.setClipData(ClipData.newRawUri("Badminton PDF",uri));payload.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      if(whatsapp){
       try{owner.startActivity(new Intent(payload).setPackage("com.whatsapp"));return;}
       catch(ActivityNotFoundException absent){
        try{owner.startActivity(new Intent(payload).setPackage("com.whatsapp.w4b"));return;}
        catch(ActivityNotFoundException businessAbsent){Toast.makeText(owner,"WhatsApp unavailable. Choose another app.",Toast.LENGTH_SHORT).show();}
       }
      }
      owner.startActivity(Intent.createChooser(payload,"Share PDF"));
     }catch(Exception e){copy.file.delete();Toast.makeText(owner,"Sharing failed. Save the PDF from Reports.",Toast.LENGTH_LONG).show();}
     finally{busy=false;send.setEnabled(true);whats.setEnabled(true);}
    });
   }catch(Exception e){owner.runOnUiThread(()->{if(alive()){busy=false;dialog.dismiss();Toast.makeText(owner,"PDF verification failed. Reopen the document.",Toast.LENGTH_LONG).show();}});}
  });
 }
 final class Reader extends ImageView {
  float scale=1,dx,dy,downX,downY,px,py;
  boolean multi;
  final ScaleGestureDetector pinch;
  final GestureDetector tap;
  Reader(Context ctx){
   super(ctx);setScaleType(ScaleType.MATRIX);
   pinch=new ScaleGestureDetector(ctx,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
    public boolean onScale(ScaleGestureDetector detector){zoom(detector.getScaleFactor());return true;}
   });
   tap=new GestureDetector(ctx,new GestureDetector.SimpleOnGestureListener(){
    public boolean onDown(android.view.MotionEvent e){return true;}
    public boolean onDoubleTap(android.view.MotionEvent e){if(scale>1)reset();else zoom(2);return true;}
   });
  }
  void reset(){scale=1;dx=dy=0;apply();}
  void zoom(float k){scale=Math.max(1,Math.min(5,k*scale));apply();}
  protected void onSizeChanged(int w,int h,int a,int b){super.onSizeChanged(w,h,a,b);apply();}
  void apply(){
   if(getDrawable()==null||getWidth()==0||getHeight()==0)return;
   float w=getDrawable().getIntrinsicWidth(),h=getDrawable().getIntrinsicHeight();
   float k=Math.min(getWidth()/w,getHeight()/h)*scale;
   float ax=Math.max(0,(w*k-getWidth())/2),ay=Math.max(0,(h*k-getHeight())/2);
   dx=Math.max(-ax,Math.min(ax,dx));dy=Math.max(-ay,Math.min(ay,dy));
   Matrix m=new Matrix();m.setScale(k,k);m.postTranslate((getWidth()-w*k)/2+dx,(getHeight()-h*k)/2+dy);setImageMatrix(m);
  }
  public boolean onTouchEvent(MotionEvent event){
   pinch.onTouchEvent(event);tap.onTouchEvent(event);float x=event.getX(),y=event.getY();
   if(event.getActionMasked()==MotionEvent.ACTION_DOWN){downX=x;downY=y;multi=false;}
   if(event.getPointerCount()>1)multi=true;
   if(!multi&&event.getActionMasked()==MotionEvent.ACTION_MOVE&&scale>1){dx+=x-px;dy+=y-py;apply();}
   if(!multi&&event.getActionMasked()==MotionEvent.ACTION_UP&&scale==1&&Math.abs(x-downX)>dp(45)&&Math.abs(x-downX)>Math.abs(y-downY)*1.3f)go(index+(x<downX?1:-1));
   px=x;py=y;return true;
  }
 }
}
