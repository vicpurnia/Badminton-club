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
public class RC28Test {
 @Test public void datesAndAges()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   LedgerDao dao=db.dao();String before=canonical(db);
   Member who=null;Contribution pay=null;
   for(Member m:dao.members())if("DEMO-02".equals(m.id))who=m;
   for(Contribution c:dao.contributions())if("DEMO-02".equals(c.memberId)&&c.amount==600)pay=c;
   final Member player=who;final Contribution row=pay;assertNotNull(player);assertNotNull(row);
   YearMonth dec=YearMonth.of(2026,12);Club28.Ageing age=new Club28.Ageing(dao,"2026-12",dec);
   assertEquals(1000L,age.total);assertEquals(1,age.pending.size());
   assertArrayEquals(new long[]{1000,0,0,0,0},age.amounts);
   assertTrue(age.pending.get(0).reminder(age.club,age.end).contains("1,000"));
   Club28.Progress progress=new Club28.Progress(new Fees2820(dao.meta(),dao.contributions()),dao.members(),dec);
   assertEquals(75,progress.percent());assertEquals(3000,progress.covered);assertEquals(4000,progress.target);
   LocalDate start=dec.atDay(7),end=LocalDate.parse(row.receivedDate);
   assertFalse(end.isBefore(start));
   Club28.Statement range=new Club28.Statement(dao,player.id,start,end);
   assertEquals(2,range.items.size());assertEquals(1000,range.total);
   assertEquals(400,new Club28.Statement(dao,player.id,start,start).total);
   try{new Club28.Statement(dao,player.id,end,start.minusDays(1));fail("Reversed range");}catch(IllegalArgumentException correct){}
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.dated28(ctx,range),"receipt-custom28",1);
   inspect(ctx,pdf.compose28(ctx,dao,player,"2026-12",row,null,true,6,false,"",true,dec.atDay(20)),"receipt-rolling28",2);
   try{pdf.compose28(ctx,dao,player,"2026-11",row,null,true,6,false,"",true,end);fail("Anchor mismatch");}catch(java.io.IOException correct){}
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:progress28",v->assertTrue(v.isShown()));
    await(a,"home:progress28",v->v.requestRectangleOnScreen(new android.graphics.Rect(0,0,v.getWidth(),v.getHeight()),true));
    idle();screenshot(ctx,"collection28");
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},player,row));
    defaults(a);tap(a,"receipt:history");await(a,"receipt:today",v->assertTrue(((CheckBox)v).isChecked()));tap(a,"receipt:details");screenshot(ctx,"history28");
    button(a,android.R.id.button1);Preview2815 p=page(a,1,2);
    payloads(ctx,p);inspect(ctx,p.source.file,"receipt-today28",2);a.onActivity(act->p.dialog.dismiss());idle();
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},player,row));
    defaults(a);tap(a,"receipt:history");await(a,"receipt:today",v->assertTrue(((CheckBox)v).isChecked()));button(a,android.R.id.button2);
    a.onActivity(act->invoke(act,"memberWallet",new Class<?>[]{Member.class,long.class,long.class,long.class},player,1000L,6000L,0L));
    tap(a,"wallet:dates28");
    await(a,"range:to",v->assertTrue(v.isEnabled()));button(a,android.R.id.button2);
    tap(a,"home:age28");await(a,"dues:age28",v->assertNotNull(v));screenshot(ctx,"age28");
    tap(a,"dues:edit:DEMO-03");await(a,"reminder:message",v->{
     EditText field=(EditText)v;String value=field.getText().toString();
     assertTrue(value.contains("Demo Player 03"));assertFalse(value.contains("Demo Player 02"));
     field.setText("Edited offline reminder");assertEquals("Edited offline reminder",field.getText().toString());
    });
    screenshot(ctx,"reminder28");
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void collectionEdges()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));
   LedgerDao d=db.dao();YearMonth dec=YearMonth.of(2026,12);
   Club28.Ageing initial=new Club28.Ageing(d,"2026-12",dec);
   assertEquals(1600L,initial.total);
   Club28.Balance b=initial.pending.get(0);
   for(int i=1;i<=6;i++)b.add(dec.minusMonths(i),dec,100);
   assertArrayEquals(new long[]{1000,100,100,200,200},b.amount);
   Fees2820 f=new Fees2820(d.meta(),d.contributions());
   assertEquals(60,new Club28.Progress(f,d.members(),dec).percent());
   f.cash.get("DEMO-02").put("2026-12",1000000L);
   assertEquals(75,new Club28.Progress(f,d.members(),dec).percent());
   f.credits.computeIfAbsent("DEMO-03",k->new HashMap<>()).put("2026-12",1000L);
   assertEquals(100,new Club28.Progress(f,d.members(),dec).percent());
   Map<String,Long> u=new HashMap<>();for(int i=1;i<=3;i++)u.put(dec.minusMonths(i).toString(),9L);
   u.put(dec.toString(),200L);
   assertTrue(Club28.forecast(dec,dec,9L,u).startsWith("Low stock"));
   assertFalse(Club28.forecast(dec,dec,10L,u).startsWith("Low stock"));
   u.remove("2026-10");assertTrue(Club28.forecast(dec,dec,5L,u).startsWith("Log all"));
   assertEquals("",Club28.forecast(dec,dec,null,u));
   assertEquals("2,00,00,000",ClubPdf289.num(20000000));assertEquals("-12,34,567",ClubPdf289.num(-1234567));
   RC25Test.write(ctx,"rules28.txt","Aging 1/2/3/4–5/6+, partial fees, overpayment ceiling, waivers, incomplete usage, reorder threshold and Indian digit grouping passed.");
  }finally{db.close();}
 }
}
