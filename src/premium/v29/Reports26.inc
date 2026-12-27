 // The detail appendix is opt-in. Match its rows against each month on the summary.
 int detail26(PdfDocument doc,LedgerDao dao,Member player,Period289.History h,int count)throws IOException{
  LedgerMeta meta=dao.meta();
  List<Contribution> rows=dao.contributions();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,rows);
  ArrayList<String[]> lines=new ArrayList<>();
  for(int i=0;i<h.cash.length;i++){
   String key=h.at(i).toString();long total=0;
   for(Contribution r:rows){
    if(!player.id.equals(r.memberId)||!key.equals(r.feeMonth)||!"cash".equals(r.kind))continue;
    long value=changes.containsKey(r.id)?changes.get(r.id).effective:r.amount;
    if(value<=0)continue;
    String date="Unavailable";
    if(!r.approximate&&r.receivedDate!=null)try{date=java.time.LocalDate.parse(r.receivedDate).toString();}catch(java.time.DateTimeException ignored){}
    lines.add(new String[]{key,date,value==r.amount?"Payment":"Adjusted",num(value)});
    total=Math.addExact(total,value);
   }
   if(key.compareTo(meta.openingMonth)<0)for(LegacyEntry old:dao.legacy()){
    String m="Dec25".equalsIgnoreCase(old.period)?"2025-12":old.period;
    if(key.equals(m)&&player.id.equals(old.memberId)&&"cash".equals(old.kind)&&old.amount>0){
     lines.add(new String[]{key,"Unavailable","Archive total",num(old.amount)});
     total=Math.addExact(total,old.amount);
    }
   }
   if(total!=h.cash[i])throw new IOException("The payment summary changed. Reopen this receipt.");
  }
  lines.sort(Comparator.comparing((String[] a)->a[0]).thenComparing(a->a[1]));
  for(int offset=0;offset<lines.size();offset+=18){
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,++count).create());
   try{
    portrait(page);box(0,0,595,125,NAVY,0);left(meta.club,32,37,390,14,WHITE,true);
    right("PRIVATE  /  "+count,560,37,110,11,WHITE);
    left("Payment details",32,90,505,29,WHITE,true);
    left(player.name,33,165,524,20,NAVY,true);
    left("FEE MONTH",40,207,95,11,BLUE,true);left("RECEIVED",159,207,122,11,BLUE,true);
    left("ENTRY",304,207,115,11,BLUE,true);right("INR",546,207,110,11,BLUE);
    for(int i=offset;i<Math.min(lines.size(),offset+18);i++){
     int y=218+27*(i-offset);String[] a=lines.get(i);
     if(i%2==0)box(31,y,530,27,LIGHT,3);
     left(a[0],40,y+18,99,13,NAVY,true);left(a[1],159,y+18,125,13,INK,false);
     left(a[2],304,y+18,112,13,MUTED,false);right(a[3],546,y+18,116,14,TEAL);
    }
    box(31,720,530,52,NAVY,6);left("All "+h.cash.length+" fee months",46,752,236,16,WHITE,true);
    right("₹ "+num(h.total()),545,752,243,19,WHITE);
    left("Included in the summary. Unknown dates are left unavailable.",33,803,527,12,MUTED,false);
   }finally{doc.finishPage(page);}
  }
  return count;
 }
 static Map<String,Long> advances26(LedgerMeta meta,List<Contribution> entries,YearMonth end){
  Map<String,Long> advances=new HashMap<>();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,entries);
  for(Contribution r:entries)if("cash".equals(r.kind)&&YearMonth.parse(r.feeMonth).isAfter(end)){
   long n=changes.containsKey(r.id)?changes.get(r.id).effective:r.amount;
   if(n>0)advances.merge(r.memberId,n,Math::addExact);
  }
  return advances;
 }
 File balances26(Context ctx,LedgerDao dao,String selected)throws Exception{
  LedgerMeta meta=dao.meta();List<Member> members=dao.members();List<Contribution> payments=dao.contributions();
  YearMonth end=Rules2820.until(YearMonth.parse(selected),YearMonth.now());
  Fees2820 fees=new Fees2820(meta,payments);
  if(end.isBefore(fees.opening))throw new IOException("Select a month with monthly fee records.");
  Map<String,Long> advanced=advances26(meta,payments,end);
  int pages=Math.max(1,(members.size()+15)/16);
  PdfDocument doc=new PdfDocument();
  try{
   for(int page=0;page<pages;page++){
    PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,page+1).create());
    try{
     landscape(p);box(0,0,842,80,NAVY,0);
     left(meta.club,25,25,460,13,WHITE,true);right("CLUB ONLY   /   "+(page+1)+" OF "+pages,815,25,255,11,WHITE);
     left("Member dues & advances",24,60,466,25,WHITE,true);
     right(fees.opening.format(Period289.LABEL)+" – "+end.format(Period289.LABEL),816,57,300,16,WHITE);
     left("MEMBER",33,113,224,11,BLUE,true);right("UNRATED MONTHS",431,113,150,11,BLUE);
     right("DUES  /  INR",592,113,141,11,BLUE);right("LATER FEES PAID  /  INR",802,113,198,11,BLUE);
     for(int j=0;j<16&&16*page+j<members.size();j++){
      Member m=members.get(16*page+j);int y=125+24*j;
      if(j%2==0)box(24,y,793,24,LIGHT,4);
      long due=0;int unknown=0,assessed=0;
      for(YearMonth k=fees.opening;!k.isAfter(end);k=k.plusMonths(1)){
       if(!PremiumV26State.billableMonth(fees.raw,m.id,k.toString()))continue;
       long n=fees.due(m.id,k.toString());if(n<0)unknown++;else{assessed++;due=Math.addExact(due,n);}
      }
      left(m.name,33,y+16,259,12,NAVY,true);right(""+unknown,431,y+16,108,12,MUTED);
      right(assessed==0?"Unassessed":num(due),592,y+16,142,13,due>0?ALERT:NAVY);
      right(num(advanced.getOrDefault(m.id,0L)),802,y+16,189,13,TEAL);
     }
     left("Current ledger by fee month. Dues exclude unrated months. Advances cover fees after "+end+" and do not reduce earlier dues.",25,542,790,11,INK,true);
     left("Contains all members. Use an individual receipt for private sharing.",25,569,792,12,BLUE,true);
    }finally{doc.finishPage(p);}
   }
   return save(ctx,doc,"Club_balances_",pages);
  }finally{doc.close();}
 }
 File snapshot26(Context ctx,LedgerDao dao,String month)throws Exception{
  LedgerMeta meta=dao.meta();List<ReportMath.Result> rows=ReportMath.monthly(dao,month);
  if(rows.isEmpty()||!month.equals(rows.get(rows.size()-1).month))throw new IOException("Select a recorded month.");
  ReportMath.Result r=rows.get(rows.size()-1);
  long bought=0,cost=0,other=0,packs=0,used=0;boolean logged=false;
  for(Expense e:dao.expenses())if(month.equals(e.month)){
   if(e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
    bought=Math.addExact(bought,e.quantity);cost=Math.addExact(cost,e.amount);
   }else other=Math.addExact(other,e.amount);
  }
  if(Math.addExact(cost,other)!=r.expenses)throw new IOException("Check the expense breakdown.");
  for(StockUsage u:dao.stockUsages())if(month.equals(u.month)){logged=true;used=Math.addExact(used,u.shuttles);}
  List<Contribution> entries=dao.contributions();
  for(Contribution a:entries)if(month.equals(a.feeMonth)&&"packs".equals(a.kind))packs=Math.addExact(packs,a.amount);
  List<Member> people=dao.members();YearMonth at=YearMonth.parse(month);
  PeriodSummary24 summary=new PeriodSummary24(meta,people,entries,at,at,YearMonth.now());
  Fees2820 fees=new Fees2820(meta,entries);int paid=0;
  for(Member m:people)if(fees.paid(m.id,month)>0)paid++;
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(p);box(0,0,842,70,NAVY,0);
    left(meta.club,25,24,550,12,WHITE,true);left("Monthly club summary",25,54,490,24,WHITE,true);
    right(at.format(Period289.LABEL),813,48,270,21,WHITE);
    card(25,"OPENING",r.opening,NAVY);card(225,"COLLECTIONS",r.collections,TEAL);
    card(425,"EXPENDITURE",r.expenses,ALERT);card(625,"CLOSING",r.closing,r.closing<0?ALERT:BLUE);
    box(25,163,356,282,LIGHT,8);left("CONTRIBUTIONS",43,192,314,13,BLUE,true);
    String[] labels={"Members with cash","Member cash","Assessed dues","Unrated members","Net movement"};
    String[] values={paid+" of "+people.size(),"₹ "+num(r.memberEntries),summary.dueText(),""+summary.unknown,"₹ "+num(Math.subtractExact(r.collections,r.expenses))};
    for(int i=0;i<5;i++){
     int y=235+45*i;left(labels[i],43,y,148,13,INK,false);right(values[i],363,y,168,15,NAVY);
    }
    trend24(rows.subList(Math.max(0,rows.size()-6),rows.size()),bought,cost,other,packs,used,logged,163);
    box(25,452,356,85,NAVY,6);left("Cash and shuttles",43,482,306,14,WHITE,true);
    left("Donated packs are separate from cash.",43,511,311,12,WHITE,false);
    gap26(r.difference,r.difference==0?0:1,month,552);
   }finally{doc.finishPage(p);}
   return save(ctx,doc,"Club_snapshot_",1);
  }finally{doc.close();}
 }
 void gap26(long difference,int flags,String marked,int y){
  boolean gap=flags>0||difference!=0;
  box(25,y,790,28,gap?0xffffe9dc:0xffe2f5ef,5);
  String info=gap?"Review  "+marked+"    /    Ledger less member cash   ₹ "+num(difference)+"    /    Historical totals retained.":
   "Member cash matches ledger collections. Donated packs are excluded from cash.";
  left(info,37,y+19,766,12,gap?ALERT:TEAL,true);
 }
