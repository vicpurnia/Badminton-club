 private void summary42(List<ReportMath.Result> rows,String display,PeriodSummary24 fees,Club28.Progress progress){
  if(rows.isEmpty())return;
  ReportMath.Result r=rows.get(rows.size()-1);
  java.time.YearMonth end=java.time.YearMonth.parse(display);
  if(!display.equals(r.month)||end.isAfter(java.time.YearMonth.now()))return;
  LinearLayout body=col();body.setTag("home:summary42");
  body.addView(text("MONTH IN REVIEW   /   "+dateLabel(display),13,GRAY,true));
  gap(body,6);body.addView(text("Closing "+rupee(r.closing),21,r.closing<0?ink2820(0xff983c20):GREEN,true));
  gap(body,10);long scale=Math.max(1,Math.max(r.collections,r.expenses));
  chart33(body,"Collected   "+rupee(r.collections),r.collections,scale,GREEN);
  chart33(body,"Spent   "+rupee(r.expenses),r.expenses,scale,ink2820(0xff983c20));
  body.addView(text("Outstanding through "+dateLabel(display)+"   ·   "+fees.dueText(),15,DARK,true));
  if(fees.unknown>0)body.addView(text(fees.unknown+" unrated member-months excluded",13,GRAY,false));
  gap(body,8);
  String plan=Outlook42.plan(rows,end,java.time.LocalDate.now(),progress.assessed);
  Button open=secondaryButton("Budget & shuttle outlook",()->outlook42(end,plan));open.setTag("home:plan42");
  open.setSingleLine(false);body.addView(open,fill());panel(content,body);
 }
 private void outlook42(java.time.YearMonth end,String plan){
  background(()->{
   String supply=database.runInTransaction((Callable<String>)()->{
    LedgerDao dao=database.dao();String raw=dao.meta().inventoryStockJson;
    List<StockUsage> logs=dao.stockUsages();Map<String,Long> used=new HashMap<>();
    for(StockUsage u:logs)used.merge(u.month,(long)u.shuttles,Math::addExact);
    StockReconciliationV257.Position p=InventoryCheckpoint.read(raw)==null||!end.equals(java.time.YearMonth.now())?null:
      StockReconciliationV257.calculate(raw,end.toString(),dao.expenses(),dao.contributions(),logs);
    return Outlook42.supply(java.time.LocalDate.now(),end,p==null?null:Long.valueOf(p.remainingShuttles),PremiumV26State.reorderThreshold(raw),used);
   });
   postRecoveryUi(()->{
    LinearLayout body=col();pad(body,16,12);body.setTag("plan42:details");
    reviewRow25(body,"Budget outlook",plan);reviewRow25(body,"Shuttle stock",supply);
    ScrollView scroll=new ScrollView(this);scroll.addView(body);
    AlertDialog dlg=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
    if(end.getMonthValue()==3||end.getMonthValue()==12){
     Button check=secondaryButton("Review year-end carry-forward",()->{
      dlg.dismiss();background(()->{
       String note=database.runInTransaction((Callable<String>)()->Outlook42.boundary(database.dao(),end));
       postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Confirm automatic opening")
        .setMessage(note+"\n\nConfirming only acknowledges this check. The ledger stays open.")
        .setNegativeButton("Cancel",null).setPositiveButton("Confirm review",(d,w)->Toast.makeText(this,"Opening reviewed",Toast.LENGTH_SHORT).show()).show());
      });
     });
     check.setTag("plan42:boundary");check.setSingleLine(false);body.addView(check,fill());
    }else body.addView(text("Choose March or December to check the next year’s opening.",13,GRAY,false));
    dlg.show();
   });
  });
 }
