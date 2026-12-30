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
import java.time.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RunWith(AndroidJUnit4.class)
public class RC45Test {
 static ByteArrayInputStream stream(String value){return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));}
 @Test public void externalAndReports()throws Exception{
  Context ctx=pilot();
  LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  File dir=Files.createTempDirectory(ctx.getCacheDir().toPath(),"compare45").toFile();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(RC40SeedTest.imported()));
   LedgerDao dao=db.dao();String before=canonical(db),saved=MigrationCodec.exportVerified(db),other=demo();
   File external=new File(dir,"outside.json");Files.write(external.toPath(),saved.getBytes(StandardCharsets.UTF_8));
   Backup41.Result same=Backup41.verify(ctx,db,()->new FileInputStream(external));
   assertTrue(same.detail,same.exact&&same.detail.contains("monthly balances reconciled"));
   assertFalse(Backup41.verify(ctx,db,()->stream(other)).exact);
   int[] tries={0};
   try{Backup41.verify(ctx,db,()->stream(tries[0]++==0?saved:other));fail("changed file");}catch(IOException ok){}
   try{Backup41.verify(ctx,db,()->stream(saved.substring(0,saved.length()/2)));fail("partial file");}catch(Exception ok){}
   assertArrayEquals(saved.getBytes(StandardCharsets.UTF_8),Files.readAllBytes(external.toPath()));
   assertEquals(0,Backup41.level("Recent · exact private match","Recent external save","Exact ledger match"));
   assertEquals(1,Backup41.level("Recent · exact private match","No external folder","No folder selected"));
   assertEquals(2,Backup41.level("Recent · exact private match","Recent external save","Different ledgers"));
   assertEquals(before,canonical(db));
   YearMonth end=YearMonth.of(2026,12);LocalDate day=LocalDate.of(2026,12,28);
   Member43 member=new Member43(dao,"DEMO-01",end);
   assertEquals(12000,member.total);assertEquals(0,member.due);assertEquals(6,member.rows.size());
   assertEquals(2000,new Member43(dao,"DEMO-01",end.minusMonths(1)).ahead);
   assertTrue(Member43.greeting("Demo Player 01","pay-sample40-5",false).contains("Demo Player 01"));
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.member43(ctx,member),"member43",1);
   assertTrue(Outlook42.boundary(dao,end).contains("12,750"));
   Map<String,Long> logs=new HashMap<>();
   for(int j=1;j<=3;j++)logs.put(end.minusMonths(j).toString(),30L);
   assertTrue(Outlook42.supply(day,end,30L,-1,logs).contains("Low stock"));
   logs.remove("2026-10");assertFalse(Outlook42.supply(day,end,30L,-1,logs).contains("est. empty"));
   assertEquals(before,canonical(db));
   for(int j=0;j<6;j++){
    Expense e=new Expense();e.id="exp45-"+j;e.month=end.minusMonths(j).toString();e.date=e.month+"-12";
    e.category="Shuttle pack";e.note="Synthetic";e.quantity=1;e.amount=1000+j*100;dao.insertExpense(e);
   }
   String snapshot=canonical(db);
   for(int k=0;k<4;k++){
    Period39 p=new Period39(dao,end,k,day);
    assertEquals(k==0?1:k==1?3:0,p.trend.pairs);
    assertEquals(5250,p.y.closing);assertTrue(p.trend.cost(p.y.shuttle).contains("per pack"));
    if(k==1){
     assertEquals(3300,p.trend.nowSpent);assertEquals(4200,p.trend.priorSpent);
     assertTrue(Outlook42.plan(p.y.timeline,end,day,4).contains("1,200")||Outlook42.plan(p.y.timeline,end,day,4).contains("1200.00"));
    }
    File f=pdf.premium44(ctx,p,0,true);
    Reports39.Entry stored=Reports39.store(dir,p,f,true);
    assertTrue(stored.matches("trends 2026-12"));assertFalse(stored.matches("summary"));
    inspect(ctx,stored.preview(ctx),"trends44-"+k,2);f.delete();
   }
   assertEquals(4,Reports39.list(dir).size());assertEquals(snapshot,canonical(db));
   RC25Test.write(ctx,"rc45-recovery.txt",same.detail+"\nDifferent, truncated and changed backup cases passed. Source and ledger preserved.");
  }finally{db.close();for(File f:dir.listFiles())f.delete();dir.delete();}
 }
 @Test public void screens()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:summary42",v->assertNotNull(v));
    tap(a,"home:plan42");await(a,"plan42:details",v->assertNotNull(v));screenshot(ctx,"outlook42");button(a,android.R.id.button2);
    tap(a,"home:readiness");await(a,"backup41:select",v->assertTrue(v.isEnabled()));screenshot(ctx,"backups41");button(a,android.R.id.button2);
    tap(a,"home:period39");tap(a,"premium39:1");
    await(a,"report:graph44",v->assertFalse(((CheckBox)v).isChecked()));
    tap(a,"report:graph44");tap(a,"premium39:action0");
    Preview2815 p=page(a,1,2);payloads(ctx,p);inspect(ctx,p.source.file,"options44",2);
    a.onActivity(act->p.dialog.dismiss());idle();
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
