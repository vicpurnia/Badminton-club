 File member43(Context ctx,Member43 m)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{
   for(int i=0;i<m.pages();i++){
    PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,i+1).create());
    try{
     landscape(page);box(0,0,842,76,NAVY,0);
     left(m.club,26,25,508,13,WHITE,true);
     left("Member statement",25,58,335,24,WHITE,true);
     right("PRIVATE   /   "+(i+1)+" of "+m.pages(),814,25,245,12,WHITE);
     right(m.name,814,57,422,19,WHITE);
     card(25,"LIFETIME CASH",m.total,TEAL);card(225,"INCLUDED ADVANCES",m.ahead,BLUE);
     card(425,"OUTSTANDING",m.due,m.due==0?TEAL:ALERT);box(625,86,190,59,LIGHT,7);
     left("DONATED PACKS",637,104,166,9,MUTED,true);right(num(m.packs),802,132,164,19,NAVY);
     box(25,155,790,27,BLUE,4);
     String[] col={"FEE PERIOD","RECEIVED","REFERENCE","ENTRY"};
     int[] x={38,190,340,508,654};
     for(int j=0;j<4;j++)left(col[j],x[j],173,x[j+1]-x[j]-10,11,WHITE,true);
     right("INR OR PACKS",801,173,144,11,WHITE);
     for(int j=0;j<Member43.PER_PAGE;j++){
      int pos=i*Member43.PER_PAGE+j;if(pos>=m.rows.size())break;
      String[] row=m.rows.get(pos);int y=201+j*23;
      if(j%2==0)box(25,y-16,790,22,LIGHT,2);
      boolean balance="Outstanding".equals(row[3]);
      for(int k=0;k<4;k++)left(row[k],x[k],y,x[k+1]-x[k]-10,13,k==3&&balance?ALERT:INK,k==0);
      right(row[4],801,y,143,14,balance?ALERT:INK);
     }
     if(m.rows.isEmpty())left("No contributions or assessed balances.",38,206,700,14,MUTED,false);
     left("Dues through "+m.through+"   /   "+m.unrated+" unrated months excluded. Advances are already in lifetime cash.",27,533,783,12,NAVY,true);
     left("Each allocation appears once at its corrected value. Outstanding amounts and donated packs are separate from cash.",27,554,784,11,MUTED,false);
     left("Grouped records retain their original period. Undated means the exact payment date is unavailable.",27,574,784,11,MUTED,false);
    }finally{doc.finishPage(page);}
   }
   return save(ctx,doc,"Member_statement_",m.pages());
  }finally{doc.close();}
 }
