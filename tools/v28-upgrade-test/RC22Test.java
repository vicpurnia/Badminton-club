package com.vinayak.badminton.nativepreview;
import android.content.*;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static com.vinayak.badminton.nativepreview.V2820Test.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class RC22Test {
 static Context pilot(){
  Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  assertEquals("com.vinayak.badminton.premiumv24.pilot",ctx.getPackageName());
  assertTrue("Ephemeral emulator only",android.os.Build.FINGERPRINT.contains("generic")||android.os.Build.MODEL.contains("sdk")||android.os.Build.HARDWARE.contains("ranchu"));
  return ctx;
 }
 static byte[] bytes(InputStream in)throws Exception{
  try(InputStream src=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buf=new byte[8192];int n;while((n=src.read(buf))!=-1)out.write(buf,0,n);return out.toByteArray();
  }
 }
 static String demo()throws Exception{
  return new String(bytes(InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("demo.json")),StandardCharsets.UTF_8);
 }
 static void tap(ActivityScenario<MainActivity> a,String tag)throws Exception{
  await(a,tag,v->{
   if(v instanceof CheckBox){
    CheckBox box=(CheckBox)v;boolean was=box.isChecked();box.performClick();
    assertEquals(tag,!was,box.isChecked());
   }else assertTrue(tag,v.performClick());
  });idle();
 }
 static void button(ActivityScenario<MainActivity> a,int id)throws Exception{
  for(int i=0;i<150;i++){
   java.util.concurrent.atomic.AtomicBoolean clicked=new java.util.concurrent.atomic.AtomicBoolean();
   a.onActivity(activity->{
    for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){
     View b=root.findViewById(id);
     if(b!=null&&b.isShown()&&b.isEnabled()){clicked.set(b.performClick());break;}
    }
   });
   if(clicked.get()){idle();return;}Thread.sleep(100);
  }
  fail("Dialog button unavailable "+id);
 }
 static void idle()throws Exception{Thread.sleep(400);InstrumentationRegistry.getInstrumentation().waitForIdleSync();}
 static void fill(ActivityScenario<MainActivity> a,String id,String month,String value)throws Exception{
  a.onActivity(activity->invoke(activity,"openPayment",new Class<?>[]{String.class},id));
  await(a,"rc:month",v->((EditText)v).setText(month));
  await(a,"rc:amount",v->((EditText)v).setText(value));idle();
 }
 static void defaults(ActivityScenario<MainActivity> a)throws Exception{
  await(a,"receipt:history",v->assertFalse(((CheckBox)v).isChecked()));
  await(a,"receipt:balance",v->assertFalse(((CheckBox)v).isChecked()));
  await(a,"receipt:note",v->assertEquals("",((EditText)v).getText().toString()));
 }
 static Preview2815 page(ActivityScenario<MainActivity> a,int index,int count)throws Exception{
  String label=index+" / "+count;
  AtomicReference<Preview2815> ref=new AtomicReference<>();
  for(int i=0;i<150;i++){
   a.onActivity(activity->{
    try{
     Field f=MainActivity.class.getDeclaredField("viewer2815");f.setAccessible(true);
     Preview2815 p=(Preview2815)f.get(activity);
     if(p!=null&&!p.stopped&&label.contentEquals(p.position.getText())&&p.whats.isEnabled())ref.set(p);
    }catch(Exception ex){throw new AssertionError(ex);}
   });
   if(ref.get()!=null)return ref.get();Thread.sleep(100);
  }
  throw new AssertionError("Preview did not reach "+label);
 }
 static void payloads(Context ctx,Preview2815 p)throws Exception{
  PremiumV2799PdfShare.verify(p.source);
  PremiumV2799PdfShare.Share copy=PremiumV2799PdfShare.snapshot(p.source.file.getParentFile(),p.source.file);
  try{
   PremiumV2799PdfShare.verify(copy);
   assertArrayEquals(p.source.sha256,copy.sha256);
   for(String pkg:new String[]{"com.whatsapp","com.whatsapp.w4b",null}){
    Intent intent=Preview2815.attachment(ctx,copy,pkg);
    assertEquals(pkg,intent.getPackage());assertEquals(Intent.ACTION_SEND,intent.getAction());
    assertEquals("application/pdf",intent.getType());assertNull(intent.getData());
    assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION,intent.getFlags());
    assertEquals(Collections.singleton(Intent.EXTRA_STREAM),intent.getExtras().keySet());
    Uri uri=intent.getParcelableExtra(Intent.EXTRA_STREAM);
    assertEquals("content",uri.getScheme());assertEquals(ctx.getPackageName()+".files",uri.getAuthority());
    assertEquals(1,intent.getClipData().getItemCount());assertEquals(uri,intent.getClipData().getItemAt(0).getUri());
    assertArrayEquals(Files.readAllBytes(p.source.file.toPath()),bytes(ctx.getContentResolver().openInputStream(uri)));
   }
  }finally{copy.file.delete();}
 }
 static void recovery(Context ctx,LedgerDatabase db,long expected)throws Exception{
  String check=BackupGuardian.verifyLatestPrivate(ctx);assertTrue(check.contains("SHA-256"));
  File[] files=new File(ctx.getFilesDir(),"verified_backups").listFiles((d,n)->n.startsWith("Badminton_Verified_")&&n.endsWith(".json"));
  assertNotNull(files);assertTrue(files.length>0);Arrays.sort(files,Comparator.comparing(File::getName));File file=files[files.length-1];
  assertTrue(check.contains(file.getName()));
  byte[] data=Files.readAllBytes(file.toPath());PremiumV27BackupStaging.verify(file,data);
  String json=new String(data,StandardCharsets.UTF_8);String original=canonical(db);
  assertFalse(BackupRecoveryV259.dryRun(ctx,json).isEmpty());
  MigrationCodec.Preview p=MigrationCodec.inspect(json);assertEquals(expected,p.closingBalance);
  LedgerDatabase tmp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{MigrationCodec.importChecked(tmp,p);assertTrue("Exact restored ledger",original.equals(canonical(tmp)));}
  finally{tmp.close();}
  assertTrue(original.equals(canonical(db)));
 }
 @Test public void demoPaymentsAndPrivacy()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   LedgerDao dao=db.dao();assertNull("Require empty pilot",dao.meta());
   MigrationCodec.Preview original=MigrationCodec.inspect(demo());
   assertEquals(22400L,original.closingBalance);MigrationCodec.importChecked(db,original);
   assertEquals(4,dao.members().size());assertEquals(23,dao.contributions().size());
   Fees2820 fees=new Fees2820(dao.meta(),dao.contributions());
   assertEquals(1600L,new Fees2820.Month(fees,dao.members(),"2026-12").total);assertEquals(600,fees.due("DEMO-02","2026-12"));
   Member player=null;for(Member m:dao.members())if("DEMO-02".equals(m.id))player=m;
   assertNotNull(player);final Member chosen=player;
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:dues",v->assertNotNull(v));screenshot(ctx,"demo-before");
    fill(a,chosen.id,"2026-12","600");tap(a,"rc:save");button(a,android.R.id.button2);
    assertEquals(23,dao.contributions().size());
    await(a,"rc:amount",v->assertEquals("600",((EditText)v).getText().toString()));
    tap(a,"rc:save");button(a,android.R.id.button1);
    defaults(a);assertEquals(24,dao.contributions().size());
    assertEquals(6000L,ClubPdf289.history(dao,chosen.id,"2026-12").total());
    tap(a,"receipt:history");tap(a,"receipt:today");screenshot(ctx,"history-choice");button(a,android.R.id.button1);
    page(a,1,2);tap(a,"preview:next");Preview2815 p=page(a,2,2);screenshot(ctx,"history-preview");
    inspect(ctx,p.source.file,"receipt-payment",2);payloads(ctx,p);
    a.onActivity(activity->p.dialog.dismiss());idle();
    Contribution found=null;for(Contribution c:dao.contributions())if(c.amount==600&&chosen.id.equals(c.memberId))found=c;
    assertNotNull(found);final Contribution payment=found;
    a.onActivity(activity->invoke(activity,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},chosen,payment));
    defaults(a);button(a,android.R.id.button1);
    Preview2815 reissue=page(a,1,1);inspect(ctx,reissue.source.file,"receipt-reissue",1);payloads(ctx,reissue);
    a.onActivity(activity->reissue.dialog.dismiss());idle();
    assertEquals(24,dao.contributions().size());recovery(ctx,db,23000);
    String future=YearMonth.now().plusMonths(1).toString();
    if(future.compareTo("2026-12")<=0)future="2027-01";
    fill(a,"DEMO-03",future,"250");tap(a,"rc:save");button(a,android.R.id.button1);defaults(a);
    assertEquals(25,dao.contributions().size());assertEquals(250L,new Fees2820(dao.meta(),dao.contributions()).paid("DEMO-03",future));
    assertEquals(0L,new Fees2820(dao.meta(),dao.contributions()).paid("DEMO-03","2026-12"));
    button(a,android.R.id.button2);recovery(ctx,db,23250);
    LedgerDatabase tmp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
    try{
     MigrationCodec.importChecked(tmp,MigrationCodec.inspect(MigrationCodec.exportVerified(db)));LedgerDao copy=tmp.dao();
     String raw=CashCorrectionsV256.append(copy.meta().inventoryStockJson,copy.contributions(),payment,450,"CORRECT","Synthetic correction","rc22-correction","test");
     assertEquals(1,copy.updateInventoryJson(raw));assertEquals(5850L,ClubPdf289.history(copy,chosen.id,"2026-12").total());
     assertEquals(150L,new Fees2820(copy.meta(),copy.contributions()).due(chosen.id,"2026-12"));
     assertTrue(Fees2820.audit(copy,payment).contains("CORRECT"));
    }finally{tmp.close();}
    assertEquals(6000L,ClubPdf289.history(dao,chosen.id,"2026-12").total());
   }
  }finally{db.close();}
 }
 @Test public void fiveYearReports()throws Exception{
  Context ctx=pilot();JSONObject envelope=new JSONObject(demo()),ledger=envelope.getJSONObject("ledger");
  JSONArray players=new JSONArray(),payments=new JSONArray();
  for(int i=1;i<=100;i++){
   String id=String.format(Locale.ROOT,"Court %03d",i);
   players.put(new JSONObject().put("id","p"+i).put("name",id).put("active",true));
   for(int j=0;j<60;j++){
    String key=YearMonth.of(2026,1).plusMonths(j).toString();
    payments.put(new JSONObject().put("id","p"+i+"-"+j).put("playerId","p"+i).put("date",key+"-05").put("feeMonth",key)
     .put("kind","cash").put("amount",1000).put("method","Cash").put("note","Synthetic").put("historical",false).put("dateApprox",false));
   }
  }
  ledger.put("openingMonth","2026-01").put("inventoryStock",new JSONObject()).put("players",players).put("payments",payments);
  envelope.getJSONObject("hash").put("value",MigrationCodec.sha256(MigrationCodec.canonical(ledger)));
  envelope.getJSONObject("summary").put("players",100).put("payments",6000).put("closingMonth","2030-12").put("closingBalance",6000000);
  LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.Preview source=MigrationCodec.inspect(envelope.toString());
   assertEquals(6000000,source.closingBalance);MigrationCodec.importChecked(db,source);LedgerDao dao=db.dao();
   assertEquals(100,dao.members().size());assertEquals(6000,dao.contributions().size());
   ClubPdf289 render=new ClubPdf289();
   for(int n:new int[]{1,3,12})inspect(ctx,render.report(ctx,dao,new Period289("2030-12",n)),"stress-"+n,7);
   inspect(ctx,render.annual(ctx,dao,new Period289("2030-12",12)),"stress-comparison",8);
   assertEquals(6000000,MigrationCodec.inspect(MigrationCodec.exportVerified(db)).closingBalance);
  }finally{db.close();}
 }
}
