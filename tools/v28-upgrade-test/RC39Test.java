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
import java.util.*;
import java.io.*;
import java.nio.file.Files;

@RunWith(AndroidJUnit4.class)
public class RC39Test {
 @Test public void periodArchive()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  File dir=Files.createTempDirectory(ctx.getCacheDir().toPath(),"probe39").toFile();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao dao=db.dao();
   Expense e=new Expense();e.id="expense39";e.category="Shuttle pack";e.month="2026-12";e.date="2026-12-12";e.quantity=5;e.amount=5250;e.note="Synthetic";dao.insertExpense(e);
   StockUsage u=new StockUsage();u.id="use39";u.month=e.month;u.date=e.date;u.shuttles=7;u.note="Synthetic";dao.insertStock(Collections.singletonList(u));
   String before=canonical(db);ClubPdf289 pdf=new ClubPdf289();
   YearMonth end=YearMonth.of(2026,12);LocalDate now=LocalDate.of(2026,12,28);
   long[] incomes={2400,10400,22400,22400};
   for(int k=0;k<4;k++){
    Period39 p=new Period39(dao,end,k,now);
    assertEquals(incomes[k],p.y.income);assertEquals(5250,p.y.spent);assertEquals(17150,p.y.closing);
    assertEquals(22400-incomes[k],p.y.opening);assertEquals(7,p.used);assertEquals(1,p.logged);
    assertTrue(p.y.cost(20).contains("262.50"));assertTrue(p.coverage().contains("Partial"));
    File src=pdf.premium39(ctx,p,20);Reports39.Entry entry=Reports39.store(dir,p,src);
    assertEquals(entry.file,Reports39.store(dir,p,src).file);
    assertTrue(entry.matches("2026-12 "+Period39.NAMES[k]));assertFalse(entry.matches("2026-10"));
    File temp=entry.preview(ctx);assertArrayEquals(Files.readAllBytes(src.toPath()),Files.readAllBytes(temp.toPath()));
    inspect(ctx,temp,"period39-"+k,1);src.delete();
   }
   assertEquals(4,Reports39.list(dir).size());
   Reports39.Entry bad=Reports39.list(dir).get(0);byte[] data=Files.readAllBytes(bad.file.toPath());data[77]^=1;Files.write(bad.file.toPath(),data);
   try{bad.preview(ctx);fail("changed archive");}catch(IOException good){}
   assertEquals(before,canonical(db));assertTrue(Period39.verifyTimeline(dao,"2026-12",17150).contains("6 monthly"));
   try{Period39.verifyTimeline(dao,"2026-12",17151);fail();}catch(IllegalStateException expected){}
   Map<String,Long> logs=new HashMap<>();for(int k=1;k<=3;k++)logs.put(end.minusMonths(k).toString(),(long)end.minusMonths(k).lengthOfMonth());
   assertTrue(Period39.runway(now,end,18L,logs).contains("2027-01-15"));
   logs.remove("2026-10");assertTrue(Period39.runway(now,end,18L,logs).contains("needs"));
   RC25Test.write(ctx,"period39.txt","Four aggregate reports. Archive copies match, date/type search, deduplication and damage refusal passed. Missing logs suppress forecast. 18 full days to 2027-01-15. Wrong closing rejected.");
  }finally{db.close();for(File f:dir.listFiles())f.delete();dir.delete();}
 }
 @Test public void historyAndRecovery()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);String recovery=Insights37.rehearsal(ctx,MigrationCodec.exportVerified(db));
   assertTrue(recovery,recovery.contains("monthly balances reconciled")&&recovery.contains("23,250"));
   RC25Test.write(ctx,"recovery39.txt",recovery);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:period39");tap(a,"premium39:1");
    await(a,"premium39:summary",v->assertTrue(((TextView)v).getText().toString().contains("11,000")));
    await(a,"premium39:days",v->((EditText)v).setText("20"));screenshot(ctx,"options39");tap(a,"premium39:action2");
    await(a,"archive39:query",v->((EditText)v).setText("quarter 2026-12"));idle();
    screenshot(ctx,"archive39");tap(a,"archive39:1");
    Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"saved39",1);
    screenshot(ctx,"saved39");a.onActivity(act->p.dialog.dismiss());idle();
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void compactNight()throws Exception{
  Context ctx=pilot();SharedPreferences prefs=ctx.getSharedPreferences("club_ui",Context.MODE_PRIVATE);
  boolean old=prefs.getBoolean("dark",false);
  try{
   assertTrue(prefs.edit().putBoolean("dark",true).commit());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:period39");tap(a,"premium39:0");
    await(a,"premium39:days",v->assertEquals("Days",((EditText)v).getHint().toString()));idle();
    await(a,"premium39:limit",v->{
     TextView label=(TextView)v;
     assertTrue(label.getText().toString().startsWith("Playing days · 1–"+LocalDate.now().getDayOfMonth()+"\n"));
     assertTrue(label.getLineCount()>=2);
     for(int line=0;line<label.getLineCount();line++)assertEquals(0,label.getLayout().getEllipsisCount(line));
    });
    await(a,"premium39:action0",v->{
     assertTrue(v.getResources().getConfiguration().fontScale>=1.99f);
     v.requestRectangleOnScreen(new android.graphics.Rect(0,0,v.getWidth(),v.getHeight()),true);
    });idle();
    await(a,"premium39:action0",v->assertTrue(v.getGlobalVisibleRect(new android.graphics.Rect())));
    screenshot(ctx,"night39");tap(a,"premium39:action0");Preview2815 p=page(a,1,1);assertTrue(p.dark);payloads(ctx,p);
    a.onActivity(act->p.dialog.dismiss());idle();
   }
  }finally{prefs.edit().putBoolean("dark",old).commit();}
 }
}
