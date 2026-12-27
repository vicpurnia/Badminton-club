 void trend24(List<ReportMath.Result> trend,long bought,long cost,long other,long packs,long used,boolean logged,int top){
  int base=421;int height=base-top-26;
  box(401,top,414,446-top,LIGHT,6);
  left("MONTHLY TREND",411,top+15,113,10,NAVY,true);
  box(556,top+7,9,9,TEAL,2);left("Collections",570,top+15,100,10,TEAL,true);
  box(681,top+7,9,9,ALERT,2);left("Expenditure",696,top+15,110,10,ALERT,true);
  long peak=1;for(ReportMath.Result r:trend)peak=Math.max(peak,Math.max(r.collections,r.expenses));
  float step=392f/trend.size(),width=Math.min(18f,step*.30f);
  box(412,base,392,1,0xffbccce1,0);
  for(int j=0;j<trend.size();j++){
   ReportMath.Result r=trend.get(j);
   float x=412+(j+.5f)*step;
   float incoming=(float)(height*(double)r.collections/peak),outgoing=(float)(height*(double)r.expenses/peak);
   if(incoming>0)box(x-width-1,base-incoming,width,incoming,TEAL,1);
   if(outgoing>0)box(x+1,base-outgoing,width,outgoing,ALERT,1);
   left(YearMonth.parse(r.month).format(java.time.format.DateTimeFormatter.ofPattern("MMM",Locale.ENGLISH)),x-10,437,28,10,NAVY,true);
  }
  box(401,452,414,85,0xffe8f5f2,7);
  String[] labels={"Shuttle purchases  ·  "+num(bought)+" packs","Other expenditure","Donated packs  ·  noncash","Shuttles used  ·  logged months"};
  String[] amounts={"₹ "+num(cost),"₹ "+num(other),num(packs),logged?num(used):"No log"};
  for(int j=0;j<4;j++){
   left(labels[j],413,469+19*j,231,11,INK,false);right(amounts[j],803,469+19*j,150,11,TEAL);
  }
 }
 void periodFooter24(PeriodSummary24 summary,long difference,int flags,String marked){
  left("Assessed dues   "+summary.dueText()+"     /     Unrated member months   "+summary.unknown,26,553,410,11,NAVY,true);
  right("Paid in advance   ₹ "+num(summary.early)+"    /    Uncertain dates   "+summary.undated,814,553,370,11,TEAL);
  boolean gap=flags>0||difference!=0;
  String info=gap?"* "+marked+"   /   Ledger collections "+(difference==0?"match overall despite monthly differences":
    (difference>0?"exceed":"fall below")+" member cash by ₹ "+num(Math.abs(difference))+" overall")+". Historical totals retained.":
    "Member cash matches ledger collections. Donated packs are excluded from cash.";
  left(info,26,571,784,10,gap?ALERT:TEAL,true);
  left("Dues cover assessed fee months through today in this period. Advances are included in cash and require a known date before the fee month.",26,587,791,9,MUTED,false);
 }
