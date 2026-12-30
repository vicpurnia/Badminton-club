 private void trends44(PdfDocument doc,Period39 report){
  Trend44 t=report.trend;Year35 y=report.y;
  PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,2).create());
  try{
   landscape(page);box(0,0,842,74,NAVY,0);
   left(y.club,25,26,405,13,WHITE,true);left("Spending trends",25,57,405,23,WHITE,true);
   right(Period39.NAMES[report.kind]+"   /   "+y.first+" – "+y.last,815,30,360,15,WHITE);
   right("Prior period   ·   "+t.shift+(t.shift==1?" month":" months")+" earlier     /     INR",815,54,355,12,WHITE);
   box(25,87,790,65,LIGHT,6);
   left("MATCHED MONTHS    "+t.pairs+" / "+y.lines.size(),40,108,211,11,MUTED,true);
   left(t.comparison(),40,136,247,17,INK,true);
   left("CURRENT SPEND",301,108,155,11,MUTED,true);
   left(t.pairs==0?"–":"₹ "+num(t.nowSpent),301,136,150,17,TEAL,true);
   left("PRIOR SPEND",461,108,144,11,MUTED,true);
   left(t.pairs==0?"–":"₹ "+num(t.priorSpent),461,136,143,17,BLUE,true);
   left("SHUTTLE PURCHASES",617,108,185,11,MUTED,true);
   left("₹ "+num(y.shuttle),617,136,185,17,INK,true);
   left("MONTH",32,178,74,10,MUTED,true);
   right("SPENT",204,178,87,10,TEAL);right("PRIOR",303,178,90,10,BLUE);
   left("CURRENT",327,178,87,10,TEAL,true);left("PRIOR",412,178,72,10,BLUE,true);
   right("SHUTTLES  /  ₹",702,178,105,10,MUTED);right("USED  /  PCS",804,178,95,10,MUTED);
   int pitch=Math.min(64,270/y.lines.size());
   for(int i=0;i<y.lines.size();i++){
    ReportMath.Result cur=y.lines.get(i).cash,old=t.previous.get(i);
    float top=186+i*pitch,mid=top+(pitch-2)/2f,fs=Math.min(14,pitch-10);
    if(i%2==0)box(25,top,790,pitch-2,LIGHT,2);
    left(YearMonth.parse(cur.month).format(Period289.LABEL),32,mid+4,80,fs,INK,true);
    right(num(cur.expenses),204,mid+4,87,fs,TEAL);right(old==null?"–":num(old.expenses),303,mid+4,90,fs,BLUE);
    float bar=Math.min(12,(pitch-6)/2f);
    if(cur.expenses>0)box(327,mid-bar-1,250f*cur.expenses/t.scale,bar,TEAL,2);
    if(old!=null&&old.expenses>0)box(327,mid+1,250f*old.expenses/t.scale,bar,BLUE,2);
    right(num(t.shuttle.getOrDefault(cur.month,0L)),702,mid+4,107,fs,INK);
    Long used=report.usage.get(cur.month);right(used==null?"–":num(used),804,mid+4,93,fs,MUTED);
   }
   int base=Math.min(460,204+pitch*y.lines.size());
   box(25,base,790,60,NAVY,6);
   left("Purchase cost",42,base+24,216,13,WHITE,true);left(t.cost(y.shuttle),42,base+46,363,15,WHITE,true);
   left("Average monthly expenditure",420,base+24,365,13,WHITE,true);
   left("₹ "+Year31.mean(y.spent,y.lines.size())+"   /   "+y.lines.size()+" reported month(s)",420,base+46,376,15,WHITE,true);
   left("Only matched months enter the comparison. A dash indicates missing history or usage. Open months may still change.",26,549,790,12,MUTED,false);
   left("Shuttle purchases cover the full selected period. Use is counted in individual shuttles. Donated packs are excluded from cost.",26,570,790,11,MUTED,false);
  }finally{doc.finishPage(page);}
 }
