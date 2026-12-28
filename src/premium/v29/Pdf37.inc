 File heat37(Context ctx,Insights37.Grid grid)throws Exception{
  PdfDocument doc=new PdfDocument();int pages=Math.max(1,(grid.rows.size()+15)/16);
  try{
   for(int p=0;p<pages;p++){
    PdfDocument.Page pg=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,p+1).create());
    try{
     landscape(pg);box(0,0,842,73,NAVY,0);
     left(grid.club,23,25,473,12,WHITE,true);left("Annual payment map",23,55,456,24,WHITE,true);
     right("PRIVATE   /   MEMBER NAMES   /   "+(p+1)+" OF "+pages,814,26,321,12,WHITE);
     right(grid.start.format(Period289.LABEL)+" – "+grid.start.plusMonths(11).format(Period289.LABEL),814,55,308,17,WHITE);
     box(23,84,794,43,LIGHT,5);
     left("All members   "+grid.rows.size(),36,111,172,15,INK,true);
     right("Net cash   ₹ "+num(grid.paid),502,111,275,15,TEAL);
     right("Assessed dues   ₹ "+num(grid.due),802,111,285,15,ALERT);
     left("MEMBER",26,149,150,10,MUTED,true);
     for(int j=0;j<12;j++)left(grid.start.plusMonths(j).format(Period289.LABEL).substring(0,3),195+39*j,149,32,10,MUTED,true);
     right("CASH",735,149,71,10,MUTED);right("DUE",811,149,71,10,MUTED);
     for(int i=0;i<16&&16*p+i<grid.rows.size();i++){
      Insights37.Row item=grid.rows.get(16*p+i);int y=157+21*i;
      box(23,y,794,19,LIGHT,2);left(item.name,29,y+14,151,11,INK,true);
      for(int j=0;j<12;j++){
       String v=item.marks[j];int x=186+39*j;
       int shade=v.equals("PAID")?TEAL:v.equals("DUE")?0xff9f2842:v.equals("PART")?ALERT:v.equals("ADV")?BLUE:v.equals("SET")?0xff356952:v.equals("CASH")?0xff694c98:MUTED;
       box(x,y,37,19,shade,2);right(v,x+31,y+13,27,9,WHITE);
      }
      right(num(item.paid),735,y+14,73,11,TEAL);right(num(item.due),811,y+14,70,11,item.due>0?ALERT:MUTED);
     }
     left("PAID   Fully paid       PART   Partial       DUE   Unpaid       SET   Settled without cash       ADV   Future fees paid",24,516,790,11,INK,true);
     left("CASH   Payment outside assessed fees       ?   Unknown rate       N/A   No bill       –   Outside ledger or later month",24,537,790,11,INK,false);
     left("As of "+grid.today+"   /   "+grid.unknown+" unrated member-months excluded from dues. Cash includes future fees. INR throughout.",24,559,790,11,MUTED,false);
     left("Private club review only. Member cash reflects fee allocations after corrections. Grouped archives stay separate.",24,579,790,10,MUTED,false);
    }finally{doc.finishPage(pg);}
   }
   return save(ctx,doc,"Private_payment_map_",pages);
  }finally{doc.close();}
 }
 File comparison37(Context ctx,String club,Finance33.Comparison[] periods,String carry)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);box(0,0,842,74,NAVY,0);
    left(club,25,26,474,13,WHITE,true);left("Income and expenditure",24,57,507,24,WHITE,true);
    right("THROUGH   "+periods[0].last+"    /    INR",814,48,285,14,WHITE);
    String[] names={"Month","Quarter","January year","April year"};
    int[] edge={319,413,512,609,703,811};
    left("COMPARABLE MONTHS",25,109,177,11,MUTED,true);
    String[] labels={"INCOME","SPENT","NET","PRIOR IN","PRIOR OUT","PRIOR NET"};
    for(int j=0;j<6;j++)right(labels[j],edge[j],109,88,11,j<3?TEAL:MUTED);
    for(int i=0;i<4;i++){
     Finance33.Comparison a=periods[i];int y=120+76*i;
     box(24,y,793,69,LIGHT,5);
     left(names[i]+"   /   "+a.pairs+" of "+a.months,35,y+25,169,14,INK,true);
     if(a.pairs==0)left("No matching prior months",235,y+26,519,14,MUTED,false);
     else{
      long[] v={a.current.income,a.current.spent,a.current.net(),a.previous.income,a.previous.spent,a.previous.net()};
      for(int j=0;j<6;j++)right(num(v[j]),edge[j],y+26,89,14,v[j]<0?ALERT:j<3?TEAL:MUTED);
     }
     left(a.first+" – "+a.last+"   vs   "+a.prior+" – "+a.prior.plusMonths(a.months-1),35,y+51,395,12,MUTED,false);
     if(a.pairs>0)right("Change in net   "+Fees32.change(a.previous.net(),a.current.net()),801,y+51,358,12,BLUE);
    }
    box(24,430,793,107,NAVY,6);left("Year-end reconciliation",38,453,510,14,WHITE,true);
    int i=0;for(String line:carry.split("\\n"))left(line,38,473+16*(i++),760,11,WHITE,false);
    left("Only matching fee months enter these comparisons. Partial rows omit months without a prior record.",25,560,789,11,MUTED,false);
    left("Open periods may change. A negative net is a deficit. Closing and opening balances remain in the original ledger.",25,579,792,10,MUTED,false);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Period_comparison_",1);
  }finally{doc.close();}
 }
