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
public class RC36Test {
 @Test public void compactHistory()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao dao=db.dao();
   LocalDate day=LocalDate.of(2026,12,28);Member player=null,other=null;
   for(Member m:dao.members())if("DEMO-02".equals(m.id))player=m;else other=m;
   assertNotNull(player);assertNotNull(other);
   Collection34.Account a=new Collection34.Account(dao,player.id,YearMonth.from(day));
   Collection34.Plan plan=new Collection34.Plan(a,1850,"UPI",day,true,Collection34.newId());
   assertTrue(Collection34.commit(db,plan,day,()->{}));
   Contribution first=plan.parts.get(0),last=plan.parts.get(2);
   Receipt36 exact=new Receipt36(dao,player,first,6,true,day);
   assertEquals(7250,exact.total);assertEquals(2250L,(long)exact.history.get(YearMonth.from(day)));
   assertEquals(1850,exact.net);assertEquals(exact.reference,Receipt36.code(last.id));
   assertEquals(5250,new Receipt36(dao,player,last,6,false,day).total);
   assertTrue(Receipt36.duplicate(dao,player.id,1850,day.toString()).contains(exact.reference));
   assertTrue(Receipt36.duplicate(dao,other.id,1850,day.toString()).isEmpty());
   try{new Receipt36(dao,other,first,6,true,day);fail();}catch(IllegalArgumentException ok){}
   ClubPdf289 pdf=new ClubPdf289();String before=canonical(db);
   inspect(ctx,pdf.compact36(ctx,dao,player,first,false,6,true,true,day),"receipt-exact36",1);
   inspect(ctx,pdf.compact36(ctx,dao,player,last,true,6,false,true,day),"receipt-fees36",1);
   inspect(ctx,pdf.compact36(ctx,dao,player,first,true,0,false,false,day),"receipt-only36",1);
   assertEquals(before,canonical(db));
   String changed=CashCorrectionsV256.append(dao.meta().inventoryStockJson,dao.contributions(),last,150,"CORRECT","Private reason","new36","test");
   assertEquals(1,dao.updateInventoryJson(changed));
   assertTrue(Receipt36.duplicate(dao,player.id,1850,day.toString()).isEmpty());
   assertTrue(Receipt36.duplicate(dao,player.id,1750,day.toString()).contains(exact.reference));
   inspect(ctx,pdf.compact36(ctx,dao,player,last,true,6,true,true,day),"receipt-revised36",1);
   Collection34.Account second=new Collection34.Account(dao,other.id,YearMonth.from(day));
   long value=0;int i=0;for(long fee:second.open.values()){value+=fee;if(++i==12)break;}
   Collection34.Plan many=new Collection34.Plan(second,value,"Cash",day,true,Collection34.newId());
   assertEquals(12,many.parts.size());assertTrue(Collection34.commit(db,many,day,()->{}));
   inspect(ctx,pdf.compact36(ctx,dao,other,many.parts.get(11),true,12,true,true,day),"receipt-twelve36",1);
  }finally{db.close();}
 }
 @Test public void consentAndReissue()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);Member member=null;Contribution selected=null;
   for(Member m:db.dao().members())if("DEMO-02".equals(m.id))member=m;
   for(Contribution r:db.dao().contributions())if("DEMO-02".equals(r.memberId)&&r.amount==600)selected=r;
   final Member person=member;final Contribution row=selected;
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:progress28",v->assertNotNull(v));
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},person,row));
    defaults(a);tap(a,"receipt:history");await(a,"receipt:today",v->assertTrue(((CheckBox)v).isChecked()));
    tap(a,"receipt:today");tap(a,"receipt:history");tap(a,"receipt:history");
    await(a,"receipt:today",v->assertTrue(((CheckBox)v).isChecked()));tap(a,"receipt:balance");
    screenshot(ctx,"consent36");tap(a,"receipt:compact36");
    Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"receipt-ui36",1);
    screenshot(ctx,"share36");a.onActivity(act->p.dialog.dismiss());idle();
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},person,row));
    defaults(a);button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
