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
public class RC40Test {
 static Member player(LedgerDao dao){
  for(Member m:dao.members())if("DEMO-01".equals(m.id))return m;
  throw new AssertionError();
 }
 static Contribution selected(LedgerDao dao){
  for(Contribution c:dao.contributions())if("pay-sample40-5".equals(c.id))return c;
  throw new AssertionError();
 }
 @Test public void importedMonths()throws Exception{
  Context ctx=pilot();LedgerDatabase db=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(RC40SeedTest.imported()));LedgerDao dao=db.dao();
   String before=canonical(db);
   LocalDate day=LocalDate.of(2026,12,28);YearMonth month=YearMonth.from(day);
   Member m=player(dao);Contribution c=selected(dao);
   assertEquals(2,Receipt40.undated(dao,m.id,month));assertEquals(13,Receipt40.undated(dao,"DEMO-02",month));
   Fees2820 fees=new Fees2820(dao.meta(),dao.contributions());
   for(int n:new int[]{3,6,12})for(boolean dates:new boolean[]{true,false}){
    Receipt36 r=new Receipt36(dao,m,c,n,dates,day);
    Receipt40 g=new Receipt40(r,n,dates,day,fees,m.id);
    assertEquals(n,g.labels.length);assertEquals(2000,r.net);assertEquals(dates?2000:Math.min(n,6)*2000,r.total);
    if(n==6){
     for(int i=0;i<n;i++){
      assertEquals(dates&&i<5?0:2000,g.cash[i]);
      assertEquals(dates?(i<5?"No dated cash":"Received"):"Paid",g.states[i]);
     }
     assertEquals(dates?"29 Jun – 28 Jul":"Jul 2026",g.labels[0]);
     assertEquals(dates?"29 Nov – 28 Dec":"Dec 2026",g.labels[5]);
    }
   }
   ClubPdf289 pdf=new ClubPdf289();
   inspect(ctx,pdf.compact36(ctx,dao,m,c,true,6,false,false,day,true),"receipt-fees40",1);
   inspect(ctx,pdf.compact36(ctx,dao,m,c,true,6,true,false,day),"receipt-exact40",1);
   inspect(ctx,pdf.compact36(ctx,dao,m,c,false,0,false,false,day),"receipt-only40",1);
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void upgradePilot46()throws Exception{
  Context ctx=pilot();assertTrue(ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0).getLongVersionCode()>33064);
  LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=RC25Test.read(ctx,"rc45.sha");assertEquals(before,MigrationCodec.sha256(canonical(db)));
   Member m=player(db.dao());Contribution c=selected(db.dao());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:progress28",v->assertNotNull(v));
    for(boolean reissue:new boolean[]{true,false}){
     a.onActivity(act->invoke(act,"receiptOptions",new Class<?>[]{Member.class,String.class,Contribution.class,LegacyEntry.class,boolean.class},m,c.feeMonth,c,null,reissue));
     defaults(a);await(a,"receipt:thanks40",v->assertFalse(((CheckBox)v).isChecked()));
     tap(a,"receipt:history");await(a,"receipt:today",v->assertFalse(((CheckBox)v).isChecked()));
     tap(a,"receipt:today");tap(a,"receipt:history");tap(a,"receipt:history");
     await(a,"receipt:today",v->assertFalse(((CheckBox)v).isChecked()));
     if(reissue)tap(a,"receipt:thanks40");
     screenshot(ctx,"choice40-"+reissue);tap(a,"receipt:compact36");
     Preview2815 p=page(a,1,1);payloads(ctx,p);inspect(ctx,p.source.file,"receipt-ui40-"+reissue,1);
     screenshot(ctx,"preview40-"+reissue);a.onActivity(act->p.dialog.dismiss());idle();
    }
   }
   assertEquals(before,MigrationCodec.sha256(canonical(db)));RC25Test.write(ctx,"rc46.sha",before);
  }finally{db.close();}
 }
}
