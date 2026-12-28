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
public class RC34Test {
 @Test public void allocateAndRecover()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao dao=db.dao();
   String before=canonical(db);LocalDate day=LocalDate.of(2026,12,28);YearMonth end=YearMonth.from(day);
   Collection34.Account a=new Collection34.Account(dao,"DEMO-02",end);
   assertEquals(600,a.outstanding);assertEquals(5400,a.lifetime);
   try{new Collection34.Plan(a,1850,"Cash",day,false,Collection34.newId());fail();}catch(IllegalArgumentException expected){}
   Collection34.Plan p=new Collection34.Plan(a,1850,"UPI",day,true,Collection34.newId());
   assertEquals(3,p.parts.size());assertEquals(600,p.parts.get(0).amount);assertEquals(1000,p.parts.get(1).amount);
   assertEquals(250,p.parts.get(2).amount);assertEquals(1250,p.advance);assertEquals(0,p.remaining);
   assertTrue(p.review.contains("Separate instalment"));
   try{
    db.runInTransaction((Runnable)()->{
     Collection34.commit(db,p,day,()->{});throw new IllegalStateException("test rollback");
    });fail();
   }catch(IllegalStateException expected){assertEquals("test rollback",expected.getMessage());}
   assertEquals(before,canonical(db));
   assertTrue(Collection34.commit(db,p,day,()->{}));
   assertFalse(Collection34.commit(db,p,day,()->{fail();}));
   assertEquals(26,dao.contributions().size());
   String saved=canonical(db);
   try{Collection34.commit(db,new Collection34.Plan(a,300,"Cash",day,false,Collection34.newId()),day,()->{});fail();}
   catch(IllegalArgumentException|IllegalStateException expected){}
   assertEquals(saved,canonical(db));
   assertTrue(Safety25.result(dao.contributions(),p.parts.get(0).id).contains("1,850"));
   Collection34.Account now=new Collection34.Account(dao,"DEMO-02",end);
   assertEquals(7250,now.lifetime);assertEquals(1250,now.future);
   assertTrue(new Collection34.Plan(now,1850,"Cash",day,true,Collection34.newId()).review.contains("Possible duplicate"));
   MigrationCodec.Preview exported=MigrationCodec.inspect(MigrationCodec.exportVerified(db));
   assertEquals(24250L,exported.closingBalance);
   LedgerDatabase copy=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{MigrationCodec.importChecked(copy,exported);assertEquals(saved,canonical(copy));}finally{copy.close();}
   Member person=null;for(Member m:dao.members())if(a.id.equals(m.id))person=m;
   ClubPdf289 pdf=new ClubPdf289();Contribution last=p.parts.get(2);
   for(int size:new int[]{0,3,6,12})inspect(ctx,pdf.compose28(ctx,dao,person,last.feeMonth,last,null,true,size,size>0,"",false,null),"receipt-allocation34-"+size,size>0?3:1);
   String change=CashCorrectionsV256.append(dao.meta().inventoryStockJson,dao.contributions(),last,150,"CORRECT","Synthetic correction","rc34-change","test");
   assertEquals(1,dao.updateInventoryJson(change));
   inspect(ctx,pdf.compose28(ctx,dao,person,p.parts.get(0).feeMonth,p.parts.get(0),null,true,0,false,"",false,null),"receipt-correction34",1);
   RC25Test.write(ctx,"payment34.txt","1850 total, 600 due and 1250 advance. 26 shares, 24250 closing. Retry, stale confirmation, rollback, full restore, duplicate warning, correction, 3/6/12 months checked.");
  }finally{db.close();}
 }
 static void cancelDialog(ActivityScenario<MainActivity> a,String content)throws Exception{
  await(a,content,v->assertTrue(v.getRootView().findViewById(android.R.id.button2).performClick()));
  idle();
 }
 @Test public void reviewWithoutSaving()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:dues",v->assertNotNull(v));
    a.onActivity(act->invoke(act,"selectTab",new Class<?>[]{String.class},"Members"));
    tap(a,"member:split34:DEMO-03");
    await(a,"split:history",v->{String s=((TextView)v).getText().toString();assertTrue(s,s.contains("1,000")&&s.contains("250")&&s.contains("Dec 2026"));});
    screenshot(ctx,"quick34");tap(a,"split:remind");
    await(a,"reminder:message",v->assertTrue(((EditText)v).getText().toString().contains("Dec 2026")));
    tap(a,"reminder:language");await(a,"reminder:message",v->assertTrue(((EditText)v).getText().toString().contains("Dec 2026")));
    cancelDialog(a,"reminder:message");await(a,"split:amount",v->((EditText)v).setText("1250"));
    tap(a,"split:advance");tap(a,"split:next");
    await(a,"split:review",v->{String s=((TextView)v).getText().toString();assertTrue(s,s.contains("2026-12")&&s.contains("2027-01")&&s.contains("₹500"));});
    screenshot(ctx,"plan34");cancelDialog(a,"split:review");
    await(a,"split:amount",v->assertEquals("1250",((EditText)v).getText().toString()));
    cancelDialog(a,"split:amount");
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
