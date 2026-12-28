 File year31(Context ctx,Year31 y)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);
    boolean member=y.name!=null;
    box(0,0,842,84,NAVY,0);box(0,81,842,3,TEAL,0);
    left(y.club,24,25,490,12,WHITE,true);
    left(member?y.name:"Shuttle purchases and usage",23,62,501,23,WHITE,true);
    right(member?"PRIVATE   /   PAYMENT CALENDAR":"STOCK   /   12 MONTHS",817,26,274,11,WHITE);
    right(y.first.format(Period289.LABEL)+" – "+y.last.format(Period289.LABEL),817,60,274,16,WHITE);
    if(member){
     left("Net cash   ₹ "+num(y.paid),25,114,229,15,TEAL,true);
     left("Assessed dues   ₹ "+num(y.due),265,114,265,15,y.due>0?ALERT:NAVY,true);
     right("Donated packs   "+num(y.gift),811,114,270,13,NAVY);
     int i=0;
     for(Year31.Cell m:y.cells){
      int x=23+i%4*200,top=135+i/4*118;i++;
      int hue=m.due>0?ALERT:m.paid>0?TEAL:MUTED;
      box(x,top,192,108,LIGHT,7);box(x,top,5,108,hue,2);
      left(m.month.format(Period289.LABEL),x+14,top+23,85,12,NAVY,true);
      right(m.status,x+181,top+23,77,10,hue);
      if("No data".equals(m.status)){left("Before ledger opening",x+14,top+64,163,12,MUTED,false);continue;}
      left("Cash",x+14,top+52,52,11,INK,false);
      right("₹ "+num(m.paid),x+180,top+52,113,14,hue);
      if(m.due>0)left("Due   ₹ "+num(m.due),x+14,top+75,160,12,ALERT,true);
      if(m.gift>0)left("Donated packs   "+num(m.gift),x+14,top+95,164,10,MUTED,false);
     }
     left("Assessed months   "+y.assessed+"     /     Months without a fee rate   "+y.unknown,24,515,786,12,NAVY,true);
     left("Cash follows its assigned fee month after corrections. Advances remain with the future month shown.",24,541,792,12,INK,false);
     left("Dues exclude future months, unavailable records and missing rates. Donated packs are separate from cash.",24,564,792,11,MUTED,false);
    }else{
     String[] headings={"MONTH","BOUGHT","COST   /   INR","INR PER PACK","DONATED","USED"};
     int[] edge={0,256,397,552,680,805};
     box(22,104,798,28,BLUE,5);left(headings[0],34,123,103,10,WHITE,true);
     for(int j=1;j<6;j++)right(headings[j],edge[j],123,109,10,WHITE);
     int i=0;
     for(Year31.Cell m:y.cells){
      int top=134+i*24;if(i++%2==0)box(22,top,798,24,LIGHT,3);
      left(m.month.format(Period289.LABEL),34,top+17,110,12,NAVY,true);
      String[] row={"",num(m.bought),num(m.spent),Year31.mean(m.spent,m.bought),num(m.gift),m.logged?num(m.used):"No log"};
      for(int j=1;j<6;j++)right(m.month.isBefore(y.opening)?"—":row[j],edge[j],top+17,110,12,j==5?TEAL:INK);
     }
     box(22,426,798,32,NAVY,5);left("TOTAL",34,447,104,11,WHITE,true);
     String[] sums={"",num(y.bought),num(y.spent),Year31.mean(y.spent,y.bought),num(y.gift),y.logged>0?num(y.used):"—"};
     for(int j=1;j<6;j++)right(sums[j],edge[j],447,111,12,WHITE);
     left("Usage logged in "+y.logged+" of 12 months     /     Average per logged month   "+Year31.mean(y.used,y.logged),24,490,791,14,TEAL,true);
     left("Bought and donated quantities are packs. Usage is in individual shuttles. Costs exclude donations and other expenses.",24,519,793,11,INK,false);
     left("No log means usage was not recorded. A dash indicates unavailable data. The selected month may still be in progress.",24,541,793,11,MUTED,false);
     left("Check physical stock separately. The average pack price uses total purchase cost divided by packs bought.",24,563,793,11,MUTED,false);
    }
   }finally{doc.finishPage(page);}
   return save(ctx,doc,y.name==null?"Shuttle_analysis_":"Member_year_",1);
  }finally{doc.close();}
 }
