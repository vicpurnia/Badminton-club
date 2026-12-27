package com.vinayak.badminton.nativepreview;

import android.content.*;
import android.widget.*;
import android.view.View;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static com.vinayak.badminton.nativepreview.V2820Test.*;
import static com.vinayak.badminton.nativepreview.RC22Test.*;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class RC23Test {
 @Test public void compactNightAndBackupReview()throws Exception{
  Context ctx=pilot();
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  SharedPreferences prefs=ctx.getSharedPreferences("club_ui",Context.MODE_PRIVATE);
  boolean old=prefs.getBoolean("dark",false);
  try{
   assertEquals("DEMO CLUB - synthetic only",db.dao().meta().club);
   assertEquals(25,db.dao().contributions().size());String before=canonical(db);
   Member player=null;Contribution row=null;
   for(Member m:db.dao().members())if("DEMO-02".equals(m.id))player=m;
   for(Contribution c:db.dao().contributions())if("DEMO-02".equals(c.memberId)&&c.amount==600)row=c;
   assertNotNull(player);assertNotNull(row);final Member chosen=player;final Contribution payment=row;
   assertTrue(prefs.edit().putBoolean("dark",true).commit());
   try(ActivityScenario<MainActivity> a=ActivityScenario.launch(new Intent(ctx,MainActivity.class))){
    await(a,"home:quick",v->assertEquals(LinearLayout.VERTICAL,((LinearLayout)v).getOrientation()));
    AtomicReference<MainActivity> ref=new AtomicReference<>();
    a.onActivity(activity->{
     assertTrue(activity.dark2820());ref.set(activity);
     assertTrue(activity.getResources().getConfiguration().fontScale>=1.99f);
     assertTrue(activity.getResources().getConfiguration().screenWidthDp<=320);
    });
    Method m=MainActivity.class.getDeclaredMethod("recovery23",String.class);m.setAccessible(true);
    String current=MigrationCodec.exportVerified(db);
    assertTrue(((String)m.invoke(ref.get(),current)).startsWith("Matches current ledger"));
    LedgerDatabase tmp=Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
    try{
     MigrationCodec.importChecked(tmp,MigrationCodec.inspect(demo()));
     String earlier=MigrationCodec.exportVerified(tmp);
     assertTrue(((String)m.invoke(ref.get(),earlier)).startsWith("Different from current ledger"));
    }finally{tmp.close();}
    tap(a,"home:safety");await(a,"safety:list",v->assertNotNull(v));
    for(int i=1;i<=6;i++)await(a,"safety:"+i,v->assertTrue(v.isEnabled()));
    screenshot(ctx,"checklist-compact");button(a,android.R.id.button2);
    a.onActivity(activity->invoke(activity,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},chosen,payment));
    defaults(a);tap(a,"receipt:history");
    await(a,"receipt:months",v->{
     RadioGroup group=(RadioGroup)v;assertEquals(LinearLayout.VERTICAL,group.getOrientation());assertEquals(3,group.getChildCount());
     assertEquals(Integer.valueOf(6),group.findViewById(group.getCheckedRadioButtonId()).getTag());
     group.requestRectangleOnScreen(new android.graphics.Rect(0,0,group.getWidth(),group.getHeight()),true);
    });
    idle();
    for(String tag:new String[]{"receipt:preview","receipt:cancel"})await(a,tag,v->{
     android.graphics.Rect shown=new android.graphics.Rect();
     assertTrue(v.getGlobalVisibleRect(shown));
     assertEquals(v.getHeight(),shown.height());assertEquals(v.getWidth(),shown.width());
     assertTrue(v.isEnabled());assertTrue(v.isClickable());assertTrue(v.getHeight()>0);
     assertEquals(0,((Button)v).getLayout().getEllipsisCount(0));
    });
    screenshot(ctx,"months-compact");tap(a,"receipt:cancel");
    a.onActivity(activity->invoke(activity,"shareRecordedReceipt",new Class<?>[]{Member.class,Contribution.class},chosen,payment));
    defaults(a);tap(a,"receipt:history");tap(a,"receipt:preview");
    Preview2815 preview=page(a,1,2);
    a.onActivity(activity->{
     assertTrue(preview.dark);assertTrue(preview.image.getHeight()>0);
     assertTrue(preview.whats.isShown());assertTrue(preview.send.isShown());
     assertTrue(preview.whats.getTop()>=preview.send.getBottom());
    });
    tap(a,"preview:next");page(a,2,2);screenshot(ctx,"preview-compact");
    a.onActivity(activity->preview.dialog.dismiss());
   }
   assertTrue(before.equals(canonical(db)));
  }finally{prefs.edit().putBoolean("dark",old).commit();db.close();}
 }
}
