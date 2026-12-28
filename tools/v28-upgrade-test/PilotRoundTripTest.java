package com.vinayak.badminton.nativepreview;
import android.content.*;
import android.graphics.Rect;
import android.os.*;
import android.app.UiAutomation;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.room.Room;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Pattern;
import java.io.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static com.vinayak.badminton.nativepreview.V2820Test.*;
import static com.vinayak.badminton.nativepreview.RC22Test.*;

// Test APK only. Fresh emulators, the fixed pilot ID and the fictional four-player ledger.
@RunWith(AndroidJUnit4.class)
public class PilotRoundTripTest {
 private final UiAutomation ui=InstrumentationRegistry.getInstrumentation().getUiAutomation();
 @org.junit.Before public void enableUiIds(){
  android.accessibilityservice.AccessibilityServiceInfo info=ui.getServiceInfo();
  info.flags|=android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;
  ui.setServiceInfo(info);
 }
 private Context target(){
  Context ctx=pilot();assertEquals(35,Build.VERSION.SDK_INT);
  assertTrue(Build.HARDWARE.contains("ranchu")||Build.PRODUCT.startsWith("sdk"));
  return ctx;
 }
 private AccessibilityNodeInfo find(AccessibilityNodeInfo v,Pattern p){
  if(v==null)return null;
  if(v.isVisibleToUser()){
   for(Object val:new Object[]{v.getText(),v.getContentDescription(),v.getViewIdResourceName()})
    if(val!=null&&p.matcher(val.toString()).matches())return v;
  }
  for(int i=0;i<v.getChildCount();i++){AccessibilityNodeInfo a=find(v.getChild(i),p);if(a!=null)return a;}
  return null;
 }
 private AccessibilityNodeInfo waitView(String key,int wait)throws Exception{
  long until=SystemClock.elapsedRealtime()+wait;
  Pattern p=Pattern.compile(key,Pattern.CASE_INSENSITIVE|Pattern.DOTALL);
  do{
   AccessibilityNodeInfo root=ui.getRootInActiveWindow();
   if(find(root,Pattern.compile("Pixel Launcher isn.t responding"))!=null){
    AccessibilityNodeInfo waitButton=find(root,Pattern.compile("android:id/aerr_wait"));
    if(waitButton!=null&&"android".equals(String.valueOf(waitButton.getPackageName()))){
     waitButton.performAction(AccessibilityNodeInfo.ACTION_CLICK);Thread.sleep(750);continue;
    }
   }
   AccessibilityNodeInfo a=find(root,p);if(a!=null)return a;
   Thread.sleep(250);
  }while(SystemClock.elapsedRealtime()<until);
  return null;
 }
 private void record(AccessibilityNodeInfo v,StringBuilder text){
  if(v==null||text.length()>9000)return;
  if(v.isVisibleToUser())text.append(v.getViewIdResourceName()).append(" ").append(v.getText()).append(" ").append(v.getContentDescription()).append("\n");
  for(int i=0;i<v.getChildCount();i++)record(v.getChild(i),text);
 }
 private AccessibilityNodeInfo need(String key)throws Exception{
  AccessibilityNodeInfo a=waitView(key,30000);
  if(a==null){
   StringBuilder log=new StringBuilder();record(ui.getRootInActiveWindow(),log);
   fail("Missing "+key+"\n"+log);
  }
  return a;
 }
 private void press(AccessibilityNodeInfo v)throws Exception{
  String pkg=String.valueOf(v.getPackageName());
  assertTrue(pkg,pkg.endsWith(".documentsui")||pkg.equals("com.android.printspooler")||pkg.equals(target().getPackageName()));
  Rect area=new Rect();v.getBoundsInScreen(area);
  for(AccessibilityNodeInfo a=v;a!=null;a=a.getParent()){
   if(a.isClickable()&&a.performAction(AccessibilityNodeInfo.ACTION_CLICK)){Thread.sleep(650);return;}
  }
  assertFalse(area.isEmpty());
  try(ParcelFileDescriptor fd=ui.executeShellCommand("input tap "+area.centerX()+" "+area.centerY());
    FileInputStream stream=new FileInputStream(fd.getFileDescriptor())){while(stream.read()!=-1){}}
  Thread.sleep(750);
 }
 private void saveInDownloads(String name)throws Exception{
  need("Save|.*:id/button1");
  Thread.sleep(600);
  AccessibilityNodeInfo edit=need("Save|.*:id/button1");
  assertTrue(String.valueOf(edit.getPackageName()).endsWith(".documentsui"));
  screenshot(target(),name);
  press(need("Save|.*:id/button1"));
 }
 private void choose()throws Exception{
  String key="Roundtrip39(\\.json)?";
  AccessibilityNodeInfo file=waitView(key,4000);
  if(file==null){
   AccessibilityNodeInfo drawer=waitView("Show roots|Show navigation drawer|Open navigation drawer|Navigate up|Show locations",2000);
   if(drawer!=null){press(drawer);press(need("Downloads"));}
   file=need(key);
  }
  screenshot(target(),"pick39");press(file);
  AccessibilityNodeInfo confirm=waitView("Open",900);
  if(confirm!=null&&String.valueOf(confirm.getPackageName()).endsWith(".documentsui"))press(confirm);
 }
 private void check(Context ctx,String phase)throws Exception{
  LedgerDatabase db=RC25Test.open(ctx);
  try{
   String snap=canonical(db);
   assertEquals(4,db.dao().members().size());assertEquals(25,db.dao().contributions().size());
   assertEquals(23250L,MigrationCodec.inspect(MigrationCodec.exportVerified(db)).closingBalance);
   assertEquals(6000L,ClubPdf289.history(db.dao(),"DEMO-02","2026-12").total());
   List<ReportMath.Result> rows=ReportMath.monthly(db.dao(),"2027-01");
   ReportMath.Result dec=rows.get(rows.size()-2),jan=rows.get(rows.size()-1);
   assertEquals("2026-12",dec.month);assertEquals(23000,dec.closing);assertEquals(dec.closing,jan.opening);
   assertEquals(250,jan.collections);assertEquals(23250,jan.closing);
   RC25Test.write(ctx,phase+".sha256",MigrationCodec.sha256(snap)+"\n");
   RC25Test.write(ctx,phase+".txt","4 players / 25 contributions / six months 6000 / Dec close 23000 / Jan open 23000 / Jan advance 250 / close 23250\n");
   if(phase.equals("rc39")){
    File classic=ClassicLedgerV231.master(ctx,db.dao(),"2026-12");
    try(FileOutputStream output=new FileOutputStream(new File(dir(ctx),"classic-source.pdf"))){
     output.write(Files.readAllBytes(classic.toPath()));output.getFD().sync();
    }
   }
  }finally{db.close();}
 }
 @Test public void checkpoint()throws Exception{
  Context ctx=target();
  String label=ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0).versionName;
  assertTrue(label.matches("29[.]0-pilot[.]39"));
  check(ctx,"rc"+label.substring(label.length()-2));
 }
 @Test public void saveBackup()throws Exception{
  Context ctx=target();check(ctx,"beforeExport");
  try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
   await(a,"home:dues",v->assertNotNull(v));
   a.onActivity(act->invoke(act,"startVerifiedExport",new Class<?>[]{}));
   saveInDownloads("save39");need("Verified JSON saved and checked");
   screenshot(ctx,"verified39");button(a,android.R.id.button1);
  }
  check(ctx,"afterExport");
 }
 @Test public void printClassic()throws Exception{
  Context ctx=target();check(ctx,"beforePrint");
  try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
   await(a,"home:dues",v->assertNotNull(v));
   a.onActivity(act->invoke(act,"printClassicLandscape",new Class<?>[]{String.class},"2026-12"));
   need(".*:id/destination_spinner");
   need(".*ISO A4.*");need("Page 1 of 1|1/1");
   if(waitView("Save as PDF",1400)==null){
    press(need(".*:id/destination_spinner"));press(need("Save as PDF"));
   }
   need(".*ISO A4.*");need("Page 1 of 1|1/1");
   need(".*:id/print_button|Save to PDF");
   Thread.sleep(2200);screenshot(ctx,"spool39");
   need("Save as PDF");
   AccessibilityNodeInfo confirm=need(".*:id/print_button|Save to PDF");
   assertEquals("com.android.printspooler",String.valueOf(confirm.getPackageName()));
   press(confirm);
   saveInDownloads("printsave39");
   need(".*Badminton Pilot.*|.*December 2026.*|.*Quick actions.*");
  }
  check(ctx,"afterPrint");
 }
 @Test public void restoreOnEmpty()throws Exception{
  Context ctx=target();
  LedgerDatabase empty=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{assertNull(empty.dao().meta());assertTrue(empty.dao().contributions().isEmpty());}finally{empty.close();}
  try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
   need("Import verified ledger");
   a.onActivity(act->invoke(act,"pickMigration",new Class<?>[]{}));
   choose();need("Verified ledger ready");screenshot(ctx,"review39");
   button(a,android.R.id.button1);await(a,"home:dues",v->assertNotNull(v));idle();screenshot(ctx,"restored39");
  }
  check(ctx,"restored");
 }
 @Test public void protectedReopen()throws Exception{
  Context ctx=target();check(ctx,"reopened");
  try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
   await(a,"home:dues",v->assertNotNull(v));
   a.onActivity(act->invoke(act,"pickMigration",new Class<?>[]{}));
   choose();need("Restore preview.*read only");screenshot(ctx,"protected39");
   assertNull(waitView("Import securely",700));button(a,android.R.id.button1);
  }
  check(ctx,"protected");
 }
}
