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
@RunWith(AndroidJUnit4.class)
public class RC26Test {
 @Test public void reviewDetailsAndReports()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   LedgerDao dao=db.dao();String before=canonical(db);Member who=null;Contribution cash=null;
   for(Member m:dao.members())if("DEMO-02".equals(m.id))who=m;
   for(Contribution r:dao.contributions())if("DEMO-02".equals(r.memberId)&&r.amount==600)cash=r;
   final Member player=who;final Contribution payment=cash;
   assertNotNull(player);assertNotNull(payment);
   for(String q:new String[]{"player 02","=600","27/12/2026","2026-12-27","#"+payment.id,"player 600"})
    assertTrue(q,ReceiptSearch26.match(q,player.name,payment.feeMonth,600,payment.id,"2026-12-27","Cash",600));
   assertFalse(ReceiptSearch26.match("=600",player.name,payment.feeMonth,450,payment.id,"","Cash",600));
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:summary24",v->assertNotNull(v));
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},player,payment));
    defaults(a);tap(a,"receipt:quick6");Preview2815 view=page(a,1,3);
    inspect(ctx,view.source.file,"receipt-dates",3);payloads(ctx,view);
    tap(a,"preview:next");page(a,2,3);tap(a,"preview:next");page(a,3,3);screenshot(ctx,"dated-history");
    a.onActivity(act->view.dialog.dismiss());idle();
   }
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.snapshot26(ctx,dao,"2026-12"),"snapshot",1);
   inspect(ctx,pdf.balances26(ctx,dao,"2026-12"),"balances",1);
   LedgerDatabase tmp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(tmp,MigrationCodec.inspect(MigrationCodec.exportVerified(db)));
    LedgerDao d=tmp.dao();
    String raw=CashCorrectionsV256.append(d.meta().inventoryStockJson,d.contributions(),payment,450,"CORRECT","Do not disclose","rc26-event","test");
    assertEquals(1,d.updateInventoryJson(raw));
    inspect(ctx,pdf.compose26(ctx,d,player,"2026-12",payment,null,true,6,true,"",true),"receipt-dates-adjusted",4);
    inspect(ctx,pdf.balances26(ctx,d,"2026-12"),"balances-adjusted",1);
   }finally{tmp.close();}
   assertTrue(before.equals(canonical(db)));
  }finally{db.close();}
 }
}
