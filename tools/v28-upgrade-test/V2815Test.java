package com.vinayak.badminton.nativepreview;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.view.inspector.WindowInspector;
import android.widget.TextView;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.time.YearMonth;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class V2815Test {
 private static String ledger(LedgerDatabase db)throws Exception{
  return MigrationCodec.canonical(MigrationCodec.inspect(MigrationCodec.exportVerified(db)).ledger);
 }
 static void margin(Bitmap img){
  int w=img.getWidth(),h=img.getHeight();
  int[] pixels=new int[w*h];img.getPixels(pixels,0,w,0,0,w,h);
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   if(x>=28&&y>=28&&x<w-28&&y<h-28)continue;
   if(pixels[y*w+x]!=Color.WHITE)fail("Nonwhite margin at "+x+","+y);
  }
  assertTrue("Missing header",Color.blue(img.getPixel(w/2,53))<180);
 }
 static void sample(Context ctx,File f,int pages,boolean portrait,String name)throws Exception{
  try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY);
      PdfRenderer pdf=new PdfRenderer(fd)){
   assertEquals(pages,pdf.getPageCount());
   for(int i=0;i<pages;i++)try(PdfRenderer.Page page=pdf.openPage(i)){
    assertEquals(portrait?595:842,page.getWidth());assertEquals(portrait?842:595,page.getHeight());
    Bitmap img=Bitmap.createBitmap(page.getWidth(),page.getHeight(),Bitmap.Config.ARGB_8888);
    img.eraseColor(Color.WHITE);page.render(img,null,null,PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
    margin(img);img.recycle();
   }
  }
  File dir=new File(ctx.getExternalFilesDir(null),"photo-ui-evidence");dir.mkdirs();
  Files.copy(f.toPath(),new File(dir,"v2815-"+name+".pdf").toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
 }
 static void awaitPage(ActivityScenario<MainActivity> activity,String value,String click)throws Exception{
  AtomicBoolean done=new AtomicBoolean();
  for(int i=0;i<160&&!done.get();i++){
   activity.onActivity(a->{
    for(View root:WindowInspector.getGlobalWindowViews()){
     TextView pos=root.findViewWithTag("preview:position");
     if(pos==null||!value.contentEquals(pos.getText()))continue;
     assertTrue(root.findViewWithTag("preview:whatsapp").isEnabled());
     if(click!=null){
      Preview2815.Reader page=root.findViewWithTag("preview:page");
      page.zoom(1.5f);assertTrue(page.scale>1f);page.reset();assertEquals(1f,page.scale,0.001f);
      View button=root.findViewWithTag(click);assertNotNull(button);assertTrue(button.isEnabled());
      assertTrue(button.performClick());
     }
     done.set(true);break;
    }
   });
   if(!done.get())Thread.sleep(100);
  }
  assertTrue("Missing preview page "+value,done.get());
 }
 @Test public void yearCloseAndReceiptPreview()throws Exception{
  Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   LedgerDao dao=db.dao();assertTrue(dao.meta().club.startsWith("CI Synthetic Badminton Club"));
   String before=ledger(db),id="ci-upgrade-synthetic-member-20261114",month="2026-08";
   Member player=null;Contribution payment=null;
   for(Member m:dao.members())if(id.equals(m.id))player=m;
   for(Contribution p:dao.contributions())if(id.equals(p.memberId)&&month.equals(p.feeMonth)&&"cash".equals(p.kind))payment=p;
   assertNotNull(player);assertNotNull(payment);
   File receipt=new ClubPdf289().standardReceipt(ctx,player,payment,dao.meta(),false);
   sample(ctx,receipt,1,true,"receipt");
   File combined=null;
   for(int n:new int[]{3,6,12}){
    Period289.History h=ClubPdf289.history(dao,id,month,n);
    assertEquals(n,h.cash.length);assertEquals(1379,h.cash[n-1]);
    if(n==12)assertEquals(489,h.cash[3]);
    File pdf=new ClubPdf289().attach(ctx,dao,player,month,receipt,n);
    sample(ctx,pdf,2,true,"history-"+n);if(n==6)combined=pdf;else pdf.delete();
   }
   receipt.delete();
   YearMonth end=YearMonth.of(2026,12),now=end.plusMonths(1);
   Accounts2815.Statement s=new Accounts2815.Statement(dao,player,end,false);
   assertEquals(12,s.lines.size());assertEquals(1379,s.lines.get(7).paid);
   File memberPdf=new ClubPdf289().statement(ctx,s);sample(ctx,memberPdf,1,false,"member");memberPdf.delete();
   for(int n:new int[]{1,3,12,13}){
    String selected=n==1?month:n==3?"2026-09":n==12?"2026-12":"2027-03";
    File pdf=new ClubPdf289().report(ctx,dao,new Period289(selected,Math.min(n,12),n==13));
    sample(ctx,pdf,1,false,n==13?"financial":"period-"+n);pdf.delete();
   }
   LedgerDatabase copy=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(copy,MigrationCodec.inspect(MigrationCodec.exportVerified(db)));
    LedgerDao c=copy.dao();int count=c.contributions().size();
    Accounts2815.YearReview r=new Accounts2815.YearReview(c,end,false);
    assertFalse(r.eligible(end));assertTrue(r.eligible(now));assertFalse(r.flags.isEmpty());
    assertEquals(r.closing,r.carry);
    String untouched=ledger(copy);
    try{copy.runInTransaction(()->{r.commit(c,"Test review",false,now);});fail("Unchecked discrepancy");}catch(IllegalArgumentException expected){}
    assertEquals(untouched,ledger(copy));
    try{copy.runInTransaction((Runnable)()->{r.commit(c,"Test rollback",true,now);throw new IllegalStateException("rollback");});fail("Should roll back");}
    catch(IllegalStateException expected){assertEquals("rollback",expected.getMessage());}
    assertEquals(untouched,ledger(copy));
    copy.runInTransaction(()->{r.commit(c,"Synthetic year review",true,now);});
    Accounts2815.YearReview closed=new Accounts2815.YearReview(c,end,false);
    assertEquals(count,c.contributions().size());assertEquals(r.flags,closed.flags);assertEquals(r.carry,closed.carry);
    assertTrue(closed.open.isEmpty());assertFalse(closed.eligible(now));
    String locked=ledger(copy);
    try{copy.runInTransaction(()->{r.commit(c,"Duplicate review",true,now);});fail("Stale review");}catch(IllegalStateException expected){}
    assertEquals(locked,ledger(copy));
   }finally{copy.close();}
   final File source=combined;
   try(ActivityScenario<MainActivity> activity=ActivityScenario.launch(MainActivity.class)){
    activity.onActivity(a->{
     try{
      Method m=MainActivity.class.getDeclaredMethod("previewPdf",MainActivity.RunnablePdf.class);m.setAccessible(true);
      m.invoke(a,(MainActivity.RunnablePdf)()->source);
     }catch(Exception ex){throw new AssertionError(ex);}
    });
    awaitPage(activity,"1 / 2","preview:next");
    awaitPage(activity,"2 / 2","preview:previous");
    awaitPage(activity,"1 / 2",null);
   }
   assertFalse(source.exists());assertEquals(before,ledger(db));
  }finally{db.close();}
 }
}
