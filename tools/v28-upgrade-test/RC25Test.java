package com.vinayak.badminton.nativepreview;
import android.content.*;
import android.widget.*;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static com.vinayak.badminton.nativepreview.V2820Test.*;
import static com.vinayak.badminton.nativepreview.RC22Test.*;
import java.io.*;
import org.json.*;
import java.util.Locale;
import java.time.YearMonth;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.lang.reflect.Field;

@RunWith(AndroidJUnit4.class)
public class RC25Test {
 static final String UNFINISHED="pay-rc25-uncommitted";
 static LedgerDatabase open(Context ctx){
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  assertEquals("DEMO CLUB - synthetic only",db.dao().meta().club);return db;
 }
 static void write(Context ctx,String key,String value)throws Exception{
  try(FileOutputStream out=new FileOutputStream(new File(dir(ctx),key))){
   out.write(value.getBytes(StandardCharsets.UTF_8));out.getFD().sync();
  }
 }
 static String read(Context ctx,String key)throws Exception{
  return new String(Files.readAllBytes(new File(dir(ctx),key).toPath()),StandardCharsets.UTF_8);
 }
 static void drain(ActivityScenario<MainActivity> a)throws Exception{
  CountDownLatch latch=new CountDownLatch(1);
  a.onActivity(act->{
   try{
    Field field=MainActivity.class.getDeclaredField("io");field.setAccessible(true);
    ((ExecutorService)field.get(act)).execute(latch::countDown);
   }catch(Exception e){throw new AssertionError(e);}
  });
  assertTrue(latch.await(30,TimeUnit.SECONDS));idle();
 }
 // The shell harness deliberately stops only the emulator pilot after the
 // durable signal. If it fails to do so, the transaction still rolls back.
 @Test public void holdOpenTransaction()throws Exception{
  Context ctx=pilot();LedgerDatabase db=open(ctx);
  try{
   LedgerDao dao=db.dao();assertEquals(25,dao.contributions().size());assertEquals("",Safety25.pending(ctx));
   write(ctx,"before25.sha",MigrationCodec.sha256(canonical(db)));
   db.beginTransaction();
   try{
    Safety25.begin(ctx,UNFINISHED);
    Contribution c=new Contribution();
    c.id=UNFINISHED;c.memberId="DEMO-03";c.feeMonth="2026-12";c.kind="cash";c.method="Cash";
    c.receivedDate="2026-12-27";c.amount=700;dao.insertPayment(c);
    assertEquals(26,dao.contributions().size());
    File stage=new File(ctx.getCacheDir(),"interrupted27");
    assertTrue(stage.mkdir());
    byte[] original=demo().getBytes(StandardCharsets.UTF_8);
    Recovery27.publish(new File(stage,"prior.json"),original,stage.getUsableSpace(),(out,data)->out.write(data));
    Recovery27.publish(new File(stage,"partial.json"),original,stage.getUsableSpace(),(out,data)->{
     out.write(data,0,127);out.flush();out.getFD().sync();
     try{
      write(ctx,"ready25.signal","OPEN");
      Thread.sleep(90000);fail("Expected emulator process stop before commit.");
     }catch(Exception ex){throw new IOException(ex);}
    });
   }finally{db.endTransaction();}
  }finally{db.close();}
 }
 @Test public void rollbackAndRapidTaps()throws Exception{
  Context ctx=pilot();LedgerDatabase db=open(ctx);
  try{
   LedgerDao dao=db.dao();assertEquals(25,dao.contributions().size());
   assertEquals(read(ctx,"before25.sha"),MigrationCodec.sha256(canonical(db)));
   File stage=new File(ctx.getCacheDir(),"interrupted27");
   assertFalse(new File(stage,"partial.json").exists());
   byte[] original=demo().getBytes(StandardCharsets.UTF_8);
   assertArrayEquals(original,Files.readAllBytes(new File(stage,"prior.json").toPath()));
   Recovery27.publish(new File(stage,"retry.json"),original,stage.getUsableSpace(),(out,data)->out.write(data));
   assertArrayEquals(original,Files.readAllBytes(new File(stage,"retry.json").toPath()));
   assertEquals(0,stage.listFiles((dir,name)->name.endsWith(".part")).length);
   write(ctx,"interrupted-backup.txt","Process stopped during staged backup. Old JSON identical. No partial JSON published. Retry verified.");
   assertEquals(UNFINISHED,Safety25.pending(ctx));
   assertFalse(Safety25.clear(ctx,"pay-wrong"));
   long now=System.currentTimeMillis();
   assertEquals("Recent",Safety25.freshness(now,now-Safety25.DAY+1,Safety25.DAY));
   assertEquals("Refresh needed",Safety25.freshness(now,now-Safety25.DAY,Safety25.DAY));
   assertEquals("Check device clock",Safety25.freshness(now,now+1,Safety25.DAY));
   assertEquals("No verified copy",Safety25.freshness(now,0,Safety25.DAY));
   assertTrue(Safety25.privateStatus(ctx,db,now+2*Safety25.DAY).startsWith("Refresh needed"));
   int audits=dao.auditEvents().size();
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"payment:result",v->assertTrue(((TextView)v).getText().toString().startsWith("No saved payment")));
    screenshot(ctx,"interrupted");tap(a,"payment:finish-review");button(a,android.R.id.button1);drain(a);
    assertEquals("",Safety25.pending(ctx));assertEquals(25,dao.contributions().size());
    fill(a,"DEMO-03","2026-12","700");
    await(a,"rc:save",v->{v.performClick();v.performClick();v.performClick();});
    defaults(a);tap(a,"receipt:cancel");drain(a);
    assertEquals(26,dao.contributions().size());assertEquals(audits+1,dao.auditEvents().size());
    assertEquals("",Safety25.pending(ctx));
    Contribution recorded=null;Member member=null;
    for(Contribution c:dao.contributions())if(c.amount==700&&c.memberId.equals("DEMO-03"))recorded=c;
    for(Member m:dao.members())if(m.id.equals("DEMO-03"))member=m;
    assertNotNull(member);assertNotNull(recorded);
    final Member chosen=member;final Contribution saved=recorded;
    String after=canonical(db);assertEquals(23950,MigrationCodec.inspect(MigrationCodec.exportVerified(db)).closingBalance);
    a.onActivity(act->invoke(act,"persistPayment",new Class<?>[]{Member.class,String.class,long.class,String.class,String.class,int.class,long.class},
     chosen,saved.feeMonth,saved.amount,saved.method,saved.id,0,0L));
    drain(a);assertTrue(after.equals(canonical(db)));assertEquals(audits+1,dao.auditEvents().size());
    recovery(ctx,db,23950);
    write(ctx,"after25.sha",MigrationCodec.sha256(after));
    // Model a committed payment whose process ended before clearing its reminder.
    Safety25.begin(ctx,saved.id);
   }
  }finally{db.close();}
 }
 @Test public void restartCommittedAndWideReview()throws Exception{
  Context ctx=pilot();LedgerDatabase db=open(ctx);
  try{
   String hash=read(ctx,"after25.sha");
   assertEquals(hash,MigrationCodec.sha256(canonical(db)));assertEquals(26,db.dao().contributions().size());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    a.onActivity(act->assertTrue(act.getResources().getConfiguration().screenWidthDp>=600));
    await(a,"payment:result",v->assertTrue(((TextView)v).getText().toString().startsWith("Payment saved")));
    screenshot(ctx,"committed");tap(a,"payment:finish-review");button(a,android.R.id.button1);drain(a);
    assertEquals("",Safety25.pending(ctx));tap(a,"home:readiness");
    await(a,"readiness:hold",v->assertEquals("Production on hold",((TextView)v).getText().toString()));
    screenshot(ctx,"readiness-wide");button(a,android.R.id.button2);
   }
   assertEquals(hash,MigrationCodec.sha256(canonical(db)));recovery(ctx,db,23950);
  }finally{db.close();}
 }
 @Test public void compatibilityReview()throws Exception{
  Context ctx=pilot();LedgerDatabase db=open(ctx);
  try{
   String before=canonical(db);assertEquals(25,db.dao().contributions().size());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:readiness");await(a,"readiness:hold",v->assertTrue(v.isShown()));
    screenshot(ctx,"readiness-phone");button(a,android.R.id.button2);
   }
   // Android 11 keeps the pilot files private. Return only a test summary.
   int count=0;
   for(String name:new String[]{"receipt-payment","receipt-reissue","receipt-caption","receipt-adjusted","period-1","period-3","period-12"}){
    File pdf=new File(dir(ctx),name+".pdf");assertTrue(name,pdf.isFile());
    try(android.os.ParcelFileDescriptor fd=android.os.ParcelFileDescriptor.open(pdf,android.os.ParcelFileDescriptor.MODE_READ_ONLY);
        android.graphics.pdf.PdfRenderer doc=new android.graphics.pdf.PdfRenderer(fd)){
     int pages=name.equals("receipt-caption")?3:(name.equals("receipt-adjusted")||name.equals("receipt-payment"))?2:1;
     assertEquals(pages,doc.getPageCount());count+=pages;
    }
   }
   assertEquals(11,count);
   android.os.Bundle proof=new android.os.Bundle();
   proof.putString("pilotCompatibility","7 PDFs verified inside pilot, 11 pages");
   androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendStatus(2,proof);
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void summaryBoundaries()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao d=db.dao();
   YearMonth dec=YearMonth.parse("2026-12");
   java.util.List<Contribution> rows=d.contributions();
   PeriodSummary24 initial=new PeriodSummary24(d.meta(),d.members(),rows,dec,dec,dec);
   assertEquals(1600L,initial.dues);assertEquals(0L,initial.early);assertEquals(4,initial.assessed);
   Contribution selected=null;
   for(Contribution c:rows)if("DEMO-02".equals(c.memberId)&&dec.toString().equals(c.feeMonth))selected=c;
   assertNotNull(selected);selected.receivedDate="2026-11-30";
   PeriodSummary24 early=new PeriodSummary24(d.meta(),d.members(),rows,dec,dec,dec);
   assertEquals(400L,early.early);assertEquals(1600L,early.dues);
   selected.approximate=true;
   PeriodSummary24 unknown=new PeriodSummary24(d.meta(),d.members(),rows,dec,dec,dec);
   assertEquals(0L,unknown.early);assertEquals(1,unknown.undated);
   PeriodSummary24 future=new PeriodSummary24(d.meta(),d.members(),rows,dec,dec,dec.minusMonths(1));
   assertEquals(2400L,future.future);assertEquals(0L,future.dues);assertEquals(0,future.assessed);
   selected.approximate=false;selected.receivedDate="2026-12-01";
   assertEquals(0L,new PeriodSummary24(d.meta(),d.members(),rows,dec,dec,dec).early);
   // A valid, older backup must not be described as current.
   assertTrue(Safety25.privateStatus(ctx,db,System.currentTimeMillis()).startsWith("Different from current ledger"));
  }finally{db.close();}
 }
 @Test public void tenYearReports()throws Exception{
  Context ctx=pilot();JSONObject envelope=new JSONObject(demo()),ledger=envelope.getJSONObject("ledger");
  JSONArray players=new JSONArray(),payments=new JSONArray();
  for(int i=1;i<=100;i++){
   String id=String.format(Locale.ROOT,"Court %03d",i);
   players.put(new JSONObject().put("id","p"+i).put("name",id).put("active",true));
   for(int j=0;j<120;j++){
    String key=YearMonth.of(2026,1).plusMonths(j).toString();
    payments.put(new JSONObject().put("id","p"+i+"-"+j).put("playerId","p"+i).put("date",key+"-05").put("feeMonth",key)
     .put("kind","cash").put("amount",1000).put("method","Cash").put("note","Synthetic ₹ परीक्षण").put("historical",false).put("dateApprox",false));
   }
  }
  ledger.put("openingMonth","2026-01").put("inventoryStock",new JSONObject()).put("players",players).put("payments",payments);
  envelope.getJSONObject("hash").put("value",MigrationCodec.sha256(MigrationCodec.canonical(ledger)));
  envelope.getJSONObject("summary").put("players",100).put("payments",12000).put("closingMonth","2035-12").put("closingBalance",12000000);
  LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.Preview source=MigrationCodec.inspect(envelope.toString());
   assertEquals(12000000,source.closingBalance);MigrationCodec.importChecked(db,source);LedgerDao dao=db.dao();
   assertEquals(100,dao.members().size());assertEquals(12000,dao.contributions().size());
   LedgerMeta meta=dao.meta();
   assertTrue(meta.sourceLedgerJson.getBytes(StandardCharsets.UTF_8).length>2097152);
   assertEquals(source.hash,MigrationCodec.sha256(meta.sourceLedgerJson));
   assertTrue(meta.sourceLedgerJson.equals(MigrationCodec.canonical(source.ledger)));
   write(ctx,"ledger-window.txt","12,000 rows · "+meta.sourceLedgerJson.getBytes(StandardCharsets.UTF_8).length+" bytes · original canonical UTF-8 and SHA-256 match");
   ClubPdf289 render=new ClubPdf289();
   for(int n:new int[]{1,3,12})inspect(ctx,render.report(ctx,dao,new Period289("2035-12",n)),"decade-"+n,7);
   inspect(ctx,render.annual(ctx,dao,new Period289("2035-12",12)),"decade-comparison",8);
   assertEquals(12000000,MigrationCodec.inspect(MigrationCodec.exportVerified(db)).closingBalance);
  }finally{db.close();}
 }
}
