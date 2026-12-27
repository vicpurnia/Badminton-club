 // One club comparison plus a paginated member matrix, through the chosen month.
 File annual(Context ctx,LedgerDao dao,Period289 period)throws Exception{
  LedgerMeta meta=dao.meta();
  YearMonth first=period.first,through=period.last,opening=YearMonth.parse(meta.openingMonth);
  if(through.isBefore(opening))throw new IOException("No monthly records for this year");
  List<Member> members=dao.members();
  Map<String,ReportMath.Result> rows=new HashMap<>();
  for(ReportMath.Result r:ReportMath.monthly(dao,through.toString()))rows.put(r.month,r);
  Fees2820 index=new Fees2820(meta,dao.contributions());
  int pages=1+Math.max(1,(members.size()+15)/16);
  long[] sums=new long[12];long all=0,peak=1;
  int matched=0;long prevIn=0,prevOut=0,nowIn=0,nowOut=0;
  for(int i=0;i<12;i++){
   YearMonth m=first.plusMonths(i);if(m.isAfter(through)||m.isBefore(opening))continue;
   ReportMath.Result r=rows.get(m.toString()),old=rows.get(m.minusYears(1).toString());
   if(r==null)throw new IOException("Missing ledger month "+m);
   for(Member member:members)sums[i]=Math.addExact(sums[i],index.paid(member.id,r.month));
   if(sums[i]!=r.memberEntries)throw new IOException("Check individual cash entries for "+m);
   all=Math.addExact(all,sums[i]);peak=Math.max(peak,Math.max(r.collections,r.expenses));
   if(old!=null){
    matched++;prevIn=Math.addExact(prevIn,old.collections);prevOut=Math.addExact(prevOut,old.expenses);
    nowIn=Math.addExact(nowIn,r.collections);nowOut=Math.addExact(nowOut,r.expenses);
   }
  }
  PdfDocument doc=new PdfDocument();
  try{
   for(int page=0;page<pages;page++){
    PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,page+1).create());
    try{
     landscape(p);box(0,0,842,81,NAVY,0);
     left(meta.club,21,25,480,12,WHITE,true);
     left(page==0?"Annual comparison":"Member contributions",20,60,455,24,WHITE,true);
     right("CLUB   /   INR     •     "+(page+1)+" OF "+pages,820,25,300,11,WHITE);
     right(first.format(Period289.LABEL)+" – "+through.format(Period289.LABEL),820,58,328,16,WHITE);
     if(page==0){
      left("Prior year and selected year   /   Monthly cashbook",21,110,795,14,INK,true);
      box(19,127,804,26,BLUE,4);left("MONTH",29,145,80,10,WHITE,true);
      String[] columns={"PRIOR IN","PRIOR OUT","IN","OUT","GAP"};
      for(int j=0;j<5;j++)right(columns[j],184+86*j,145,78,10,WHITE);
      left("INCOME",559,145,104,10,WHITE,true);left("EXPENDITURE",676,145,132,10,WHITE,true);
      for(int i=0;i<12;i++){
       YearMonth m=first.plusMonths(i);int y=158+i*24;
       if(i%2==0)box(19,y,804,24,LIGHT,0);
       left(m.format(Period289.LABEL),29,y+16,76,11,NAVY,true);
       ReportMath.Result r=m.isAfter(through)?null:rows.get(m.toString());
       ReportMath.Result old=r==null?null:rows.get(m.minusYears(1).toString());
       right(old==null?"—":num(old.collections),184,y+16,76,11,MUTED);
       right(old==null?"—":num(old.expenses),270,y+16,76,11,MUTED);
       right(r==null?"—":num(r.collections),356,y+16,76,11,TEAL);
       right(r==null?"—":num(r.expenses),442,y+16,76,11,ALERT);
       right(r==null?"—":num(r.difference),528,y+16,76,11,r!=null&&r.difference!=0?ALERT:MUTED);
       if(r!=null){
        box(559,y+5,(float)(100d*r.collections/peak),13,TEAL,3);
        box(676,y+5,(float)(100d*r.expenses/peak),13,ALERT,3);
       }
      }
      box(19,461,804,58,NAVY,6);
      left(matched==0?"No comparable prior months":"Like-for-like totals   /   "+matched+" matched months",32,483,760,13,WHITE,true);
      left(matched==0?"Prior-year values are unavailable. The ledger opening month is "+opening+".":
       "Income   ₹"+num(prevIn)+" → ₹"+num(nowIn)+"          Expenditure   ₹"+num(prevOut)+" → ₹"+num(nowOut),32,505,767,13,WHITE,false);
      left("Gap = official collections less member cash. Green and red bars share one scale. Only matching months enter the comparison.",22,546,799,11,MUTED,false);
     }else{
      left("Net cash by allocated fee month",23,111,550,15,INK,true);
      right("ALL MEMBERS    ₹ "+num(all),821,111,255,13,TEAL);
      box(19,127,804,26,BLUE,4);left("MEMBER",25,145,131,10,WHITE,true);
      for(int i=0;i<12;i++)right(first.plusMonths(i).format(java.time.format.DateTimeFormatter.ofPattern("MMM",Locale.ENGLISH)),205+49*i,145,46,10,WHITE);
      right("TOTAL",816,145,65,10,WHITE);
      for(int j=0;j<16;j++){
       int pos=(page-1)*16+j;if(pos>=members.size())break;
       Member member=members.get(pos);int y=156+21*j;if(j%2==0)box(19,y,804,21,LIGHT,0);
       left(member.name,25,y+14,132,10,INK,true);long sum=0;
       for(int i=0;i<12;i++){
        YearMonth m=first.plusMonths(i);boolean have=!m.isAfter(through)&&!m.isBefore(opening);
        long n=have?index.paid(member.id,m.toString()):0;sum=Math.addExact(sum,n);
        right(have?num(n):"—",205+49*i,y+14,45,10,n>0?TEAL:MUTED);
       }
       right(num(sum),816,y+14,65,11,NAVY);
      }
      box(19,497,804,28,NAVY,4);left("ALL MEMBERS",25,516,129,10,WHITE,true);
      for(int i=0;i<12;i++){
       YearMonth m=first.plusMonths(i);
       right(m.isAfter(through)||m.isBefore(opening)?"—":num(sums[i]),205+49*i,516,45,10,WHITE);
      }
      right(num(all),816,516,65,11,WHITE);
      left("Totals cover the entire roster on each page. Corrected amounts included. Donations excluded. A zero does not establish dues.",22,546,799,11,MUTED,false);
     }
     left("—  Outside the selected range or unavailable. Calendar and financial years use the same underlying ledger.",22,571,799,11,BLUE,true);
    }finally{doc.finishPage(p);}
   }
   return save(ctx,doc,"Club_annual_",pages);
  }finally{doc.close();}
 }
 void extraReceiptPage(PdfDocument doc,int pageNo,LedgerDao dao,Member member,String anchor,boolean balance,String message)throws Exception{
  LedgerMeta meta=dao.meta();
  PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo).create());
  try{
   portrait(page);box(0,0,595,146,NAVY,0);
   left(meta.club,35,43,380,13,WHITE,true);right("PRIVATE    /    0"+pageNo,555,43,126,11,WHITE);
   left("Member note",34,103,510,29,WHITE,true);
   left(member.name,35,196,524,21,NAVY,true);
   int y=246;
   if(balance){
    YearMonth last=Rules2820.until(YearMonth.parse(anchor),YearMonth.now());
    YearMonth start=YearMonth.parse(meta.openingMonth);
    if(last.isBefore(start))throw new IOException("No month-by-month dues for this historical receipt. Clear the balance option.");
    PremiumV26State.FeeSummary f=PremiumV26State.feeSummary(meta.inventoryStockJson,member.id,start.toString(),last.toString(),dao.contributions());
    box(34,231,526,169,LIGHT,9);
    left("OUTSTANDING DUES    /    "+start.format(Period289.LABEL)+" – "+last.format(Period289.LABEL),53,268,483,13,BLUE,true);
    right(f.configuredMonths==0?"No assessed months":"₹ "+num(f.arrears),535,327,457,31,TEAL);
    left("Configured fee months only. Months without a rate   "+f.unconfiguredMonths,53,358,481,12,INK,false);
    left("Excess payments stay with their original fee months.",53,381,481,12,MUTED,false);
    y=451;
   }
   if(!message.isEmpty()){
    left("MESSAGE",35,y,507,11,BLUE,true);y+=36;
    pen.setTypeface(Typeface.DEFAULT);pen.setTextSize(15);
    android.text.TextPaint tp=new android.text.TextPaint(pen);tp.setColor(INK);
    android.text.StaticLayout layout=android.text.StaticLayout.Builder.obtain(message,0,message.length(),tp,515).setLineSpacing(5,1).build();
    if(layout.getHeight()>294)throw new IOException("Shorten the receipt note");
    c.save();c.translate(36,y);layout.draw(c);c.restore();
   }
   left("Private summary only. No extra payment was recorded.",35,801,518,12,MUTED,false);
  }finally{doc.finishPage(page);}
 }
