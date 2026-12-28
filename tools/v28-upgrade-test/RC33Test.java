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
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class RC33Test {
 @Test public void overviewAndReport()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   Map<YearMonth,Finance33.Cash> sample=new HashMap<>();YearMonth end=YearMonth.of(2026,12);
   for(int i=0;i<24;i++)sample.put(end.minusMonths(i),new Finance33.Cash(i<3?40:10,20));
   Finance33.Comparison q=new Finance33.Comparison(sample,end,3,1);
   assertEquals(3,q.pairs);assertEquals(60,q.current.net());assertEquals(-30,q.previous.net());
   assertEquals(12,new Finance33.Comparison(sample,end,12,1).pairs);
   sample.remove(YearMonth.of(2025,4));
   Finance33.Comparison fy=new Finance33.Comparison(sample,end,12,4);
   assertEquals(8,fy.pairs);assertTrue(fy.summary().contains("Partial"));
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:finance33");
    await(a,"finance:month0",v->assertTrue(((TextView)v).getText().toString().contains("Surplus ₹3,000")));
    await(a,"finance:month11",v->assertTrue(((TextView)v).getText().toString().contains("No ledger data")));
    await(a,"finance:compare0",v->assertTrue(((TextView)v).getText().toString().contains("2026-10")));
    screenshot(ctx,"dashboard33");tap(a,"finance:pdf");button(a,android.R.id.button1);
    Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"bulletin33",1);
    a.onActivity(act->p.dialog.dismiss());idle();
    tap(a,"home:archive33");
    await(a,"archive:report",v->assertTrue(((TextView)v).getText().toString().contains("No records were restored")));
    screenshot(ctx,"archive33");button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void compactDashboard()throws Exception{
  Context ctx=pilot();
  try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
   tap(a,"home:finance33");await(a,"finance:scroll",v->assertTrue(v.getResources().getConfiguration().fontScale>=1.99f));
   idle();await(a,"finance:scroll",v->((ScrollView)v).fullScroll(android.view.View.FOCUS_DOWN));idle();
   await(a,"finance:month11",v->assertTrue(v.getGlobalVisibleRect(new android.graphics.Rect())));
   screenshot(ctx,"compact33");button(a,android.R.id.button2);
  }
 }
 @Test public void backupAndProjection()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  File dir=Files.createTempDirectory(ctx.getCacheDir().toPath(),"synthetic33").toFile();
  try{
   LocalDate day=LocalDate.of(2024,4,1);YearMonth end=YearMonth.from(day);Map<String,Long> usage=new HashMap<>();
   for(int i=1;i<=3;i++)usage.put(end.minusMonths(i).toString(),(long)end.minusMonths(i).lengthOfMonth());
   assertTrue(Finance33.order(day,end,46L,15L,usage).contains("2024-05-02"));
   assertTrue(Finance33.order(day,end,46L,-1L,usage).contains("2024-04-16"));
   assertTrue(Finance33.order(day,end,15L,15L,usage).contains("now"));
   usage.remove("2024-02");assertTrue(Finance33.order(day,end,46L,-1L,usage).contains("No estimate"));
   String before=canonical(db);byte[] data=MigrationCodec.exportVerified(db).getBytes(StandardCharsets.UTF_8);
   StringBuilder id=new StringBuilder();byte[] digest=MessageDigest.getInstance("SHA-256").digest(data);
   for(int i=0;i<4;i++)id.append(String.format(Locale.ROOT,"%02x",digest[i]&255));
   File good=new File(dir,"Badminton_Verified_20261201_103000_000_"+id+".json");
   File bad=new File(dir,"Badminton_Verified_20261202_103000_000_"+id+".json");
   Files.write(good.toPath(),data);Files.write(bad.toPath(),Arrays.copyOf(data,data.length-2));
   String result=Archive33.review(ctx,dir,db);
   assertTrue(result,result.contains("1/2 passed")&&result.contains("Older fallback")&&result.contains("Matches the ledger"));
   assertEquals(data.length-2,bad.length());assertArrayEquals(data,Files.readAllBytes(good.toPath()));
   Files.write(good.toPath(),new byte[0]);assertTrue(Archive33.review(ctx,dir,db).contains("No successful rehearsal"));
   assertEquals(before,canonical(db));
   RC25Test.write(ctx,"rehearsal33.txt","Leap-day usage, custom and default reorder points, missing usage, damaged newest copy, older fallback, all damaged copies and unchanged ledger passed.");
  }finally{db.close();for(File f:dir.listFiles())f.delete();dir.delete();}
 }
}
