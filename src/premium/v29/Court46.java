package com.vinayak.badminton.nativepreview;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Scalable court art for the native dashboard and premium PDFs. No bitmaps or I/O. */
final class Court46 extends Drawable {
 static final int NIGHT=0xff0a1935, INK=0xff0c213a, GREEN=0xff006b54, LIME=0xffcefb66;
 static final int PANEL=0, FLIGHT=1, MARK=2, MOON=3, SUN=4, IN=5, OUT=6;
 private final int kind;
 private final int tone;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 Court46(int kind){this(kind,LIME);}
 Court46(int kind,int tone){this.kind=kind;this.tone=tone;}
 @Override public void draw(Canvas canvas){
  Rect r=getBounds(); if(r.isEmpty())return;
  int save=canvas.save();canvas.translate(r.left,r.top);
  float w=r.width(),h=r.height();
  if(kind<=FLIGHT) banner(canvas,p,w,h,kind==FLIGHT,Math.min(h*.14f,w*.058f));
  else{
   float d=Math.min(w,h);canvas.translate((w-d)*.5f,(h-d)*.5f);canvas.scale(d/32f,d/32f);
   symbol(canvas,p,kind,tone);
  }
  canvas.restoreToCount(save);
 }
 @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}

 static void symbol(Canvas c,Paint p,int kind,int ink){
  p.setStyle(Paint.Style.FILL);p.setColor(ink);
  if(kind==MARK){
   c.skew(-.32f,0);for(int j=0;j<3;j++)c.drawRoundRect(9+j*8,13-j*4,15+j*8,28-j*2,1.4f,1.4f,p);
  }else if(kind==MOON){
   Path moon=new Path();moon.moveTo(17,3);moon.cubicTo(-1,4,0,30,18,29);
   moon.quadTo(27,28,30,19);moon.cubicTo(20,24,10,11,17,3);moon.close();c.drawPath(moon,p);
   c.drawCircle(24,9,2.2f,p);
  }else if(kind==SUN){
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.6f);p.setStrokeCap(Paint.Cap.ROUND);
   c.drawCircle(16,16,7,p);
   for(int i=0;i<8;i++){c.drawLine(16,2,16,4,p);c.rotate(45,16,16);}
  }else{
   if(kind==IN)c.rotate(180,16,16);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setStrokeCap(Paint.Cap.ROUND);
   c.drawLine(6,26,26,6,p);c.drawLine(26,6,26,21,p);c.drawLine(26,6,11,6,p);
  }
 }
 static void banner(Canvas c,Paint p,float w,float h,boolean flight,float radius){
  int save=c.save();RectF bounds=new RectF(0,0,w,h);
  Path mask=new Path();mask.addRoundRect(bounds,radius,radius,Path.Direction.CW);c.clipPath(mask);
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
  p.setShader(new LinearGradient(0,0,w,h*.52f,new int[]{NIGHT,0xff0d3053,flight?0xff057575:0xff005a54},
    new float[]{0f,.60f,1f},Shader.TileMode.CLAMP));
  c.drawRect(bounds,p);p.setShader(null);
  p.setColor(0x18c3ffee);p.setStrokeWidth(Math.max(.75f,h*.006f));
  for(float x:new float[]{.53f,.57f,.8f,1.02f,1.06f})c.drawLine(w*x,h,w*x+h*.58f,0,p);
  c.drawLine(w*.64f,h*.72f,w,h*.72f,p);c.drawLine(w*.72f,h*.22f,w,h*.22f,p);
  if(flight){
   float unit=Math.min(w*.326f,h*.85f)/120f;
   c.translate(w*.827f,h*.48f);c.scale(unit,unit);bird(c,p);
  }
  c.restoreToCount(save);
 }
 private static void bird(Canvas c,Paint p){
  // Curved flight lines behind the feather skirt.
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  for(int k=0;k<3;k++){
   Path trail=new Path();trail.moveTo(-68+k*13,100);trail.quadTo(-68+k*7,57,-9+k*21,25-k*10);
   p.setColor(k==1?LIME:0x9076facc);p.setStrokeWidth(k==1?2.5f:1.1f);c.drawPath(trail,p);
  }
  c.rotate(38);p.setStyle(Paint.Style.FILL);
  for(int i=-4;i<=4;i++){
   float x=i*7.5f,y=-48+Math.abs(i)*2;
   Path feather=new Path();feather.moveTo(i*2.7f,21);
   feather.lineTo(x-4,y+10);feather.quadTo(x-6,y,x,y-5);feather.quadTo(x+5,y-2,x+5,y+8);feather.close();
   p.setColor(i%2==0?0xfffbffff:0xffbfe8eb);c.drawPath(feather,p);
   p.setStrokeWidth(.85f);p.setColor(0xff7eaebc);c.drawLine(x,y+6,i*2.7f,23,p);
  }
  p.setStrokeWidth(1.5f);p.setColor(0xffefffff);
  c.drawLine(-18,0,18,0,p);c.drawLine(-15,9,15,9,p);
  p.setColor(0xffd1ebef);c.drawRoundRect(-14,17,14,46,13,13,p);
  p.setColor(Color.WHITE);c.drawRoundRect(-13,18,10,43,12,12,p);
  p.setColor(NIGHT);c.drawRoundRect(-15,17,15,29,3,3,p);
  p.setColor(LIME);c.drawRect(-15,20,15,25,p);
 }
}
