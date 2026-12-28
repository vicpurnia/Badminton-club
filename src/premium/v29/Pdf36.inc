 File compact36(Context ctx,LedgerDao dao,Member member,Contribution selected,boolean copy,int months,boolean dates,boolean balance,java.time.LocalDate today)throws Exception{
  Receipt36 r=new Receipt36(dao,member,selected,months,dates,today);
  LedgerMeta meta=dao.meta();PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page pg=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
   try{
    portrait(pg);box(0,0,595,117,NAVY,0);
    left(meta.club,28,36,363,14,WHITE,true);right(copy?"REISSUED   /   PRIVATE":"PRIVATE",564,36,168,11,WHITE);
    left("Payment receipt",27,87,322,29,WHITE,true);right(r.reference,564,84,193,16,WHITE);
    left(member.name,28,159,539,22,INK,true);
    left("Received   "+r.date+"    /    "+r.method,28,186,539,14,MUTED,false);
    int accent=r.original==r.net?TEAL:ALERT;
    box(26,207,543,76,r.original==r.net?0xffdff6ed:0xffffecdf,8);
    left(r.net==0?"VOID":r.net==r.original?"THIS PAYMENT":"CORRECTED PAYMENT",42,240,228,14,accent,true);
    left(r.original==r.net?"Net cash   /   INR":"Original   ₹ "+num(r.original),42,264,230,13,INK,false);
    right("₹ "+num(r.net),550,257,266,31,accent);
    left("FEE ALLOCATION",28,316,258,12,BLUE,true);
    right("ORIGINAL",382,316,111,11,MUTED);right("NET   /   INR",553,316,144,11,MUTED);
    int stride=Math.min(31,168/r.parts.size());
    for(int i=0;i<r.parts.size();i++){
     Contribution item=r.parts.get(i);float y=325+i*stride,baseline=y+stride*.5f+4;
     boolean changed=r.amounts[i]!=item.amount;
     box(26,y,543,stride-1,changed?0xffffecdf:LIGHT,2);
     left(YearMonth.parse(item.feeMonth).format(Period289.LABEL)+(changed?"   ·   Revised":""),40,baseline,201,Math.min(14,stride-3),INK,true);
     right(num(item.amount),382,baseline,132,Math.min(14,stride-3),MUTED);
     right(num(r.amounts[i]),553,baseline,150,Math.min(14,stride-3),changed?ALERT:TEAL);
    }
    int top=Math.min(511,350+stride*r.parts.size());
    if(months!=0){
     left(months+"-month history",28,top,211,16,NAVY,true);
     right("Period total   ₹ "+num(r.total),561,top,313,16,TEAL);
     left(r.scope,28,top+21,536,12,MUTED,false);
     int cols=r.history.size()>8?5:4,i=0;
     float w=543f/cols;
     for(Map.Entry<YearMonth,Long> e:r.history.entrySet()){
      float x=26+(i%cols)*w,y=top+31+(i/cols)*40;
      box(x,y,w-4,37,LIGHT,4);
      left(e.getKey().format(Period289.LABEL),x+8,y+14,w-18,11,MUTED,false);
      right(num(e.getValue()),x+w-12,y+30,w-20,13,INK);i++;
     }
     left(dates?"Exact dates only. Advances count when paid. First and last months may be partial.":"Only allocated cash is included. An advance appears in its fee month.",28,top+168,543,11,MUTED,false);
     left("Period totals include qualifying payments once. Do not add the receipt again.",28,top+185,543,11,MUTED,false);
    }
    if(balance){
     YearMonth last=Rules2820.until(YearMonth.parse(r.parts.get(r.parts.size()-1).feeMonth),YearMonth.from(today));
     if(last.isBefore(YearMonth.parse(meta.openingMonth)))throw new IOException("No assessment available. Clear the balance option.");
     List<Contribution> entries=dao.contributions();
     PremiumV26State.FeeSummary fees=PremiumV26State.feeSummary(meta.inventoryStockJson,member.id,meta.openingMonth,last.toString(),entries);
     long advance=advances26(meta,entries,last).getOrDefault(member.id,0L);
     box(26,715,543,63,NAVY,7);
     left("Dues through "+last,41,737,247,12,WHITE,true);right("Advance after "+last,552,737,245,12,WHITE);
     left(fees.configuredMonths==0?"Unassessed":"₹ "+num(fees.arrears),41,762,246,17,WHITE,true);
     right("₹ "+num(advance),552,762,244,17,WHITE);
     left("Months without rates excluded   "+fees.unconfiguredMonths,28,800,530,11,MUTED,false);
    }
    left("Use the receipt number to find the full ledger entry. Sharing records no new cash.",28,823,540,11,MUTED,false);
   }finally{doc.finishPage(pg);}
   return save(ctx,doc,"Receipt_"+r.reference+"_",1);
  }finally{doc.close();}
 }
