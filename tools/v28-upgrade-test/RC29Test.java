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

@RunWith(AndroidJUnit4.class)
public class RC29Test {
 @Test public void monthlyReviewAndCapacity()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);LedgerDao dao=db.dao();
   YearMonth dec=YearMonth.of(2026,12);
   Review29.Month a=new Review29.Month(dao,"2026-12",dec);
   assertEquals(1000,a.outstanding);assertEquals(1,a.pending.size());
   assertTrue(a.pending.get(0).contains("Demo Player 03"));
   assertEquals(0,a.possible);assertEquals(0,a.result.difference);
   assertFalse(a.usageLogged);assertTrue(a.flags.isEmpty());
   Review29.Month next=new Review29.Month(dao,"2027-01",dec);
   assertFalse(next.eligible);assertTrue(next.pending.isEmpty());
   assertTrue(Review29.warning(17999,17999,17999).isEmpty());
   assertTrue(Review29.warning(18000,0,0).contains("18,000"));
   assertTrue(Review29.warning(0,19999,0).contains("1 remaining"));
   assertTrue(Review29.warning(0,0,20000).contains("0 remaining"));
   Review29.room(19999);
   try{Review29.room(20000);fail("Capacity guard");}catch(IllegalStateException expected){}
   long t=android.os.SystemClock.elapsedRealtime();
   try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(scenario,"home:progress28",v->assertTrue(v.isShown()));
    long ready=android.os.SystemClock.elapsedRealtime()-t;
    tap(scenario,"home:check29");await(scenario,"check:body",v->assertTrue(v.isShown()));
    screenshot(ctx,"month29");button(scenario,android.R.id.button2);
    tap(scenario,"home:readiness");await(scenario,"readiness:hold",v->assertTrue(v.isShown()));
    screenshot(ctx,"hold29");button(scenario,android.R.id.button2);
    RC25Test.write(ctx,"review29.txt","Checklist, missing fee, future exclusion and per-table 90% warnings passed. Activity to dashboard "+ready+" ms in this emulator run.");
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void indexedLookup()throws Exception{
  Context ctx=pilot();int n=20000;
  String[] words={"court-12","28/12/2026"};
  String query=String.join(" ",words);
  Review29.Search[] fields=new Review29.Search[n];
  String[] names=new String[n],refs=new String[n];
  for(int i=0;i<n;i++){
   String who=names[i]="Court-"+(i%100);String ref=refs[i]="pay-"+i;
   fields[i]=new Review29.Search(who,"2026-11",450,ref,"2026-12-28","Cash",600);
  }
  // "12" also appears in every December date. Retain that broad-query case separately.
  for(int i=0;i<n;i++)assertTrue(fields[i].matches("court 12 28/12/2026",new String[]{"court","12","28/12/2026"},false));
  long a=System.nanoTime();int original=0,fast=0;
  for(int i=0;i<n;i++)if(ReceiptSearch26.match(query,names[i],"2026-11",450,refs[i],"2026-12-28","Cash",600))original++;
  long b=System.nanoTime();
  for(Review29.Search s:fields)if(s.matches(query,words,false))fast++;
  long c=System.nanoTime();
  assertEquals(200,original);assertEquals(original,fast);
  for(String q:new String[]{"court-75","2026-11","28/12/2026","2026-12-28","=450","=600","#pay-8575","#","cash","600","missing",""}){
   String[] tokens=q.split("\\s+");
   for(int i=0;i<300;i++){
    boolean expected=ReceiptSearch26.match(q,names[i],"2026-11",450,refs[i],"2026-12-28","Cash",600);
    assertEquals(expected,fields[i].matches(q,tokens,false));
   }
  }
  assertTrue(fields[0].matches("!",words,true));assertFalse(fields[0].matches("!",words,false));
  RC25Test.write(ctx,"search29.txt","20,000 cached entries · 200 matches · single emulator scan in microseconds. Old "+(b-a)/1000+" · indexed "+(c-b)/1000+". Excludes index creation and UI. 3,600 cross-checks passed.");
 }
}
