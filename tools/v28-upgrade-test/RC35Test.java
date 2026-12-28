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

import org.json.*;
@RunWith(AndroidJUnit4.class)
public class RC35Test {
 @Test public void annualAndRoster()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao dao=db.dao();
   Expense e=new Expense();e.id="expense35";e.category="Shuttle pack";e.month="2026-12";e.date="2026-12-12";e.quantity=5;e.amount=5250;e.note="Synthetic";dao.insertExpense(e);
   YearMonth dec=YearMonth.of(2026,12);LocalDate today=LocalDate.of(2026,12,28);
   String snapshot=canonical(db);Year35 y=new Year35(dao,dec,false,today);
   assertEquals(6,y.lines.size());assertEquals(22400,y.income);assertEquals(5250,y.spent);assertEquals(17150,y.net);
   assertEquals(-2850,y.lines.get(5).net);assertEquals(24000,y.target);assertEquals(22400,y.covered);
   assertTrue(y.cost(20).contains("262.50"));assertEquals(0,y.days(""));assertEquals(20,y.days("20"));
   for(String s:new String[]{"0","-1","1.5","999","184","a"})try{y.days(s);fail(s);}catch(IllegalArgumentException expected){}
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.performance35(ctx,y,20),"annual35",1);
   Year35 fy=new Year35(dao,YearMonth.of(2027,3),true,LocalDate.of(2027,3,31));
   assertEquals(9,fy.lines.size());assertEquals(17150,fy.closing);assertEquals(36000,fy.target);
   assertEquals(3,new Year35(dao,fy.last,false,LocalDate.of(2027,3,31)).lines.size());
   inspect(ctx,pdf.performance35(ctx,fy,0),"fiscal35",1);
   Year35.Roster r=new Year35.Roster(dao,"2026-12");assertEquals(3,r.people.size());assertEquals(2400,r.total);
   inspect(ctx,pdf.contributors35(ctx,r),"names35",1);
   assertEquals(snapshot,canonical(db));
  }finally{db.close();}
  JSONObject envelope=new JSONObject(demo()),ledger=envelope.getJSONObject("ledger");
  JSONArray players=new JSONArray(),payments=new JSONArray();
  for(int i=1;i<=100;i++){
   String id=String.format(Locale.ROOT,"Court %03d",i);
   players.put(new JSONObject().put("id","p"+i).put("name",id).put("active",true));
   for(int j=0;j<12;j++){
    String key=YearMonth.of(2026,1).plusMonths(j).toString();
    payments.put(new JSONObject().put("id","p"+i+"-"+j).put("playerId","p"+i).put("date",key+"-05").put("feeMonth",key)
     .put("kind","cash").put("amount",1000).put("method","Cash").put("note","Synthetic").put("historical",false).put("dateApprox",false));
   }
  }
  ledger.put("openingMonth","2026-01").put("inventoryStock",new JSONObject()).put("players",players).put("payments",payments);
  envelope.getJSONObject("hash").put("value",MigrationCodec.sha256(MigrationCodec.canonical(ledger)));
  envelope.getJSONObject("summary").put("players",100).put("payments",1200).put("closingMonth","2026-12").put("closingBalance",1200000);
  LedgerDatabase temp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(temp,MigrationCodec.inspect(envelope.toString()));
   Year35.Roster roster=new Year35.Roster(temp.dao(),"2026-12");assertEquals(100,roster.people.size());
   ClubPdf289 pdf=new ClubPdf289();inspect(ctx,pdf.contributors35(ctx,roster),"hundred35",1);
   Year35 year=new Year35(temp.dao(),YearMonth.of(2026,12),false,LocalDate.of(2026,12,31));
   assertEquals(12,year.lines.size());assertEquals(1200000,year.income);
   inspect(ctx,pdf.performance35(ctx,year,0),"full35",1);
   Insights37.Grid hundred=new Insights37.Grid(temp.dao(),YearMonth.of(2026,12),false,YearMonth.of(2026,12));
   assertEquals(1200000,hundred.paid);assertEquals(100,hundred.rows.size());
   inspect(ctx,pdf.heat37(ctx,hundred),"hundred37",7);
   RC25Test.write(ctx,"finance35.txt","1200 payments, all 100 contributors on one page. Target 24000 / covered 22400. 5250 in purchases, 20 playing days, 262.50 per day. Calendar and financial year verified.");
  }finally{temp.close();}
 }
 @Test public void budgetAndBackup()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   String ok="Recent · exact private match";
   assertTrue(Year35.health("Refresh needed","").contains("overdue"));
   assertTrue(Year35.health(ok,"Refresh needed").contains("External backup overdue"));
   assertTrue(Year35.health("Different from current ledger","").contains("Check private"));
   assertTrue(Year35.health(ok,"Recent external save").contains("current"));
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:year35");
    await(a,"year:target35",v->{String value=((TextView)v).getText().toString();assertTrue(value,value.contains("24,000")&&value.contains("23,000")&&value.contains("1,000"));});
    await(a,"year:days35",v->((EditText)v).setText("20"));screenshot(ctx,"annual35");
    tap(a,"year:basis35");await(a,"year:days35",v->assertEquals("",((EditText)v).getText().toString()));
    tap(a,"year:pdf35");Preview2815 y=page(a,1,1);payloads(ctx,y);a.onActivity(act->y.dialog.dismiss());idle();
    tap(a,"home:finance33");tap(a,"finance:pdf");
    await(a,"bulletin:names35",v->assertFalse(((CheckBox)v).isChecked()));tap(a,"bulletin:names35");
    screenshot(ctx,"privacy35");button(a,android.R.id.button1);
    Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"private35",1);a.onActivity(act->p.dialog.dismiss());idle();
    tap(a,"home:finance33");tap(a,"finance:pdf");
    await(a,"bulletin:names35",v->assertFalse(((CheckBox)v).isChecked()));button(a,android.R.id.button2);
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
