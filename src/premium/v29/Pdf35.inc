 File performance35(Context ctx,Year35 year,int days)throws Exception{
  String cost=year.cost(days);
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);box(0,0,842,70,NAVY,0);
    left(year.club,25,24,500,12,WHITE,true);left("Annual club performance",25,52,460,23,WHITE,true);
    right(year.label(),815,32,338,14,WHITE);
    right("Fee months   /   INR   /   "+year.lines.size()+" of 12 months",815,54,319,11,WHITE);
    card(25,"OPENING",year.opening,NAVY);card(225,"INCOME",year.income,TEAL);
    card(425,"EXPENSES",year.spent,ALERT);card(625,"CLOSING",year.closing,year.closing<0?ALERT:BLUE);
    box(25,155,790,40,year.net<0?0xffffecdf:0xffdef6ef,6);
    left(Finance33.balance(year.net),38,181,289,17,year.net<0?ALERT:TEAL,true);
    right(year.status(),801,180,463,13,NAVY);
    int[] edge={180,270,364,459,557};String[] labels={"TARGET","MATCHED","INCOME","EXPENSES","NET"};
    left("MONTH",36,220,61,10,MUTED,true);
    for(int j=0;j<edge.length;j++)right(labels[j],edge[j],220,82,10,MUTED);
    left("INCOME",587,220,63,10,TEAL,true);left("COST",667,220,52,10,ALERT,true);left("NET ±",748,220,60,10,BLUE,true);
    int pitch=Math.min(38,275/year.lines.size()),y=229;
    for(Year35.Line l:year.lines){
     ReportMath.Result r=l.cash;float base=y+pitch*.5f+4;
     box(25,y,790,pitch-2,LIGHT,3);
     left(r.month,36,base,63,11,INK,true);
     long[] amounts={l.fees.target,l.fees.covered,r.collections,r.expenses,l.net};
     for(int j=0;j<5;j++)right(j<2&&l.fees.assessed==0?"—":num(amounts[j]),edge[j],base,81,12,j==4?(l.net<0?ALERT:BLUE):INK);
     float middle=y+pitch*.5f;
     for(int j=0;j<2;j++){
      float width=126f*amounts[2+j]/year.scale;
      if(width>0)box(588,middle-7+7*j,width,5,j==0?TEAL:ALERT,2);
     }
     box(772,middle-8,1,14,MUTED,0);float net=36f*l.net/year.scale;
     if(net!=0)box(net<0?772+net:773,middle-5,Math.abs(net),8,net<0?ALERT:BLUE,2);
     y+=pitch;
    }
    box(25,509,790,35,NAVY,5);
    left("Shuttle purchases   ₹"+num(year.shuttle),38,532,314,13,WHITE,true);
    right(cost,802,532,432,13,WHITE);
    left(year.notes(),27,562,785,11,MUTED,false);
    left("Matched = fees covered up to each member’s target. Income uses ledger totals. Net bars show deficits left and surplus right.",27,582,790,10,MUTED,false);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Club_performance_",1);
  }finally{doc.close();}
 }
 File contributors35(Context ctx,Year35.Roster r)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);box(0,0,842,70,NAVY,0);
    left(r.club,25,25,486,12,WHITE,true);left("Monthly contributions",25,54,442,24,WHITE,true);
    right("PRIVATE   /   MEMBER NAMES INCLUDED",813,26,328,11,WHITE);
    right(YearMonth.parse(r.month).format(Period289.LABEL),813,53,280,19,WHITE);
    card(25,"OPENING",r.cash.opening,NAVY);card(225,"COLLECTIONS",r.cash.collections,TEAL);
    card(425,"EXPENDITURE",r.cash.expenses,ALERT);card(625,"CLOSING",r.cash.closing,BLUE);
    int count=r.people.size(),cols=Math.max(1,(count+24)/25),n=Math.max(1,(count+cols-1)/cols);
    float width=790f/cols,pitch=Math.min(34f,311f/n);
    left("NET CASH BY PLAYER    /    "+count+" contributors",25,169,367,12,BLUE,true);
    right("Member total   ₹"+num(r.total),811,169,394,14,TEAL);
    if(count==0)left("No positive cash contributions for this fee month.",25,211,710,16,MUTED,false);
    for(int i=0;i<count;i++){
     Year35.Payer m=r.people.get(i);float x=25+(i/n)*width,y=182+(i%n)*pitch,size=Math.min(15,pitch*.74f);
     box(x,y,width-4,pitch-1,i%2==0?LIGHT:0xffe0f3ee,2);
     float baseline=y+pitch*.5f+size*.31f;
     float col=width*.36f;
     left(m.name,x+6,baseline,width-col-17,size,INK,false);
     right(num(m.amount),x+width-10,baseline,col,size,TEAL);
    }
    box(25,500,790,42,NAVY,6);
    left("Shuttles ₹"+num(r.shuttle)+"   ·   Other ₹"+num(Math.subtractExact(r.cash.expenses,r.shuttle)),37,526,350,12,WHITE,true);
    right("Packs bought "+r.packs+"   /   donated "+r.gifts+"   ·   Shuttles used "+(r.logged?num(r.used):"No log"),803,526,395,12,WHITE);
    long diff=Math.subtractExact(r.cash.collections,r.total);gap26(diff,diff==0?0:1,r.month,550);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Private_contributors_",1);
  }finally{doc.close();}
 }
