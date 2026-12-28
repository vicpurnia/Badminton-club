 File premium39(Context ctx,Period39 report,int days)throws Exception{
  Year35 y=report.y;String cost=y.cost(days);
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);box(0,0,842,70,NAVY,0);
    left(y.club,25,24,420,12,WHITE,true);
    left(Period39.NAMES[report.kind]+"   /   Club finances",25,53,450,22,WHITE,true);
    right(y.first.format(Period289.LABEL)+(y.first.equals(y.last)?"":" – "+y.last.format(Period289.LABEL)),816,29,325,17,WHITE);
    right(report.coverage()+"   /   INR",816,53,330,12,WHITE);
    card(25,"OPENING BALANCE",y.opening,NAVY);card(225,"INCOME",y.income,TEAL);card(425,"EXPENDITURE",y.spent,ALERT);
    card(625,"CLOSING BALANCE",y.closing,y.closing<0?ALERT:BLUE);
    box(25,155,790,35,y.net<0?0xffffecdf:0xffdff6ed,6);
    left(Finance33.balance(y.net),37,178,267,16,y.net<0?ALERT:TEAL,true);
    right(y.status(),801,177,482,13,NAVY);
    if(y.lines.size()==1){
     Year35.Line only=y.lines.get(0);
     box(25,208,380,240,LIGHT,8);box(420,208,395,240,LIGHT,8);
     left("Cash flow",44,239,220,19,NAVY,true);
     right(y.first.format(Period289.LABEL),385,238,118,13,MUTED);
     for(int j=0;j<2;j++){
      long value=j==0?y.income:y.spent;
      int color=j==0?TEAL:ALERT,cy=278+j*69;
      left(j==0?"Income":"Expenditure",44,cy,134,14,color,true);
      right("₹ "+num(value),385,cy,200,18,color);
      box(44,cy+12,341,14,0xffd9e0eb,4);
      if(value>0)box(44,cy+12,341f*value/y.scale,14,color,4);
     }
     left("Change in balance",44,421,153,14,INK,true);
     right((y.net>0?"+":"")+num(y.net),385,421,175,18,y.net<0?ALERT:TEAL);
     left("Fee coverage",440,239,244,19,NAVY,true);
     right(y.target>0?only.fees.percent()+"%":"–",795,240,105,24,BLUE);
     if(y.target>0){
      box(440,267,355,16,0xffd9e0eb,5);
      if(y.covered>0)box(440,267,355f*y.covered/y.target,16,BLUE,5);
     }else left("No assessed fee target",440,282,355,14,MUTED,false);
     String[] titles={"Target","Fees covered","Outstanding","Shuttles used"};
     for(int j=0;j<4;j++){
      int cy=319+j*34;
      left(titles[j],440,cy,164,14,INK,j==2);
      right(j==3?(report.logged==0?"No log":num(report.used)):
       only.fees.assessed==0?"–":"₹ "+num(j==0?y.target:j==1?y.covered:y.target-y.covered),795,cy,177,16,j==2&&y.target>y.covered?ALERT:INK);
     }
    }else{
     left("FEE MONTH",33,211,83,10,MUTED,true);
     int[] edges={203,294,388,467,535};String[] headers={"INCOME","SPENT","NET","COVERED","USED"};
     for(int j=0;j<5;j++)right(headers[j],edges[j],211,62,10,MUTED);
     left("INCOME",560,211,63,10,TEAL,true);left("SPENT",630,211,53,10,ALERT,true);
     left("FEE COVERAGE",715,211,100,10,BLUE,true);
     int pitch=238/y.lines.size();int i=0;
     for(Year35.Line l:y.lines){
      ReportMath.Result r=l.cash;float top=219+i*pitch,mid=top+(pitch-2)/2f;float fs=Math.min(14,pitch-8);
      box(25,top,790,pitch-2,LIGHT,3);
      left(YearMonth.parse(r.month).format(Period289.LABEL),33,mid+4,77,fs,INK,true);
      long[] money={r.collections,r.expenses,l.net};
      for(int j=0;j<3;j++)right(num(money[j]),edges[j],mid+4,87,fs,j==2&&l.net<0?ALERT:INK);
      boolean known=l.fees.target>0;
      right(known?l.fees.percent()+"%":"–",467,mid+4,64,fs,BLUE);
      Long use=report.usage.get(r.month);right(use==null?"–":num(use),535,mid+4,59,fs,MUTED);
      float bar=Math.min(13f,(pitch-5)/3f);
      for(int j=0;j<2;j++){
       float w=134f*money[j]/y.scale;
       if(w>0)box(561,mid+(j==0?-bar-1:1),w,bar,j==0?TEAL:ALERT,1);
      }
      if(known){
       box(715,mid-bar/2,88,bar,0xffd4dce7,2);
       if(l.fees.covered>0)box(715,mid-bar/2,88f*l.fees.covered/l.fees.target,bar,BLUE,2);
      }
      i++;
     }
    }
    box(25,466,790,70,NAVY,6);
    left("SHUTTLES   /   PURCHASES",38,486,222,10,WHITE,true);
    left("RECORDED USE",276,486,203,10,WHITE,true);
    left("STOCK OUTLOOK",505,486,290,10,WHITE,true);
    left("₹ "+num(y.shuttle),38,507,211,16,WHITE,true);
    left(report.usageLine(),276,506,219,12,WHITE,true);
    left(report.projection,505,506,298,12,WHITE,true);
    left(cost,38,525,228,11,WHITE,false);
    left("Used = individual shuttles",276,525,213,10,WHITE,false);
    left("Estimate uses the prior 3 complete months.",505,525,295,10,WHITE,false);
    left(y.notes(),26,554,629,11,MUTED,false);right("As of "+report.today,815,554,144,11,MUTED);
    left("Fee-month income and spending share a scale. Coverage is capped per member. A dash means no target or usage log.",26,575,787,11,MUTED,false);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Club_finances_",1);
  }finally{doc.close();}
 }
