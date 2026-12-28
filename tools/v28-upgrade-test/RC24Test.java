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
import java.time.YearMonth;

@RunWith(AndroidJUnit4.class)
public class RC24Test {
 @Test public void captionAndPeriodReview()throws Exception{
  Context ctx=pilot();
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   LedgerDao dao=db.dao();assertEquals("DEMO CLUB - synthetic only",dao.meta().club);
   String before=canonical(db);Member player=null;Contribution payment=null;
   for(Member m:dao.members())if("DEMO-02".equals(m.id))player=m;
   for(Contribution c:dao.contributions())if("DEMO-02".equals(c.memberId)&&c.amount==600)payment=c;
   assertNotNull(player);assertNotNull(payment);
   final Member member=player;final Contribution selected=payment;
   YearMonth dec=YearMonth.parse("2026-12");
   PeriodSummary24 p=new PeriodSummary24(dao.meta(),dao.members(),dao.contributions(),dec,dec,dec);
   assertEquals(1000L,p.dues);assertEquals(250L,p.future);assertEquals(0,p.unknown);
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:summary24",v->assertNotNull(v));
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},member,selected));
    defaults(a);tap(a,"receipt:history");tap(a,"receipt:today");tap(a,"receipt:balance");
    await(a,"receipt:note",v->((EditText)v).setText("Thank you for supporting the club."));
    await(a,"receipt:whatsapp",v->((EditText)v).setText("  Test   caption  only  "));
    button(a,android.R.id.button1);
    Preview2815 view=page(a,1,3);assertEquals("Test caption only",view.chat);
    inspect(ctx,view.source.file,"receipt-caption",3);
    for(String pkg:new String[]{"com.whatsapp","com.whatsapp.w4b",null}){
     Intent intent=Preview2815.attachment(ctx,view.source,pkg,view.chat);
     assertEquals(pkg,intent.getPackage());
     assertEquals(pkg==null?null:view.chat,intent.getStringExtra(Intent.EXTRA_TEXT));
     assertEquals(pkg==null?1:2,intent.getExtras().size());
     assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION,intent.getFlags());
     assertEquals(1,intent.getClipData().getItemCount());
    }
    screenshot(ctx,"preview-caption");a.onActivity(act->view.dialog.dismiss());idle();
    a.onActivity(act->invoke(act,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},member,selected));
    defaults(a);await(a,"receipt:whatsapp",v->assertEquals("",((EditText)v).getText().toString()));button(a,android.R.id.button2);
   }
   LedgerDatabase tmp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(tmp,MigrationCodec.inspect(MigrationCodec.exportVerified(db)));
    LedgerDao d=tmp.dao();
    String raw=CashCorrectionsV256.append(d.meta().inventoryStockJson,d.contributions(),selected,450,"CORRECT","Private audit detail","rc24-event","test");
    assertEquals(1,d.updateInventoryJson(raw));
    ClubPdf289 pdf=new ClubPdf289();
    inspect(ctx,pdf.compose24(ctx,d,member,"2026-12",selected,null,true,6,false,""),"receipt-adjusted",2);
    for(Member m:d.members())if(!member.id.equals(m.id)){
     try{pdf.compose24(ctx,d,m,"2026-12",selected,null,true,6,false,"");fail("Cross-member attachment");}
     catch(java.io.IOException expected){}
    }
    PeriodSummary24 corrected=new PeriodSummary24(d.meta(),d.members(),d.contributions(),dec,dec,dec);
    assertEquals(1150L,corrected.dues);
    for(int span:new int[]{1,3,12})inspect(ctx,pdf.report(ctx,d,new Period289("2026-12",span)),"period-"+span,1);
   }finally{tmp.close();}
   assertTrue(before.equals(canonical(db)));
  }finally{db.close();}
 }
}
