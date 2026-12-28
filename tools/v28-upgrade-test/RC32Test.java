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
public class RC32Test{
 @Test public void suggestionsAndFilters()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   LedgerDatabase temp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(temp,MigrationCodec.inspect(demo()));
    YearMonth dec=YearMonth.of(2026,12);Fees2820 fees=new Fees2820(temp.dao().meta(),temp.dao().contributions());
    Fees32.Suggestion a=new Fees32.Suggestion(fees,"DEMO-02",dec);
    assertEquals("2026-12",a.month);assertEquals(600,a.due);assertTrue(a.valid(fees,dec));
    assertNull(new Fees32.Suggestion(fees,"DEMO-01",dec).month);
    fees.credits.computeIfAbsent("DEMO-02",k->new HashMap<>()).put("2026-12",600L);
    assertFalse(a.valid(fees,dec));assertNull(fees.oldest("DEMO-02",dec));
    assertTrue(Fees32.change(4000,3000).contains("25.0%"));assertFalse(Fees32.change(0,200).contains("%"));
   }finally{temp.close();}
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:compare32",v->assertTrue(((TextView)v).getText().toString().contains("25.0%")));
    a.onActivity(act->invoke(act,"selectTab",new Class<?>[]{String.class},"Members"));
    tap(a,"member-filter:Advance");RC25Test.drain(a);
    await(a,"member-name:DEMO-03",v->{assertNotNull(v);assertNull(v.getRootView().findViewWithTag("member-name:DEMO-02"));});
    screenshot(ctx,"advance32");tap(a,"member-filter:Pending");RC25Test.drain(a);
    tap(a,"member:collect32:DEMO-03");
    await(a,"rc:month",v->assertEquals("2026-12",((EditText)v).getText().toString()));
    await(a,"rc:amount",v->assertEquals("1000",((EditText)v).getText().toString()));screenshot(ctx,"dues32");
    await(a,"payment:who32",v->((AutoCompleteTextView)v).setText("Demo Player 02",false));
    await(a,"rc:amount",v->assertEquals("",((EditText)v).getText().toString()));
    tap(a,"payment:close32");
    tap(a,"member:remind32:DEMO-03");tap(a,"reminder:language");
    await(a,"reminder:message",v->{
     String msg=((EditText)v).getText().toString();assertTrue(msg.contains("दिसंबर 2026")&&msg.contains("1,000")&&msg.contains("Demo Player 03"));assertFalse(msg.contains("Player 02"));
    });
    screenshot(ctx,"hindi32");tap(a,"reminder:short");tap(a,"reminder:language");
    await(a,"reminder:message",v->assertTrue(((EditText)v).getText().toString().contains("Hello Demo Player 03")));
    button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
   RC25Test.write(ctx,"fees32.txt","Advance, pending, oldest unpaid and partial amounts, stale waiver rejection, automatic reset on member change, English and Hindi drafts, 25% change and no writes passed.");
  }finally{db.close();}
 }
 @Test public void historyAndBalance()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);Member member=null;Contribution selected=null;
   for(Member m:db.dao().members())if("DEMO-02".equals(m.id))member=m;
   for(Contribution r:db.dao().contributions())if("DEMO-02".equals(r.memberId)&&r.amount==600)selected=r;
   final Member person=member;final Contribution row=selected;
   assertNotNull(person);assertNotNull(row);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:progress28",v->assertNotNull(v));
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},person,row));
    defaults(a);tap(a,"receipt:history");tap(a,"receipt:today");tap(a,"receipt:both32");Preview2815 p=page(a,1,3);payloads(ctx,p);inspect(ctx,p.source.file,"receipt-both32",3);
    tap(a,"preview:next");page(a,2,3);tap(a,"preview:next");page(a,3,3);screenshot(ctx,"balance32");a.onActivity(act->p.dialog.dismiss());idle();
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},person,row));
    defaults(a);button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
