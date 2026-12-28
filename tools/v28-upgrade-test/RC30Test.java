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
import java.io.*;
import java.time.*;
import java.util.*;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class RC30Test {
 @Test public void continuityAndCorrections()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   String before=canonical(db);
   LedgerDatabase copy=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
   try{
    MigrationCodec.importChecked(copy,MigrationCodec.inspect(demo()));
    LedgerDao d=copy.dao();
    Contribution row=null;
    for(Contribution c:d.contributions())if("DEMO-02".equals(c.memberId)&&"2026-12".equals(c.feeMonth))row=c;
    assertNotNull(row);assertEquals(400,row.amount);
    String raw=CashCorrectionsV256.append(d.meta().inventoryStockJson,d.contributions(),row,275,"CORRECT","Audit synthetic","rc30-event","test");
    assertEquals(1,d.updateInventoryJson(raw));
    Contribution twin=new Contribution();twin.id="pay-rc30-pair";twin.kind="cash";twin.memberId=row.memberId;twin.feeMonth=row.feeMonth;
    twin.receivedDate=row.receivedDate;twin.method="Cash";twin.amount=275;d.insertPayment(twin);
    List<Contribution> rows=d.contributions();
    Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(raw,rows);
    assertEquals(new HashSet<>(Arrays.asList(row.id,twin.id)),new Recovery27.Duplicates(rows,changes).ids);
    assertTrue(Fees2820.audit(d,row).contains("275"));
    assertTrue(Continuity30.include("!changed",true,275));assertFalse(Continuity30.include("!changed",false,275));
    assertTrue(Continuity30.include("!void",true,0));assertFalse(Continuity30.include("!void",true,275));
    List<ReportMath.Result> months=ReportMath.monthly(d,"2027-04");
    String carry=Continuity30.carry(months);
    assertTrue(carry,carry.contains("2027-03 → 2027-04")&&carry.contains("2026-12 → 2027-01")&&!carry.contains("difference"));
    assertEquals(22550,months.get(months.size()-1).opening);
    RC25Test.write(ctx,"rollover30.txt",carry+"\nCorrected net duplicate pair, audit and void filters passed.");
   }finally{copy.close();}
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    tap(a,"home:refresh30");RC25Test.drain(a);
    await(a,"home:health",v->{
     assertTrue(((TextView)v).getText().toString().contains("Private snapshots"));
     v.requestRectangleOnScreen(new android.graphics.Rect(0,0,v.getWidth(),v.getHeight()),true);
    });
    idle();screenshot(ctx,"backup30");
    for(int n=0;n<3;n++){a.recreate();await(a,"home:refresh30",v->assertTrue(v.isEnabled()));RC25Test.drain(a);}
   }
   assertEquals(before,canonical(db));
  }finally{db.close();}
 }
 @Test public void interrupt30()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   assertEquals("",Safety25.pending(ctx));assertEquals(25,db.dao().contributions().size());
   RC25Test.write(ctx,"before30.sha",MigrationCodec.sha256(canonical(db)));
   File stage=Files.createTempDirectory(ctx.getCacheDir().toPath(),"interrupted30").toFile();
   RC25Test.write(ctx,"folder30",stage.getName());
   byte[] bytes=demo().getBytes(StandardCharsets.UTF_8);
   Recovery27.publish(new File(stage,"prior.json"),bytes,stage.getUsableSpace(),(out,b)->out.write(b));
   db.beginTransaction();
   try{
    Safety25.begin(ctx,"pay-interrupted30");
    Contribution c=new Contribution();c.id="pay-interrupted30";c.kind="cash";c.memberId="DEMO-02";c.amount=99;
    c.method="Cash";c.receivedDate="2026-12-28";c.feeMonth="2026-12";db.dao().insertPayment(c);
    assertEquals(26,db.dao().contributions().size());
    Recovery27.publish(new File(stage,"next.json"),bytes,stage.getUsableSpace(),(out,b)->{
     out.write(b,0,512);out.flush();out.getFD().sync();
     try{RC25Test.write(ctx,"ready30.signal","OPEN");Thread.sleep(90000);fail("Expected process interruption");}
     catch(Exception ex){throw new IOException(ex);}
    });
   }finally{db.endTransaction();}
  }finally{db.close();}
 }
 @Test public void restart30()throws Exception{
  Context ctx=pilot();LedgerDatabase db=RC25Test.open(ctx);
  try{
   assertEquals(RC25Test.read(ctx,"before30.sha"),MigrationCodec.sha256(canonical(db)));
   assertEquals(25,db.dao().contributions().size());assertEquals("pay-interrupted30",Safety25.pending(ctx));
   String name=RC25Test.read(ctx,"folder30");assertTrue(name.startsWith("interrupted30")&&!name.contains("/"));
   File stage=new File(ctx.getCacheDir(),name);
   byte[] bytes=demo().getBytes(StandardCharsets.UTF_8);
   assertArrayEquals(bytes,Files.readAllBytes(new File(stage,"prior.json").toPath()));
   File dest=new File(stage,"next.json");assertFalse(dest.exists());
   Recovery27.publish(dest,bytes,stage.getUsableSpace(),(out,b)->out.write(b));
   assertArrayEquals(bytes,Files.readAllBytes(dest.toPath()));assertEquals(2,stage.list().length);
   assertTrue(Safety25.clear(ctx,"pay-interrupted30"));
   assertTrue(new File(dir(ctx),"ready30.signal").delete());
  }finally{db.close();}
 }
}
