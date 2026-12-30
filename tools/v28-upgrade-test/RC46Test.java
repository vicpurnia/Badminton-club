package com.vinayak.badminton.nativepreview;

import android.content.*;
import android.widget.*;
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
public class RC46Test {
 static String amount(long x){return (x<0?"−":"")+"₹"+Club28.indian(x).replace("-","");}
 @Test public void midnightAndEmerald()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  SharedPreferences prefs=ctx.getSharedPreferences("club_ui",Context.MODE_PRIVATE);
  boolean old=prefs.getBoolean("dark",false);
  try{
   assertEquals("29.0-pilot.46",ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0).versionName);
   LedgerDao dao=db.dao();String before=canonical(db);
   List<ReportMath.Result> months=ReportMath.monthly(dao,YearMonth.now().toString());
   ReportMath.Result r=months.get(months.size()-1);
   Fees2820.Month assessment=new Fees2820.Month(new Fees2820(dao.meta(),dao.contributions()),dao.members(),r.month);
   for(boolean dark:new boolean[]{false,true}){
    assertTrue(prefs.edit().putBoolean("dark",dark).commit());
    try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
     await(a,"home:backup46",v->assertTrue(v.isClickable()));
     a.onActivity(act->assertEquals(dark,act.dark2820()));
     await(a,"brand:title",v->assertEquals("Badminton Pilot",((TextView)v).getText().toString()));
     await(a,"balance46:amount",v->assertEquals(amount(r.closing),((TextView)v).getText().toString()));
     await(a,"home:in46",v->assertEquals(amount(r.collections),((TextView)v).getText().toString()));
     await(a,"home:out46",v->assertEquals(amount(r.expenses),((TextView)v).getText().toString()));
     await(a,"home:Unpaid",v->assertTrue(((TextView)v).getText().toString().startsWith(assessment.unpaid+" ")));
     await(a,"home:Partial",v->assertTrue(((TextView)v).getText().toString().startsWith(assessment.partial+" ")));
     screenshot(ctx,dark?"court46-night":"court46-day");
     if(dark){
      tap(a,"home:backup46");await(a,"backup41:select",v->assertTrue(v.isEnabled()));
      screenshot(ctx,"court46-readiness");button(a,android.R.id.button2);
      tap(a,"nav:Members");await(a,"member-name:DEMO-01",v->assertNotNull(v));screenshot(ctx,"court46-members");
     }else{
      tap(a,"home:latest46");defaults(a);screenshot(ctx,"court46-private");
      tap(a,"receipt:compact36");Preview2815 preview=page(a,1,1);
      payloads(ctx,preview);inspect(ctx,preview.source.file,"receipt-default46",1);
      a.onActivity(act->preview.dialog.dismiss());idle();
      tap(a,"nav:Collect");idle();screenshot(ctx,"court46-collect");
      a.onActivity(act->invoke(act,"openPayment",new Class<?>[]{String.class},(Object)null));
      await(a,"rc:amount",v->assertTrue(v instanceof EditText));screenshot(ctx,"court46-entry");
     }
    }
    assertEquals(before,canonical(db));
   }
   RC25Test.write(ctx,"rc46-display.txt","Pilot only. Both themes, displayed balances, fee filters, read-only checks, receipt defaults and ledger preservation passed.");
  }finally{prefs.edit().putBoolean("dark",old).commit();db.close();}
 }
}
