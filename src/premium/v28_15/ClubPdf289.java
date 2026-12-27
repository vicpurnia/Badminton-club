package com.vinayak.badminton.nativepreview;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.*;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.time.YearMonth;
import java.util.*;

/** New documents only. The Classic renderer and all accounting control totals stay independent. */
final class ClubPdf289 {
 static final int NAVY=0xff14243b, BLUE=0xff315dcc, INK=0xff203751,
  MUTED=0xff506581, TEAL=0xff006b60, LIGHT=0xffeef3fb, WHITE=Color.WHITE, ALERT=0xff963719;
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 Canvas c;
 void box(float x,float y,float w,float h,int color,float radius){
  pen.setColor(color);c.drawRoundRect(x,y,x+w,y+h,radius,radius,pen);
 }
 void label(String s,float x,float y,float width,float size,int color,boolean bold,boolean right){
  s=s==null?"":s.replaceAll("[\\r\\n\\t]+"," ");
  pen.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
  pen.setColor(color);pen.setTextSize(size);
  float len=pen.measureText(s);
  if(len>width){
   if(right)pen.setTextSize(size*width/len);
   else s=s.substring(0,pen.breakText(s,true,width-pen.measureText("…"),null))+"…";
  }
  pen.setTextAlign(right?Paint.Align.RIGHT:Paint.Align.LEFT);
  c.drawText(s,x,y,pen);
 }
 void left(String s,float x,float y,float w,float size,int color,boolean bold){label(s,x,y,w,size,color,bold,false);}
 void right(String s,float x,float y,float w,float size,int color){label(s,x,y,w,size,color,true,true);}
 static String num(long n){return String.format(Locale.ENGLISH,"%,d",n);}
 static File save(Context ctx,PdfDocument doc,String prefix,int count)throws Exception{
  File dir=new File(ctx.getCacheDir(),"pdfs");
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("PDF folder unavailable");
  File f=File.createTempFile(prefix,".pdf",dir);
  try{
   try(FileOutputStream out=new FileOutputStream(f)){doc.writeTo(out);out.getFD().sync();}
   try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY);
       PdfRenderer verify=new PdfRenderer(fd)){
    if(verify.getPageCount()!=count)throw new IOException("Incomplete document");
    for(int i=0;i<count;i++)try(PdfRenderer.Page page=verify.openPage(i)){
     if(page.getWidth()<=0||page.getHeight()<=0)throw new IOException("Invalid PDF page");
    }
   }
   return f;
  }catch(Exception ex){f.delete();throw ex;}
 }
 static Period289.History history(LedgerDao dao,String id,String anchor){
  return history(dao,id,anchor,6);
 }
 static Period289.History history(LedgerDao dao,String id,String anchor,int size){
  List<Contribution> entries=dao.contributions();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(dao.meta().inventoryStockJson,entries);
  Period289.History h=new Period289.History(id,anchor,size);
  for(Contribution entry:entries){
   CashCorrectionsV256.State change=changes.get(entry.id);
   h.add(entry.memberId,entry.feeMonth,entry.kind,change==null?entry.amount:change.effective);
  }
  // An exact single archived fee month can be shown. Never spread a grouped total.
  String opening=dao.meta().openingMonth;
  for(LegacyEntry old:dao.legacy()){
   String month=old.period;
   if("Dec25".equalsIgnoreCase(month))month="2025-12";
   if(month!=null&&month.matches("[0-9]{4}-(0[1-9]|1[0-2])")&&month.compareTo(opening)<0)
    h.add(old.memberId,month,old.kind,old.amount);
  }
  return h;
 }
 File attach(Context ctx,LedgerDao dao,Member member,String anchor,File receipt)throws Exception{
  return attach(ctx,dao,member,anchor,receipt,6);
 }
 File attach(Context ctx,LedgerDao dao,Member member,String anchor,File receipt,int size)throws Exception{
  LedgerMeta meta=dao.meta();
  Period289.History h=history(dao,member.id,anchor,size);
  YearMonth opening=YearMonth.parse(meta.openingMonth);
  PdfDocument doc=new PdfDocument();
  try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(receipt,ParcelFileDescriptor.MODE_READ_ONLY);
      PdfRenderer source=new PdfRenderer(fd)){
   if(source.getPageCount()!=1)throw new IOException("Expected a single original receipt page");
   try(PdfRenderer.Page original=source.openPage(0)){
    int w=original.getWidth(),height=original.getHeight();
    if(w<1||height<1||w>1600||height>1600)throw new IOException("Unexpected receipt format");
    Bitmap image=Bitmap.createBitmap(2*w,2*height,Bitmap.Config.ARGB_8888);
    try{
     image.eraseColor(WHITE);original.render(image,null,null,PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
     PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(w,height,1).create());
     try{p.getCanvas().drawBitmap(image,null,new Rect(0,0,w,height),new Paint(Paint.FILTER_BITMAP_FLAG));}finally{doc.finishPage(p);}
    }finally{image.recycle();}
   }
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,2).create());
   try{
    portrait(page);box(0,0,595,153,NAVY,0);box(0,150,595,4,BLUE,0);
    left(meta.club,38,41,378,13,WHITE,true);right("PRIVATE   /   02",555,41,116,10,WHITE);
    left(size+"-month payment history",38,87,520,28,WHITE,true);
    left(h.at(0).format(Period289.LABEL)+"  –  "+h.end.format(Period289.LABEL)+"    /    Fee months",39,121,510,14,WHITE,false);
    left("MEMBER",39,197,500,10,BLUE,true);left(member.name,39,228,515,21,NAVY,true);
    left("FEE MONTH",51,280,165,10,MUTED,true);right("PAYMENTS",345,280,105,10,MUTED);
    right("AMOUNT  /  INR",541,280,175,10,MUTED);
    boolean limited=false;
    int pitch=324/size;
    for(int i=0;i<size;i++){
     int y=294+pitch*i;box(38,y,519,pitch-3,i==size-1?0xffe1ecff:i%2==0?LIGHT:0xfff8fafc,5);
     left(h.at(i).format(Period289.LABEL),51,y+pitch/2+4,180,15,NAVY,true);
     boolean missing=h.at(i).isBefore(opening)&&h.records[i]==0;
     limited|=missing;
     right(missing?"—":""+h.records[i],345,y+pitch/2+4,105,14,MUTED);
     right(missing?"Unavailable":num(h.cash[i]),541,y+pitch/2+4,175,15,TEAL);
    }
    box(38,631,519,64,NAVY,9);left("Recorded total",53,670,205,16,WHITE,true);
    right("₹ "+num(h.total()),540,671,255,22,WHITE);
    left("Each row combines this member’s payments allocated to that fee month.",39,733,520,11,INK,false);
    left("Amounts reflect corrections. Voids and donated packs are excluded.",39,754,520,11,INK,false);
    left(limited?"Unavailable months precede monthly records. Grouped entries are not split.":"Zero means no net cash recorded. It does not establish an outstanding fee.",39,775,520,11,INK,false);
    left("For reference only. This summary does not record another payment.",39,809,520,11,BLUE,true);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Receipt_with_history_",2);
  }finally{doc.close();}
 }

 // Android PDF units are points. A 30 pt inset gives at least 10.58 mm on all sides.
 void canvas(PdfDocument.Page page,int w,int h){
  c=page.getCanvas();float k=Math.min((w-60f)/w,(h-60f)/h);
  c.translate((w-w*k)/2f,(h-h*k)/2f);c.scale(k,k);
 }
 void portrait(PdfDocument.Page page){canvas(page,595,842);}
 void landscape(PdfDocument.Page page){canvas(page,842,595);}
 File standardReceipt(Context ctx,Member person,Contribution payment,LedgerMeta meta,boolean copy)throws Exception{
  if(!person.id.equals(payment.memberId)||!"cash".equals(payment.kind)||payment.amount<=0)
   throw new IOException("Select a recorded payment for this member");
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
   try{
    portrait(page);box(0,0,595,172,NAVY,0);box(0,168,595,4,BLUE,0);
    left(meta.club,32,41,376,13,WHITE,true);right(copy?"REISSUED":"RECEIVED",560,41,136,11,WHITE);
    left("Payment receipt",31,98,535,32,WHITE,true);
    left("Membership contribution   /   "+YearMonth.parse(payment.feeMonth).format(Period289.LABEL),33,138,525,16,WHITE,false);
    box(0,195,595,130,0xffe4f5f1,9);
    left("AMOUNT RECEIVED",28,231,500,12,TEAL,true);
    right("₹ "+num(payment.amount),563,296,530,44,TEAL);
    String date=payment.approximate||payment.receivedDate==null||payment.receivedDate.trim().isEmpty()?"Exact date unavailable":payment.receivedDate;
    String method=payment.method==null||payment.method.trim().isEmpty()?"Not recorded":payment.method;
    String[] keys={"MEMBER","PAYMENT DATE","PAYMENT METHOD","ENTRY REFERENCE"};
    String[] vals={person.name,date,method,payment.id};
    for(int j=0;j<4;j++){
     int y=372+89*j;left(keys[j],25,y,535,11,BLUE,true);
     if(j==3)right(vals[j],566,y+31,540,14,INK);else left(vals[j],25,y+34,540,20,NAVY,true);
     box(25,y+53,540,1,LIGHT,0);
    }
    box(0,738,595,104,LIGHT,8);
    left(copy?"Copy of the recorded payment":"Payment recorded",23,776,550,15,INK,true);
    left("Sharing this document does not create another payment.",23,806,545,13,MUTED,false);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Member_receipt_",1);
  }finally{doc.close();}
 }
 static int statusInk(String status){
  switch(status){case "Paid":case "Settled":return TEAL;case "Partial":return 0xff985000;
   case "Unpaid":return ALERT;case "Unconfigured":return BLUE;default:return MUTED;}
 }
 File statement(Context ctx,Accounts2815.Statement a)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(p);box(0,0,842,87,NAVY,0);
    left(a.club,22,25,460,11,WHITE,true);left(a.name,22,61,480,22,WHITE,true);
    right("PRIVATE   /   MEMBER STATEMENT",820,26,300,10,WHITE);
    right(a.title,820,59,310,15,WHITE);
    left("Through "+a.through.format(Period289.LABEL)+"   /   allocated fee months",20,112,500,12,BLUE,true);
    right("INR   /   PACKS SHOWN SEPARATELY",822,112,310,10,MUTED);
    box(17,128,808,25,BLUE,3);
    left("MONTH",28,145,100,10,WHITE,true);left("STATUS",159,145,129,10,WHITE,true);
    String[] heads={"CASH","CONCESSION","DUE","DONATED PACKS"};
    int[] edge={414,552,678,812};for(int k=0;k<4;k++)right(heads[k],edge[k],145,117,10,WHITE);
    int i=0;
    for(Accounts2815.Line row:a.lines){
     int y=155+25*i++;if(i%2==1)box(17,y,808,25,LIGHT,2);
     left(row.month.format(Period289.LABEL),28,y+17,125,12,INK,true);
     left(row.status,159,y+17,130,12,statusInk(row.status),true);
     boolean skip="Later".equals(row.status)||"No data".equals(row.status);
     right(skip?"—":num(row.paid),414,y+17,117,12,TEAL);
     right(row.assessed?num(row.waived):"—",552,y+17,117,12,INK);
     right(row.assessed?num(row.due):"—",678,y+17,117,12,row.due>0?ALERT:INK);
     right(skip?"—":num(row.packs),812,y+17,117,12,INK);
    }
    box(17,465,808,39,NAVY,6);left("TOTAL THROUGH "+a.through,29,490,247,11,WHITE,true);
    long[] totals={a.cash,a.waived,a.dues,a.donated};for(int k=0;k<4;k++)right(num(totals[k]),edge[k],490,117,14,WHITE);
    left("Outstanding amounts include assessed months only. Unconfigured months through the selection: "+a.unknown+".",19,536,805,12,MUTED,false);
    left("Cash reflects corrections. Pack donations are noncash. Later months and unavailable monthly records are excluded.",19,565,804,12,MUTED,false);
   }finally{doc.finishPage(p);}
   return save(ctx,doc,"Private_statement_",1);
  }finally{doc.close();}
 }
 void card(int x,String name,long amount,int color){
  box(x,86,190,59,LIGHT,7);left(name,x+12,104,166,9,MUTED,true);
  right("₹ "+num(amount),x+177,132,164,19,color);
 }
 File report(Context ctx,LedgerDao dao,Period289 period)throws Exception{
  LedgerMeta meta=dao.meta();
  List<Member> members=dao.members();
  List<ReportMath.Result> rows=new ArrayList<>();
  long income=0,spending=0,used=0,packCount=0,memberTotal=0;
  int flags=0;
  for(ReportMath.Result r:ReportMath.monthly(dao,period.last.toString()))if(period.includes(r.month)){
   rows.add(r);income=Math.addExact(income,r.collections);spending=Math.addExact(spending,r.expenses);
   if(r.difference!=0)flags++;
  }
  if(rows.isEmpty())throw new IllegalArgumentException("Select a month with monthly ledger records.");
  String start=rows.get(0).month,end=rows.get(rows.size()-1).month;
  Map<String,long[]> totals=new HashMap<>();
  for(Member m:members)totals.put(m.id,new long[2]);
  List<Contribution> entries=dao.contributions();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,entries);
  for(Contribution entry:entries)if(period.includes(entry.feeMonth)&&entry.feeMonth.compareTo(start)>=0&&entry.feeMonth.compareTo(end)<=0){
   long[] pair=totals.get(entry.memberId);
   if(pair==null)throw new IOException("Unknown member in report");
   if("cash".equals(entry.kind)){
    CashCorrectionsV256.State change=changes.get(entry.id);
    long amount=change==null?entry.amount:change.effective;
    pair[0]=Math.addExact(pair[0],amount);memberTotal=Math.addExact(memberTotal,amount);
   }else if("packs".equals(entry.kind)){
    pair[1]=Math.addExact(pair[1],entry.amount);packCount=Math.addExact(packCount,entry.amount);
   }
  }
  Map<String,Long> usage=new HashMap<>();
  for(StockUsage u:dao.stockUsages())if(u.month.compareTo(start)>=0&&u.month.compareTo(end)<=0){
   usage.merge(u.month,(long)u.shuttles,Math::addExact);used=Math.addExact(used,u.shuttles);
  }
  long shuttleCost=0,bought=0,other=0;
  for(Expense e:dao.expenses())if(e.month.compareTo(start)>=0&&e.month.compareTo(end)<=0){
   if(e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
    shuttleCost=Math.addExact(shuttleCost,e.amount);bought=Math.addExact(bought,e.quantity);
   }else other=Math.addExact(other,e.amount);
  }
  if(Math.addExact(shuttleCost,other)!=spending)throw new IOException("Expense breakdown does not reconcile");
  int pages=Math.max(1,(members.size()+15)/16);
  PdfDocument doc=new PdfDocument();
  try{
   for(int index=0;index<pages;index++){
    PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,index+1).create());
    try{
     landscape(page);box(0,0,842,70,NAVY,0);box(0,68,842,3,BLUE,0);
     left(meta.club,26,23,460,11,WHITE,true);left(period.title,25,53,466,23,WHITE,true);
     right("CONTRIBUTIONS   /   INR     •     "+(index+1)+" OF "+pages,815,24,304,10,WHITE);
     right(YearMonth.parse(start).format(Period289.LABEL)+"  –  "+YearMonth.parse(end).format(Period289.LABEL),815,51,300,15,WHITE);
     long close=rows.get(rows.size()-1).closing;
     card(25,"OPENING",rows.get(0).opening,NAVY);card(225,"COLLECTIONS",income,TEAL);
     card(425,"EXPENDITURE",spending,ALERT);card(625,"CLOSING",close,close<0?ALERT:BLUE);
     box(25,160,358,24,BLUE,5);left("MEMBER",34,176,171,9,WHITE,true);
     right("DONATED PK",280,176,80,9,WHITE);right("CASH",372,176,85,9,WHITE);
     for(int i=0;i<16&&index*16+i<members.size();i++){
      Member m=members.get(index*16+i);long[] pair=totals.get(m.id);
      int y=187+20*i;if(i%2==0)box(25,y,358,20,LIGHT,2);
      left(m.name,34,y+14,181,10,INK,false);
      right(pair[1]==0?"—":num(pair[1]),280,y+14,60,10,MUTED);right(num(pair[0]),372,y+14,83,11,INK);
     }
     box(25,511,358,25,NAVY,4);left("ALL MEMBERS",34,528,170,10,WHITE,true);
     right(num(packCount),280,528,65,11,WHITE);right(num(memberTotal),372,528,87,11,WHITE);
     box(401,160,414,24,NAVY,5);left("PERIOD",410,176,65,9,WHITE,true);
     int[] cols={553,638,728,806};String[] heads={"IN","OUT","CLOSING","USED"};
     for(int k=0;k<4;k++)right(heads[k],cols[k],176,72,9,WHITE);
     int i=0;
     for(ReportMath.Result r:rows){
      int y=187+19*i;if(i++%2==0)box(401,y,414,19,LIGHT,2);
      left(r.month+(r.difference!=0?" *":""),411,y+13,63,10,INK,true);
      right(num(r.collections),553,y+13,74,10,TEAL);right(num(r.expenses),638,y+13,79,10,INK);
      right(num(r.closing),728,y+13,84,10,r.closing<0?ALERT:INK);
      right(usage.containsKey(r.month)?num(usage.get(r.month)):"—",806,y+13,70,10,MUTED);
     }
     if(rows.size()<=3){
      box(401,273,414,138,LIGHT,7);
      left("COLLECTIONS  /  EXPENDITURE",412,292,370,10,NAVY,true);
      long limit=1;
      for(ReportMath.Result r:rows)limit=Math.max(limit,Math.max(r.collections,r.expenses));
      int bar=0;
      for(ReportMath.Result r:rows){
       int y=305+31*bar++;
       left(r.month,412,y+13,66,10,INK,true);
       box(483,y,(float)(310d*r.collections/limit),7,TEAL,2);
       box(483,y+10,(float)(310d*r.expenses/limit),7,ALERT,2);
      }
      if(rows.size()==1)left("Net movement   ₹ "+num(Math.subtractExact(income,spending)),413,373,374,15,NAVY,true);
     }
     box(401,423,414,113,0xffe8f5f2,7);left("SHUTTLES  /  EXPENSES",413,442,370,10,TEAL,true);
     String[] keys={"Shuttle purchases  ·  "+num(bought)+" packs","Other expenditure","Donated packs  ·  noncash","Shuttles used  ·  logged months"};
     String[] values={"₹ "+num(shuttleCost),"₹ "+num(other),num(packCount),usage.isEmpty()?"No log":num(used)};
     for(int j=0;j<4;j++){
      left(keys[j],413,463+19*j,232,11,INK,false);right(values[j],803,463+19*j,150,11,TEAL);
     }
     boolean gap=flags>0||income!=memberTotal;
     left(gap?"* Review flagged periods. Collections less member cash = ₹ "+num(Math.subtractExact(income,memberTotal))+". Original ledger totals retained.":
       "Member cash reconciles with the recorded collections for this period.",26,558,785,10,gap?ALERT:TEAL,true);
     left("Fee-month basis  •  Cash reflects corrections  •  Donated packs excluded from cash  •  Usage shown in individual shuttles  •  — means no log or donation",26,578,788,9,MUTED,false);
    }finally{doc.finishPage(page);}
   }
   return save(ctx,doc,"Club_"+end+"_",pages);
  }finally{doc.close();}
 }
}
