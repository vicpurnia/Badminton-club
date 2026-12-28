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
public class RC37Test {
 @Test public void matrixAndYear()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(demo()));LedgerDao d=db.dao();
   YearMonth end=YearMonth.of(2026,12);
   Insights37.Grid calendar=new Insights37.Grid(d,end,false,end);
   assertEquals(22400,calendar.paid);assertEquals(1600,calendar.due);
   assertEquals("PART",calendar.rows.get(1).marks[11]);assertEquals("DUE",calendar.rows.get(2).marks[11]);
   assertEquals("PAID",calendar.rows.get(0).marks[11]);
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.heat37(ctx,calendar),"calendar37",1);
   Collection34.Plan plan=new Collection34.Plan(new Collection34.Account(d,"DEMO-02",end),1850,"UPI",end.atEndOfMonth(),true,Collection34.newId());
   assertTrue(Collection34.commit(db,plan,end.atEndOfMonth(),()->{}));
   String before=canonical(db);
   Insights37.Grid fy=new Insights37.Grid(d,end,true,end);
   assertEquals(24250,fy.paid);assertEquals(1000,fy.due);
   assertEquals("ADV",fy.rows.get(1).marks[9]);assertEquals("ADV",fy.rows.get(1).marks[10]);assertEquals("PAID",fy.rows.get(1).marks[8]);
   inspect(ctx,pdf.heat37(ctx,fy),"fiscal37",1);
   List<ReportMath.Result> rows=ReportMath.monthly(d,"2027-04");
   Map<YearMonth,Finance33.Cash> values=new HashMap<>();
   for(ReportMath.Result r:rows)values.put(YearMonth.parse(r.month),new Finance33.Cash(r.collections,r.expenses));
   String carry=Continuity30.carry(rows);assertTrue(carry,carry.contains("2027-03 → 2027-04")&&carry.contains("2026-12 → 2027-01"));
   YearMonth april=YearMonth.of(2027,4);
   Finance33.Comparison[] all={new Finance33.Comparison(values,april,1,1),new Finance33.Comparison(values,april,3,1),new Finance33.Comparison(values,april,12,1),new Finance33.Comparison(values,april,12,4)};
   assertEquals(1000,all[1].previous.income);
   inspect(ctx,pdf.comparison37(ctx,d.meta().club,all,carry),"carry37",1);
   String check=Insights37.rehearsal(ctx,MigrationCodec.exportVerified(db));assertTrue(check,check.contains("1 allocated receipts")&&check.contains("24,250"));
   RC25Test.write(ctx,"restore37.txt",check+"\n"+carry);
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void dashboardAndRehearsal()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   YearMonth now=YearMonth.of(2024,4);Map<String,Long> logs=new HashMap<>();
   for(int k=1;k<=3;k++)logs.put(now.minusMonths(k).toString(),(long)now.minusMonths(k).lengthOfMonth());
   String forecast=Insights37.stock(now.atDay(1),now,18L,10,logs);assertTrue(forecast,forecast.contains("22 individual"));
   logs.remove("2024-02");assertTrue(Insights37.stock(now.atDay(1),now,18L,10,logs).contains("No forecast"));
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:finance33");await(a,"finance:monthly37",v->{
     String t=((TextView)v).getText().toString();assertTrue(t,t.contains("3,000")&&t.contains("4,000")&&t.contains("25.0%"));
    });
    screenshot(ctx,"dashboard37");tap(a,"finance:compare37");
    Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"comparisons37",1);
    a.onActivity(act->p.dialog.dismiss());idle();
    tap(a,"home:finance33");tap(a,"finance:map37");tap(a,"map37:true");
    Preview2815 q=page(a,1,1);payloads(ctx,q);inspect(ctx,q.source.file,"map37",1);screenshot(ctx,"private37");
    a.onActivity(act->q.dialog.dismiss());idle();
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
}
