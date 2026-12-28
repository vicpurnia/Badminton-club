package com.vinayak.badminton.nativepreview;
import android.content.*;
import android.os.Build;
import android.view.View;
import android.view.inspector.WindowInspector;
import android.widget.EditText;
import android.app.UiAutomation;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static com.vinayak.badminton.nativepreview.V2820Test.*;
import static com.vinayak.badminton.nativepreview.RC22Test.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class RC39Acceptance {
 static Context device()throws Exception{
  Context c=pilot();assertEquals(33,Build.VERSION.SDK_INT);
  assertEquals(33060L,c.getPackageManager().getPackageInfo(c.getPackageName(),0).getLongVersionCode());
  return c;
 }
 static void trace(String stage,MainActivity a,View v){
  android.util.Log.i("RC39Probe",stage+" activity="+System.identityHashCode(a)+" changing="+a.isChangingConfigurations()+
   " root="+System.identityHashCode(v.getRootView())+" attached="+v.isAttachedToWindow()+
   " amount="+(v.getRootView().findViewWithTag("rc:amount")!=null)+" windows="+WindowInspector.getGlobalWindowViews().size());
 }
 @Test public void repeatedOpenAndCancel()throws Exception{
  Context c=device();LedgerDatabase db=RC25Test.open(c);
  try{
   String before=canonical(db);assertEquals(25,db.dao().contributions().size());
   for(int j=0;j<2;j++){
    boolean night=j==1;
    assertTrue(c.getSharedPreferences("club_ui",Context.MODE_PRIVATE).edit().putBoolean("dark",night).commit());
    try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(c,MainActivity.class))){
     await(a,"home:dues",v->assertNotNull(v));
     for(int k=0;k<5;k++){
      if(k==3){a.recreate();await(a,"home:dues",v->assertNotNull(v));}
      final int i=k+5*j;
      AtomicReference<MainActivity> owner=new AtomicReference<>();
      AtomicReference<View> root=new AtomicReference<>();
      a.onActivity(x->{assertEquals(night,x.dark2820());owner.set(x);invoke(x,"openPayment",new Class<?>[]{String.class},"DEMO-02");});
      await(a,"rc:month",v->{
       trace("month-"+i,owner.get(),v);root.set(v.getRootView());
       assertNotNull(root.get().findViewWithTag("rc:amount"));
       ((EditText)v).setText("2026-12");
      });
      Thread.sleep(new long[]{0,80,500,1200,2000}[k]);
      await(a,"rc:amount",v->{
       trace("amount-"+i,owner.get(),v);
       assertSame(root.get(),v.getRootView());assertTrue(v.isAttachedToWindow());
       assertTrue(v.isEnabled());assertEquals("",((EditText)v).getText().toString());
       ((EditText)v).setText(String.valueOf(600+i));
      });
      idle();
      a.onActivity(x->{assertSame(owner.get(),x);assertTrue(root.get().isAttachedToWindow());});
      await(a,"rc:amount",v->assertEquals(String.valueOf(600+i),((EditText)v).getText().toString()));
      if(k==4)screenshot(c,"payment-"+j);
      tap(a,"payment:close32");
      a.onActivity(x->assertFalse(root.get().isAttachedToWindow()));
      assertTrue("Cancel changed ledger",before.equals(canonical(db)));
     }
    }
   }
   assertTrue(c.getSharedPreferences("club_ui",Context.MODE_PRIVATE).edit().putBoolean("dark",false).commit());
   assertEquals(25,db.dao().contributions().size());
  }finally{db.close();}
 }
 @Test public void exportForReopen()throws Exception{
  Context c=device();LedgerDatabase db=RC25Test.open(c);
  try{
   String data=MigrationCodec.exportVerified(db);
   assertEquals(23250L,MigrationCodec.inspect(data).closingBalance);
   RC25Test.write(c,"synthetic-copy.json",data);
   assertEquals(data,RC25Test.read(c,"synthetic-copy.json"));
   RC25Test.write(c,"before-reopen.txt",MigrationCodec.sha256(canonical(db)));
  }finally{db.close();}
 }
 @Test public void restoreAfterProcessExit()throws Exception{
  Context c=device();LedgerDatabase db=RC25Test.open(c);
  try{
   String expected=RC25Test.read(c,"before-reopen.txt");
   String data=RC25Test.read(c,"synthetic-copy.json");
   String name="rc39-synthetic-replay.db";assertFalse(c.getDatabasePath(name).exists());
   assertEquals(expected,MigrationCodec.sha256(canonical(db)));
   File copy=new File(dir(c),"synthetic-copy.json");
   PremiumV27BackupStaging.verify(copy,data.getBytes(StandardCharsets.UTF_8));
   assertFalse(BackupRecoveryV259.dryRun(c,data).isEmpty());
   MigrationCodec.Preview verified=MigrationCodec.inspect(data);
   LedgerDatabase tmp=Room.databaseBuilder(c,LedgerDatabase.class,name).build();
   try{MigrationCodec.importChecked(tmp,verified);}finally{tmp.close();}
   tmp=Room.databaseBuilder(c,LedgerDatabase.class,name).build();
   try{
    assertEquals(expected,MigrationCodec.sha256(canonical(tmp)));
    assertEquals(25,tmp.dao().contributions().size());assertEquals(4,tmp.dao().members().size());
    assertEquals(23250L,MigrationCodec.inspect(MigrationCodec.exportVerified(tmp)).closingBalance);
    assertEquals(6000L,ClubPdf289.history(tmp.dao(),"DEMO-02","2026-12").total());
    boolean rejected=false;
    try{MigrationCodec.inspect(data.substring(0,data.length()/2));}catch(Exception malformed){rejected=true;}
    assertTrue("Truncated export accepted",rejected);assertEquals(expected,MigrationCodec.sha256(canonical(tmp)));
   }finally{tmp.close();}
   assertEquals(expected,MigrationCodec.sha256(canonical(db)));
   RC25Test.write(c,"recovered.txt","Restored persisted synthetic Room copy after process restart. Four players, 25 contributions, closing 23250, DEMO-02 history 6000. Canonical ledgers equal. Truncated copy rejected.");
  }finally{db.close();}
 }
 @Test public void printPreviewOnly()throws Exception{
  Context c=device();LedgerDatabase db=RC25Test.open(c);
  try{
   String before=canonical(db);
   File pdf=ClassicLedgerV231.master(c,db.dao(),"2026-12");try(android.os.ParcelFileDescriptor fd=android.os.ParcelFileDescriptor.open(pdf,android.os.ParcelFileDescriptor.MODE_READ_ONLY);
    android.graphics.pdf.PdfRenderer doc=new android.graphics.pdf.PdfRenderer(fd)){
    assertEquals(1,doc.getPageCount());
    try(android.graphics.pdf.PdfRenderer.Page page=doc.openPage(0)){
     assertEquals(842,page.getWidth());assertEquals(595,page.getHeight());
    }
   }
   try(FileOutputStream out=new FileOutputStream(new File(dir(c),"classic39.pdf"))){
    out.write(java.nio.file.Files.readAllBytes(pdf.toPath()));out.getFD().sync();
   }
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(c,MainActivity.class))){
    await(a,"home:dues",v->assertNotNull(v));
    UiAutomation ui=InstrumentationRegistry.getInstrumentation().getUiAutomation();
    a.onActivity(x->invoke(x,"printClassicLandscape",new Class<?>[]{String.class},"2026-12"));
    String pkg="";
    for(int i=0;i<90;i++){
     Thread.sleep(200);AccessibilityNodeInfo node=ui.getRootInActiveWindow();
     if(node!=null){pkg=String.valueOf(node.getPackageName());if("com.android.printspooler".equals(pkg))break;}
    }
    assertEquals("com.android.printspooler",pkg);
    Thread.sleep(3200);screenshot(c,"system-preview");
    assertTrue(ui.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK));Thread.sleep(900);
    await(a,"home:dues",v->assertNotNull(v));
    assertTrue(before.equals(canonical(db)));
   }
  }finally{db.close();}
 }
}
