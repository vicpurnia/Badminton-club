 File bulletin33(Context ctx,LedgerDao dao,String month)throws Exception{
  List<ReportMath.Result> rows=ReportMath.monthly(dao,month);
  if(rows.isEmpty()||!month.equals(rows.get(rows.size()-1).month))throw new IOException("Select a ledger month.");
  ReportMath.Result r=rows.get(rows.size()-1);
  long cost=0,bought=0,gifts=0,used=0;boolean logged=false;
  for(Expense e:dao.expenses())if(month.equals(e.month)&&e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
   bought=Math.addExact(bought,e.quantity);cost=Math.addExact(cost,e.amount);
  }
  for(StockUsage u:dao.stockUsages())if(month.equals(u.month)){logged=true;used=Math.addExact(used,u.shuttles);}
  for(Contribution g:dao.contributions())if(month.equals(g.feeMonth)&&"packs".equals(g.kind))gifts=Math.addExact(gifts,g.amount);
  int start=Math.max(0,rows.size()-6);long peak=1;
  for(int i=start;i<rows.size();i++)peak=Math.max(peak,Math.max(rows.get(i).collections,rows.get(i).expenses));
  long net=Math.subtractExact(r.collections,r.expenses);
  PdfDocument doc=new PdfDocument();
  try{
   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(842,595,1).create());
   try{
    landscape(page);box(0,0,842,70,NAVY,0);
    left(dao.meta().club,25,24,530,12,WHITE,true);left("Monthly club bulletin",25,54,510,24,WHITE,true);
    right(YearMonth.parse(month).format(Period289.LABEL),812,47,262,20,WHITE);
    card(25,"OPENING",r.opening,NAVY);card(225,"COLLECTIONS",r.collections,TEAL);
    card(425,"EXPENDITURE",r.expenses,ALERT);card(625,"CLOSING",r.closing,r.closing<0?ALERT:BLUE);
    box(25,162,790,74,net<0?0xfffde9db:0xffdcf6ef,8);
    left("NET MOVEMENT",42,185,345,11,NAVY,true);
    left(Finance33.balance(net),42,218,355,22,net<0?ALERT:TEAL,true);
    left("COLLECTIONS VS PRIOR MONTH",420,185,368,11,NAVY,true);
    ReportMath.Result prior=rows.size()<2?null:rows.get(rows.size()-2);
    String change=prior==null||!YearMonth.parse(month).minusMonths(1).toString().equals(prior.month)?
     "No prior month":Fees32.change(prior.collections,r.collections);
    left(change,420,216,370,18,NAVY,true);
    box(25,251,458,282,LIGHT,8);left("Cash by fee month",42,281,238,17,NAVY,true);
    left("In",288,281,76,12,TEAL,true);left("Out",382,281,81,12,ALERT,true);
    for(int i=start;i<rows.size();i++){
     ReportMath.Result row=rows.get(i);int y=310+35*(i-start);
     left(row.month,42,y+4,66,12,INK,true);
     long[] values={row.collections,row.expenses};
     for(int j=0;j<2;j++){
      int tint=j==0?TEAL:ALERT;float w=142f*Math.max(0,values[j])/peak;
      box(113,y-9+10*j,142,6,0xffdbe4ef,2);if(w>0)box(113,y-9+10*j,w,6,tint,2);
      right(num(values[j]),359+104*j,y+4,96,13,tint);
     }
    }
    left("INR   /   Up to six months on the same scale",42,519,411,11,MUTED,false);
    box(498,251,317,282,0xffe8edff,8);left("Club activity",516,281,280,17,NAVY,true);
    String[] names={"Shuttle spending","Other expenses","Packs bought","Packs donated","Shuttles used"};
    String[] vals={"₹ "+num(cost),"₹ "+num(Math.subtractExact(r.expenses,cost)),num(bought),num(gifts),logged?num(used):"No log"};
    for(int j=0;j<5;j++){left(names[j],516,319+37*j,136,13,NAVY,false);right(vals[j],797,319+37*j,138,14,BLUE);}
    left("Donations in packs are excluded from cash.",516,519,278,11,MUTED,false);
    gap26(r.difference,r.difference==0?0:1,month,550);
   }finally{doc.finishPage(page);}
   return save(ctx,doc,"Monthly_bulletin_",1);
  }finally{doc.close();}
 }
