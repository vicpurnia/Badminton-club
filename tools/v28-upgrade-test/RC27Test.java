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
import java.util.*;
import java.time.YearMonth;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class RC27Test {
 @Test public void recoveryAndDuplicateReview()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   LedgerDao dao=db.dao();String before=canonical(db);
   String source=MigrationCodec.exportVerified(db);
   MigrationCodec.Preview current=MigrationCodec.inspect(source);
   assertTrue(Recovery27.compare(current,current).startsWith("Exact ledger match"));
   assertTrue(Recovery27.compare(current,MigrationCodec.inspect(demo())).startsWith("Different ledgers"));
   BackupRecoveryV259.dryRun(ctx,source);
   File root=Files.createTempDirectory(ctx.getCacheDir().toPath(),"test27").toFile();
   File prior=new File(root,"prior.json"),next=new File(root,"next.json");
   byte[] bytes=source.getBytes(StandardCharsets.UTF_8);
   Recovery27.publish(prior,bytes,root.getUsableSpace(),(stream,payload)->stream.write(payload));
   for(int scenario=0;scenario<5;scenario++){
    final int mode=scenario;
    try{
     Recovery27.publish(mode==4?prior:next,bytes,mode==0?bytes.length-1:root.getUsableSpace(),(stream,payload)->{
      if(mode==0||mode==4)fail("Should fail before opening output");
      if(mode==1){stream.write(payload,0,127);throw new IOException("Interrupted write");}
      if(mode==2)stream.write(payload,0,payload.length-1);
      if(mode==3){byte[] bad=payload.clone();bad[42]^=1;stream.write(bad);}
     });
     fail("Unsafe write");
    }catch(IOException expected){}
    assertArrayEquals(bytes,Files.readAllBytes(prior.toPath()));
    assertFalse(next.exists());assertEquals(1,root.list().length);
   }
   Recovery27.publish(next,bytes,root.getUsableSpace(),(stream,payload)->stream.write(payload));
   assertArrayEquals(bytes,Files.readAllBytes(next.toPath()));
   next.delete();prior.delete();root.delete();
   List<Contribution> list=new ArrayList<>();LedgerMeta meta=dao.meta();
   for(int i=0;i<5;i++){
    Contribution c=new Contribution();c.kind="cash";c.id="r"+i;c.memberId=i==2?"DEMO-03":"DEMO-02";
    c.amount=600;c.feeMonth="2026-12";c.receivedDate=i==3?"2026-12-26":"2026-12-27";c.approximate=i==4;list.add(c);
   }
   Recovery27.Duplicates flags=new Recovery27.Duplicates(meta,list);
   assertEquals(new HashSet<>(Arrays.asList("r0","r1")),flags.ids);
   assertTrue(flags.warning("DEMO-02","2026-12",600,"2026-12-27").contains("#r0"));
   assertTrue(flags.warning("DEMO-02","2026-12",700,"2026-12-27").isEmpty());
   assertEquals(0,flags.references);assertEquals(before,canonical(db));
   RC25Test.write(ctx,"recovery27.txt","5 fault cases preserved the prior copy. Retry, exact and different restore previews, duplicate matching and separate member and date controls passed.");
  }finally{db.close();}
 }
 @Test public void monthlyBreakdownAndAppendix()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));
   LedgerDao dao=db.dao();
   Expense e=new Expense();e.id="training-pack";e.category="Shuttle pack";e.month="2026-12";
   e.date="2026-12-12";e.quantity=2;e.amount=1800;e.note="Synthetic";
   dao.insertExpense(e);
   Expense other=new Expense();other.id="training-hall";other.category="Court";other.month=e.month;other.date=e.date;
   other.quantity=1;other.amount=400;other.note="Synthetic";dao.insertExpense(other);
   StockUsage u=new StockUsage();u.id="training-use";u.month=e.month;u.date=e.date;u.shuttles=7;u.note="Synthetic";
   dao.insertStock(Collections.singletonList(u));
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.snapshot26(ctx,dao,e.month),"snapshot-shuttles",1);
   Member who=null;for(Member m:dao.members())if("DEMO-02".equals(m.id))who=m;
   assertNotNull(who);
   Contribution selected=null;
   for(int i=1;i<=20;i++){
    Contribution c=new Contribution();c.id="training-"+i;c.feeMonth=e.month;c.memberId=who.id;c.kind="cash";c.method="Cash";
    c.amount=10;c.receivedDate=e.date;c.approximate=i==20;dao.insertPayment(c);selected=c;
   }
   inspect(ctx,pdf.compose26(ctx,dao,who,e.month,selected,null,true,6,false,"",true),"receipt-paged",4);
   assertEquals(5600,ClubPdf289.history(dao,who.id,e.month).total());
  }finally{db.close();}
 }
 @Test public void compactQuickPreview()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);Member member=null;Contribution selected=null;
   for(Member m:db.dao().members())if("DEMO-02".equals(m.id))member=m;
   for(Contribution c:db.dao().contributions())if("DEMO-02".equals(c.memberId)&&c.amount==600)selected=c;
   final Member chosen=member;final Contribution row=selected;
   assertNotNull(chosen);assertNotNull(row);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:quick",v->assertNotNull(v));
    a.onActivity(act->{
     assertTrue(act.getResources().getConfiguration().fontScale>=1.99f);
     invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},chosen,row);
    });
    defaults(a);await(a,"receipt:quick6",v->v.requestRectangleOnScreen(new android.graphics.Rect(0,0,v.getWidth(),v.getHeight()),true));
    idle();await(a,"receipt:quick6",v->{
     android.graphics.Rect visible=new android.graphics.Rect();assertTrue(v.getGlobalVisibleRect(visible));
     assertTrue(visible.height()>0);assertTrue(v.isEnabled());assertTrue(v.isClickable());
    });
    screenshot(ctx,"compact-quick");tap(a,"receipt:quick6");Preview2815 p=page(a,1,3);payloads(ctx,p);
    a.onActivity(act->p.dialog.dismiss());idle();tap(a,"home:readiness");
    await(a,"readiness:hold",v->assertTrue(v.isShown()));screenshot(ctx,"compact-readiness");button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void twentyYearReports()throws Exception{
  Context ctx=pilot();JSONObject envelope=new JSONObject(demo()),ledger=envelope.getJSONObject("ledger");
  JSONArray players=new JSONArray(),payments=new JSONArray();
  for(int i=1;i<=100;i++){
   String id=String.format(Locale.ROOT,"Court %03d",i);
   players.put(new JSONObject().put("id","p"+i).put("name",id).put("active",true));
   for(int j=(i<=80?0:200);j<240;j++){
    String key=YearMonth.of(2026,1).plusMonths(j).toString();
    payments.put(new JSONObject().put("id","p"+i+"-"+j).put("playerId","p"+i).put("date",key+"-05").put("feeMonth",key)
     .put("kind","cash").put("amount",1000).put("method","Cash").put("note","Synthetic ₹ परीक्षण").put("historical",false).put("dateApprox",false));
   }
  }
  ledger.put("openingMonth","2026-01").put("inventoryStock",new JSONObject()).put("players",players).put("payments",payments);
  envelope.getJSONObject("hash").put("value",MigrationCodec.sha256(MigrationCodec.canonical(ledger)));
  envelope.getJSONObject("summary").put("players",100).put("payments",20000).put("closingMonth","2045-12").put("closingBalance",20000000);
  LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.Preview source=MigrationCodec.inspect(envelope.toString());
   assertEquals(20000000,source.closingBalance);MigrationCodec.importChecked(db,source);LedgerDao dao=db.dao();
   assertEquals(100,dao.members().size());assertEquals(20000,dao.contributions().size());
   LedgerMeta meta=dao.meta();
   assertTrue(meta.sourceLedgerJson.getBytes(StandardCharsets.UTF_8).length>2097152);
   assertEquals(source.hash,MigrationCodec.sha256(meta.sourceLedgerJson));
   assertTrue(meta.sourceLedgerJson.equals(MigrationCodec.canonical(source.ledger)));
   RC25Test.write(ctx,"twenty-window.txt","20,000 rows · "+meta.sourceLedgerJson.getBytes(StandardCharsets.UTF_8).length+" bytes · original canonical UTF-8 and SHA-256 match");
   ClubPdf289 render=new ClubPdf289();
   for(int n:new int[]{1,3,12})inspect(ctx,render.report(ctx,dao,new Period289("2045-12",n)),"twenty-"+n,7);
   inspect(ctx,render.annual(ctx,dao,new Period289("2045-12",12)),"twenty-comparison",8);
   inspect(ctx,render.snapshot26(ctx,dao,"2045-12"),"snapshot-large",1);
   long started39=android.os.SystemClock.elapsedRealtime();
   YearMonth last39=YearMonth.of(2045,12);
   Period39 p39=new Period39(dao,last39,2,last39.atEndOfMonth());
   assertEquals(1200000,p39.y.income);assertEquals(18800000,p39.y.opening);assertEquals(20000000,p39.y.closing);
   assertTrue(p39.coverage().contains("Full period"));
   inspect(ctx,render.premium39(ctx,p39,0),"large39",1);
   long rendered39=android.os.SystemClock.elapsedRealtime();
   List<Collections38.Total> roster39=Collections38.totals(dao,last39);
   assertEquals(100,roster39.size());long cash39=0;for(Collections38.Total t:roster39)cash39+=t.cash;
   assertEquals(20000000,cash39);
   RC25Test.write(ctx,"timings39.txt","100 members · 20 years · 20000 payments. Annual model, PDF and inspection "+(rendered39-started39)+" ms. Lifetime totals "+(android.os.SystemClock.elapsedRealtime()-rendered39)+" ms. ₹20000000 reconciled.");
   String export=MigrationCodec.exportVerified(db);
   assertEquals(20000000,MigrationCodec.inspect(export).closingBalance);
   BackupRecoveryV259.dryRun(ctx,export);
   assertEquals(20000,dao.contributions().size());
  }finally{db.close();}
 }
}
