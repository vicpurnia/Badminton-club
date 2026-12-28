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
public class RC38Test {
 static Collections38.Total second(LedgerDao d,YearMonth at){
  for(Collections38.Total t:Collections38.totals(d,at))if("DEMO-02".equals(t.member.id))return t;
  throw new AssertionError();
 }
 @Test public void assignedAdvance()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao dao=db.dao();
   LocalDate day=LocalDate.of(2026,12,28);YearMonth now=YearMonth.from(day);String who="DEMO-02";
   Collections38.Total start=second(dao,now);assertEquals(5400,start.cash);assertEquals(600,start.due);
   Fees2820 fees=new Fees2820(dao.meta(),dao.contributions());
   assertEquals("PART",Collections38.status(fees,who,now,now,false,400));
   assertEquals("DUE",Collections38.status(fees,"DEMO-03",now,now,false,0));
   ClubPdf289 pdf=new ClubPdf289();Contribution old=null;
   for(Contribution c:dao.contributions())if(c.memberId.equals(who)&&c.feeMonth.equals(now.toString()))old=c;
   inspect(ctx,pdf.compact36(ctx,dao,start.member,old,true,6,false,true,day),"receipt-part38",1);
   String prior=Collections38.match(dao,who,1850,day.toString());
   Collection34.Plan plan=new Collection34.Plan(new Collection34.Account(dao,who,now),1850,"UPI",day,true,Collection34.newId());
   assertTrue(Collection34.commit(db,plan,day,()->{}));String saved=canonical(db);
   assertFalse(Collection34.commit(db,plan,day,()->fail()));
   assertNotEquals(prior,Collections38.match(dao,who,1850,day.toString()));
   Collection34.Plan dup=new Collection34.Plan(new Collection34.Account(dao,who,now),1850,"Cash",day,true,Collection34.newId());
   assertTrue(dup.review.contains("Possible duplicate"));
   for(int i=0;i<3;i++){
    YearMonth m=now.plusMonths(i);Collections38.Total t=second(dao,m);
    assertEquals(7250,t.cash);assertEquals(i==2?750:0,t.due);assertEquals(i==0?1250:i==1?250:0,t.advance);
    Collection34.Account a=new Collection34.Account(dao,who,m);assertEquals(t.due,a.outstanding);assertEquals(t.advance,a.future);
   }
   assertEquals(saved,canonical(db));RC25Test.write(ctx,"advance38.txt","Dec / Jan / Feb · ₹7250 lifetime. ₹1250 / 250 / 0 ahead. ₹0 / 0 / 750 outstanding. No extra payment recorded.");
  }finally{db.close();}
 }
 @Test public void directoryAndThanks()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);Member person=second(db.dao(),YearMonth.of(2026,12)).member;
   Contribution r=null;for(Contribution c:db.dao().contributions())if(c.memberId.equals(person.id)&&c.amount==600)r=c;
   final Contribution selected=r;assertNotNull(selected);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:collect38");await(a,"picker:find38",v->((EditText)v).setText("DEMO-02"));idle();
    await(a,"picker:rows38",v->{ListView l=(ListView)v;assertEquals(1,l.getCount());assertEquals(6000,((Collections38.Total)l.getItemAtPosition(0)).cash);});
    screenshot(ctx,"directory38");
    await(a,"picker38:DEMO-02",v->{assertTrue(((TextView)v).getText().toString().contains("6,000"));ListView l=(ListView)v.getParent();l.performItemClick(v,0,0);});
    RC34Test.cancelDialog(a,"split:amount");
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},person,selected));defaults(a);
    tap(a,"receipt:en38");await(a,"receipt:whatsapp",v->assertEquals(Collections38.thanks(selected.id,false),((EditText)v).getText().toString()));
    tap(a,"receipt:hi38");tap(a,"receipt:history");tap(a,"receipt:compact36");
    Preview2815 p=page(a,1,1);assertEquals(Collections38.thanks(selected.id,true),p.chat);
    for(String pkg:new String[]{"com.whatsapp","com.whatsapp.w4b"}){
     Intent send=Preview2815.attachment(ctx,p.source,pkg,p.chat);assertEquals(p.chat,send.getStringExtra(Intent.EXTRA_TEXT));
    }
    screenshot(ctx,"thanks38");a.onActivity(act->p.dialog.dismiss());idle();
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
