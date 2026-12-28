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
public class RC40SeedTest {
 static String imported()throws Exception{
  org.json.JSONObject envelope=new org.json.JSONObject(demo()),ledger=envelope.getJSONObject("ledger");
  org.json.JSONArray payments=new org.json.JSONArray();
  ledger.getJSONObject("inventoryStock").getJSONArray("vinayakFeePoliciesV26").getJSONObject(0).put("rate",2000);
  for(int i=0;i<=6;i++){
   String key=YearMonth.of(2026,7).plusMonths(Math.min(i,5)).toString();
   payments.put(new org.json.JSONObject().put("id","pay-sample40-"+i).put("playerId",i==6?"DEMO-02":"DEMO-01")
    .put("date",key+(i<5?"-01":"-14")).put("feeMonth",key).put("kind","cash").put("amount",i==6?750:2000)
    .put("method",i<5?"Historical":"Cash").put("note","Synthetic").put("historical",i<5).put("dateApprox",i<5));
  }
  ledger.put("payments",payments);
  envelope.getJSONObject("hash").put("value",MigrationCodec.sha256(MigrationCodec.canonical(ledger)));
  envelope.getJSONObject("summary").put("payments",7).put("closingBalance",12750);
  return envelope.toString();
 }
 @Test public void seedPilot39()throws Exception{
  Context ctx=pilot();
  assertEquals(33060,ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0).getLongVersionCode());
  assertFalse(ctx.getDatabasePath("badminton_room_v18.db").exists());
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   MigrationCodec.importChecked(db,MigrationCodec.inspect(imported()));
   RC25Test.write(ctx,"rc39.sha",MigrationCodec.sha256(canonical(db)));
  }finally{db.close();}
 }
}
