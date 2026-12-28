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
public class RC31Test {
 @Test public void yearAndShuttles()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));
   LedgerDao dao=db.dao();YearMonth dec=YearMonth.of(2026,12);
   Expense e=new Expense();e.id="packs31";e.category="Shuttle pack";e.month="2026-12";e.date="2026-12-14";e.quantity=2;e.amount=1800;e.note="Synthetic";
   dao.insertExpense(e);
   Expense f=new Expense();f.id="packs31b";f.category="Shuttle pack";f.month="2026-11";f.date="2026-11-12";f.quantity=1;f.amount=1200;f.note="Synthetic";
   dao.insertExpense(f);
   Expense other=new Expense();other.id="other31";other.category="Court";other.month=e.month;other.date=e.date;other.quantity=1;other.amount=250;other.note="Synthetic";
   dao.insertExpense(other);
   StockUsage u=new StockUsage();u.id="use31";u.month=e.month;u.date=e.date;u.shuttles=7;u.note="Synthetic";dao.insertStock(Collections.singletonList(u));
   Contribution gift=new Contribution();gift.id="gift31";gift.memberId="DEMO-02";gift.feeMonth=e.month;gift.kind="packs";gift.method="Donated pack";gift.receivedDate=e.date;gift.amount=2;dao.insertPayment(gift);
   Contribution jan=new Contribution();jan.id="pay-31jan";jan.memberId="DEMO-02";jan.feeMonth="2027-01";jan.kind="cash";jan.method="Cash";jan.receivedDate=e.date;jan.amount=1250;dao.insertPayment(jan);
   Year31 y=Year31.member(dao,"DEMO-02",dec,false,dec);
   assertEquals(5400,y.paid);assertEquals(600,y.due);assertEquals(2,y.gift);
   assertEquals("No data",y.cells[0].status);assertEquals("Partial",y.cells[11].status);
   Year31 fiscal=Year31.member(dao,"DEMO-02",dec,true,dec);
   assertEquals(6650,fiscal.paid);assertEquals(600,fiscal.due);assertEquals("Advance",fiscal.cells[9].status);
   assertEquals("Later",fiscal.cells[10].status);
   Year31 stock=Year31.stock(dao,dec);assertEquals(1,stock.logged);
   assertEquals(2,stock.gift);assertEquals(3000,stock.spent);assertEquals(3,stock.bought);assertEquals(7,stock.used);
   assertEquals("1000.00",Year31.mean(stock.spent,stock.bought));assertEquals("—",Year31.mean(0,0));
   assertFalse(stock.cells[10].logged);assertTrue(stock.cells[11].logged);
   List<ReportMath.Result> periods=ReportMath.monthly(dao,"2027-01");
   ReportMath.Result a=periods.get(periods.size()-2),b=periods.get(periods.size()-1);
   assertEquals(19150,a.closing);assertEquals(a.closing,b.opening);assertEquals(1250,b.collections);assertEquals(20400,b.closing);
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.year31(ctx,y),"calendar31",1);
   inspect(ctx,pdf.year31(ctx,fiscal),"financial31",1);
   inspect(ctx,pdf.year31(ctx,stock),"stock31",1);
   inspect(ctx,pdf.report(ctx,dao,new Period289("2027-01",1)),"january31",1);
   RC25Test.write(ctx,"year31.txt","December closing 19150 = January opening. January +1250 = 20400. Calendar 5400, financial 6650. Three purchased packs, two donated, seven shuttles used. One usage month.");
  }finally{db.close();}
 }
 @Test public void whatsappAndDrafts()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);Member person=null;Contribution paid=null;
   for(Member m:db.dao().members())if("DEMO-02".equals(m.id))person=m;
   for(Contribution c:db.dao().contributions())if("DEMO-02".equals(c.memberId)&&c.amount==600)paid=c;
   final Member p=person;final Contribution c=paid;assertNotNull(p);assertNotNull(c);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:age28",v->assertTrue(v.isEnabled()));
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},p,c));
    defaults(a);tap(a,"receipt:wa31");Preview2815 normal=page(a,1,1);payloads(ctx,normal);
    assertEquals("",normal.chat);a.onActivity(act->normal.dialog.dismiss());idle();
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},p,c));
    defaults(a);tap(a,"receipt:history");await(a,"receipt:today",v->assertTrue(((CheckBox)v).isChecked()));tap(a,"receipt:wa31");
    Preview2815 history=page(a,1,2);payloads(ctx,history);tap(a,"preview:next");page(a,2,2);
    inspect(ctx,history.source.file,"receipt-wa31",2);screenshot(ctx,"wa31");a.onActivity(act->history.dialog.dismiss());idle();
    tap(a,"home:age28");tap(a,"dues:edit:DEMO-03");tap(a,"reminder:short");
    await(a,"reminder:message",v->{String msg=((EditText)v).getText().toString();assertTrue(msg.contains("Demo Player 03")&&msg.contains("1,000"));assertFalse(msg.contains("Demo Player 02"));});
    screenshot(ctx,"brief31");button(a,android.R.id.button2);button(a,android.R.id.button2);
    a.onActivity(act->invoke(act,"showReceiptLibrary",new Class<?>[]{}));
    tap(a,"library:wa31:"+c.id);Preview2815 quick=page(a,1,1);payloads(ctx,quick);assertEquals("",quick.chat);
    a.onActivity(act->quick.dialog.dismiss());idle();
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
