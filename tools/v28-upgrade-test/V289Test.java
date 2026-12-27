package com.vinayak.badminton.nativepreview;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class V289Test {
 private static String ledger(LedgerDatabase db)throws Exception{
  return MigrationCodec.canonical(MigrationCodec.inspect(MigrationCodec.exportVerified(db)).ledger);
 }
 private static void verify(Context ctx,File file,int count,String name)throws Exception{
  try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY);
      PdfRenderer pdf=new PdfRenderer(fd)){
   assertEquals(count,pdf.getPageCount());
   try(PdfRenderer.Page page=pdf.openPage(count-1)){
    assertEquals(count==1?842:595,page.getWidth());assertEquals(count==1?595:842,page.getHeight());
    Bitmap img=Bitmap.createBitmap(page.getWidth(),page.getHeight(),Bitmap.Config.ARGB_8888);
    img.eraseColor(Color.WHITE);page.render(img,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
    assertTrue(Color.blue(img.getPixel(6,6))<180);
    File dir=new File(ctx.getExternalFilesDir(null),"photo-ui-evidence");dir.mkdirs();
    try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(img.compress(Bitmap.CompressFormat.PNG,100,out));}
    img.recycle();
   }
  }
 }
 @Test public void reportsHistoryAndPhotoRecovery()throws Exception{
  Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  LedgerDatabase db=Room.databaseBuilder(ctx,LedgerDatabase.class,"badminton_room_v18.db").build();
  try{
   LedgerDao dao=db.dao();
   assertTrue(dao.meta().club.startsWith("CI Synthetic Badminton Club"));
   String before=ledger(db);assertEquals(15,dao.members().size());
   String id="ci-upgrade-synthetic-member-20261114",month="2026-08";
   Member player=null;Contribution payment=null;
   for(Member m:dao.members())if(id.equals(m.id))player=m;
   for(Contribution p:dao.contributions())if(id.equals(p.memberId)&&month.equals(p.feeMonth)&&"cash".equals(p.kind))payment=p;
   assertNotNull(player);assertNotNull(payment);
   assertEquals(1379L,ClubPdf289.history(dao,id,month).cash[5]);
   assertEquals(489L,ClubPdf289.history(dao,id,"2026-01").cash[4]);
   assertEquals(0L,ClubPdf289.history(dao,id,"2026-06").total());
   for(int n:new int[]{1,3,12}){
    String selected=n==1?month:n==3?"2026-09":"2026-12";
    File pdf=new ClubPdf289().report(ctx,dao,new Period289(selected,n));verify(ctx,pdf,1,"v289-period-"+n);pdf.delete();
   }
   File receipt=HistoricalReceiptsV253.payment(ctx,player,payment,dao.meta());
   byte[] original=java.nio.file.Files.readAllBytes(receipt.toPath());
   File combined=new ClubPdf289().attach(ctx,dao,player,month,receipt);
   verify(ctx,combined,2,"v289-six-month");assertArrayEquals(original,java.nio.file.Files.readAllBytes(receipt.toPath()));
   receipt.delete();combined.delete();
   File target=PremiumV28MemberPhotos.file(ctx,id);assertFalse(target.exists());
   try{
    Bitmap image=Bitmap.createBitmap(384,384,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLUE);
    try(FileOutputStream out=new FileOutputStream(target)){assertTrue(image.compress(Bitmap.CompressFormat.JPEG,88,out));}
    image.recycle();
    byte[] expected=PortraitVault289.portrait(target);
    char[] password=UUID.randomUUID().toString().toCharArray();
    byte[] backup=PortraitVault289.pack(ctx,dao,password);
    assertTrue(PortraitVault289.review(ctx,dao,new ByteArrayInputStream(backup),password).same>=1);
    byte[] altered=backup.clone();altered[altered.length-1]^=1;
    try{PortraitVault289.review(ctx,dao,new ByteArrayInputStream(altered),password);fail("Tamper accepted");}catch(IOException expectedFailure){}
    assertTrue(target.delete());
    PortraitVault289.Review r=PortraitVault289.review(ctx,dao,new ByteArrayInputStream(backup),password);
    assertEquals(1,r.missing.size());assertFalse(target.exists());
    assertEquals(1,r.restore(ctx));assertEquals(0,r.restore(ctx));
    assertArrayEquals(expected,PortraitVault289.portrait(target));
   }finally{target.delete();}
   assertEquals(before,ledger(db));
  }finally{db.close();}
 }
}
