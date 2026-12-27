package com.vinayak.badminton.nativepreview;
import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.view.inspector.WindowInspector;
import android.widget.*;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import java.io.*;
import java.time.YearMonth;
import java.util.*;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(AndroidJUnit4.class)
public class V2820Test {
 static String canonical(LedgerDatabase d)throws Exception{
  return MigrationCodec.canonical(MigrationCodec.inspect(MigrationCodec.exportVerified(d)).ledger);
 }
 static File dir(Context ctx){
  File dir=new File(ctx.getExternalFilesDir(null),"synthetic-2820");
  assertTrue(dir.isDirectory()||dir.mkdirs());return dir;
 }
 static void inspect(Context ctx,File file,String title,int count)throws Exception{
  try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer pdf=new PdfRenderer(fd)){
   assertEquals(count,pdf.getPageCount());
   for(int j=0;j<count;j++)try(PdfRenderer.Page p=pdf.openPage(j)){
    boolean portrait=title.startsWith("receipt");
    assertEquals(portrait?595:842,p.getWidth());assertEquals(portrait?842:595,p.getHeight());
    Bitmap bmp=Bitmap.createBitmap(p.getWidth(),p.getHeight(),Bitmap.Config.ARGB_8888);bmp.eraseColor(Color.WHITE);
    p.render(bmp,null,null,PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
    V2815Test.margin(bmp);bmp.recycle();
   }
  }
  try(InputStream in=new FileInputStream(file);OutputStream out=new FileOutputStream(new File(dir(ctx),title+".pdf"))){
   byte[] bytes=new byte[16384];int n;while((n=in.read(bytes))!=-1)out.write(bytes,0,n);
  }
 }
 static void await(ActivityScenario<MainActivity> a,String tag,java.util.function.Consumer<View> f)throws Exception{
  AtomicBoolean seen=new AtomicBoolean();
  for(int i=0;i<150&&!seen.get();i++){
   a.onActivity(activity->{
    for(View root:WindowInspector.getGlobalWindowViews()){
     View view=root.findViewWithTag(tag);
     if(view!=null){f.accept(view);seen.set(true);break;}
    }
   });
   if(!seen.get())Thread.sleep(100);
  }
  assertTrue("Unable to find "+tag,seen.get());
 }
 static void invoke(MainActivity a,String name,Class<?>[] args,Object... values){
  try{Method m=MainActivity.class.getDeclaredMethod(name,args);m.setAccessible(true);m.invoke(a,values);}
  catch(Exception ex){throw new AssertionError(ex);}
 }
 static void screenshot(Context ctx,String name)throws Exception{
  android.app.Instrumentation inst=InstrumentationRegistry.getInstrumentation();
  inst.waitForIdleSync();Thread.sleep(400);
  Bitmap bmp=inst.getUiAutomation().takeScreenshot();assertNotNull(bmp);
  try(OutputStream out=new FileOutputStream(new File(dir(ctx),name+".png"))){assertTrue(bmp.compress(Bitmap.CompressFormat.PNG,100,out));}
  bmp.recycle();
 }
 @Test public void verifyPilotFeatures()throws Exception{
  Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   LedgerDao dao=db.dao();assertTrue(dao.meta().club.startsWith("CI Synthetic Badminton Club"));
   String before=canonical(db);
   String id="ci-upgrade-synthetic-member-20261114";String key="2026-08";
   Member player=null;Contribution receipt=null;
   for(Member m:dao.members())if(id.equals(m.id))player=m;
   for(Contribution r:dao.contributions())if(id.equals(r.memberId)&&"cash".equals(r.kind)&&key.equals(r.feeMonth))receipt=r;
   assertNotNull(player);assertNotNull(receipt);
   final Member chosen=player;final Contribution payment=receipt;
   Fees2820 f=new Fees2820(dao.meta(),dao.contributions());
   for(Member m:dao.members())for(int i=0;i<12;i++){
    String month=YearMonth.of(2026,i+1).toString();
    PremiumV26State.FeeSummary expected=PremiumV26State.feeSummary(f.raw,m.id,month,month,dao.contributions());
    assertEquals(expected.paid,f.paid(m.id,month));assertEquals(expected.arrears,Math.max(0,f.due(m.id,month)));
   }
   ClubPdf289 renderer=new ClubPdf289();
   inspect(ctx,renderer.annual(ctx,dao,new Period289("2027-12",12)),"comparison",2);
   inspect(ctx,renderer.annual(ctx,dao,new Period289("2027-03",12,true)),"financial",2);
   inspect(ctx,renderer.annual(ctx,dao,new Period289("2026-12",12)),"matrix",2);
   for(int n:new int[]{1,3,12})inspect(ctx,renderer.report(ctx,dao,new Period289(n==1?key:n==3?"2026-09":"2026-12",n)),"club-"+n,1);
   File original=renderer.standardReceipt(ctx,player,receipt,dao.meta(),false);
   inspect(ctx,original,"receipt-only",1);
   inspect(ctx,renderer.attach(ctx,dao,player,key,original,6,false,""),"receipt-six",2);
   inspect(ctx,renderer.attach(ctx,dao,player,key,original,0,true,""),"receipt-balance",2);
   inspect(ctx,renderer.attach(ctx,dao,player,key,original,0,false,"Thank you for your contribution."),"receipt-note",2);
   inspect(ctx,renderer.attach(ctx,dao,player,key,original,6,true,"Hello, thank you for supporting the club."),"receipt-full",3);
   LedgerDatabase copy=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(copy,MigrationCodec.inspect(MigrationCodec.exportVerified(db)));
    LedgerDao c=copy.dao();Set<String> known=new HashSet<>();for(Member m:c.members())known.add(m.id);
    String raw=PremiumV26State.addPolicy(c.meta().inventoryStockJson,id,key,2000,"Synthetic pending assessment","test2820-rate","test",known);
    assertEquals(1,c.updateInventoryJson(raw));
    Fees2820 index=new Fees2820(c.meta(),c.contributions());
    assertEquals(621L,index.due(id,key));assertNotNull(index.oldest(id,YearMonth.parse(key)));
    raw=CashCorrectionsV256.append(raw,c.contributions(),payment,0,"CANCEL","Synthetic cancellation","test2820-void","test");
    raw=CashCorrectionsV256.append(raw,c.contributions(),payment,payment.amount,"RESTORE","Synthetic restoration","test2820-restore","test");
    assertEquals(1,c.updateInventoryJson(raw));String history=Fees2820.audit(c,payment);
    assertTrue(history.contains("CANCEL")&&history.contains("RESTORE"));
    assertEquals(1379L,new Fees2820(c.meta(),c.contributions()).paid(id,key));
   }finally{copy.close();}
   BackupGuardian.save(ctx,db,"synthetic-audit",true);assertTrue(BackupGuardian.verifyLatestPrivate(ctx).contains("SHA-256"));
   assertFalse(BackupRecoveryV259.dryRun(ctx,MigrationCodec.exportVerified(db)).isEmpty());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(MainActivity.class)){
    await(a,"home:dues",v->assertNotNull(v));screenshot(ctx,"dashboard");
    await(a,"home:Partial",v->assertTrue(v.performClick()));
    await(a,"member-filter:Partial",v->assertTrue(v.isSelected()));
    a.onActivity(activity->invoke(activity,"selectTab",new Class<?>[]{String.class},"Home"));
    await(a,"home:dues",v->assertNotNull(v));
    await(a,"home:theme",v->assertTrue(v.performClick()));
    InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    Thread.sleep(950);
    await(a,"home:theme",v->assertTrue(((TextView)v).getText().toString().contains("light")));
    await(a,"home:dues",v->assertNotNull(v));screenshot(ctx,"night");
    a.onActivity(activity->assertTrue(activity.dark2820()));
    a.onActivity(activity->invoke(activity,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},chosen,payment));
    await(a,"receipt:history",v->assertFalse(((CheckBox)v).isChecked()));
    await(a,"receipt:balance",v->assertFalse(((CheckBox)v).isChecked()));
    await(a,"receipt:note",v->assertEquals("",((EditText)v).getText().toString()));
    screenshot(ctx,"options");
   }finally{ctx.getSharedPreferences("club_ui",Context.MODE_PRIVATE).edit().putBoolean("dark",false).commit();}
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
