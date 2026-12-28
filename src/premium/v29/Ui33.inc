 private void archive33(){
  background(()->{
   requireImportedLedger();
   String report=Archive33.review(this,new File(getFilesDir(),"verified_backups"),database);
   postRecoveryUi(()->{
    ScrollView scroll=new ScrollView(this);TextView message=text(report,14,DARK,false);pad(message,17,14);
    message.setTag("archive:report");scroll.addView(message);
    new AlertDialog.Builder(this).setTitle("Private recovery review").setView(scroll).setNegativeButton("Close",null).show();
   });
  });
 }
 private void bulletin33(String month){
  RunnablePdf render=()->database.runInTransaction((Callable<File>)()->new ClubPdf289().bulletin33(this,database.dao(),month));
  new AlertDialog.Builder(this).setTitle("Monthly club bulletin")
   .setMessage(month+" · One A4 page with club balances and spending. No individual payments or names. Check the group before sharing.")
   .setNegativeButton("Cancel",null).setNeutralButton("Save PDF",(d,w)->savePdf("Club_bulletin_"+month+".pdf",render))
   .setPositiveButton("Preview",(d,w)->previewPdf(render,"Club bulletin","")).show();
 }
 private void chart33(LinearLayout parent,String title,long amount,long scale,int color){
  parent.addView(text(title,14,color,true));LinearLayout track=row();track.setWeightSum(1f);track.setBackgroundColor(LIGHT);
  View bar=new View(this);bar.setBackgroundColor(color);
  track.addView(bar,new LinearLayout.LayoutParams(0,dp(6),Math.max(0f,(float)amount/scale)));parent.addView(track,fill());gap(parent,7);
 }
 private void finance33(String month){
  background(()->{
   requireImportedLedger();
   java.time.YearMonth end=java.time.YearMonth.parse(month);
   Map<java.time.YearMonth,Finance33.Cash> rows=new HashMap<>();
   Map<String,Long> used=new HashMap<>();
   String order=database.runInTransaction((Callable<String>)()->{
    LedgerDao dao=database.dao();
    for(ReportMath.Result r:ReportMath.monthly(dao,month))rows.put(java.time.YearMonth.parse(r.month),new Finance33.Cash(r.collections,r.expenses));
    List<StockUsage> logs=dao.stockUsages();for(StockUsage u:logs)used.merge(u.month,(long)u.shuttles,Math::addExact);
    String inventory=dao.meta().inventoryStockJson;
    StockReconciliationV257.Position pos=InventoryCheckpoint.read(inventory)==null?null:
     StockReconciliationV257.calculate(inventory,month,dao.expenses(),dao.contributions(),logs);
    return Finance33.order(java.time.LocalDate.now(),end,pos==null?null:Long.valueOf(pos.remainingShuttles),PremiumV26State.reorderThreshold(inventory),used);
   });
   Finance33.Comparison[] comparisons={new Finance33.Comparison(rows,end,3,1),new Finance33.Comparison(rows,end,12,1),new Finance33.Comparison(rows,end,12,4)};
   postRecoveryUi(()->{
    if(!month.equals(reportMonth))return;
    LinearLayout body=col();pad(body,16,12);body.setTag("finance:body");
    String[] titles={"Quarter to date","Calendar year to date","April financial year to date"};
    for(int i=0;i<3;i++){
     body.addView(text(titles[i],17,DARK,true));
     TextView summary=text(comparisons[i].summary(),14,DARK,false);summary.setTag("finance:compare"+i);body.addView(summary);gap(body,14);
    }
    body.addView(text("Next shuttle purchase",17,DARK,true));body.addView(text(order,14,DARK,false));gap(body,14);
    body.addView(text("12 months through "+month,17,DARK,true));
    body.addView(text("Cash and costs use one scale. Shuttle use has its own scale. Open months can still change.",13,GRAY,false));
    long cash=1,units=1;
    for(int i=0;i<12;i++){
     java.time.YearMonth m=end.minusMonths(i);Finance33.Cash r=rows.get(m);
     if(r!=null)cash=Math.max(cash,Math.max(r.income,r.spent));units=Math.max(units,used.getOrDefault(m.toString(),0L));
    }
    for(int i=0;i<12;i++){
     java.time.YearMonth m=end.minusMonths(i);Finance33.Cash r=rows.get(m);gap(body,12);
     TextView title=text(m.format(Period289.LABEL)+" · "+(r==null?"No ledger data":Finance33.balance(r.net())),15,DARK,true);
     title.setTag("finance:month"+i);body.addView(title);gap(body,5);
     if(r!=null){
      chart33(body,"Collected "+rupee(r.income),r.income,cash,GREEN);
      chart33(body,"Spent "+rupee(r.spent),r.spent,cash,0xff9a491e);
     }
     Long count=used.get(m.toString());
     if(count==null)body.addView(text("No shuttle log",13,GRAY,false));
     else chart33(body,"Shuttles used "+count,count,units,0xff315dcc);
    }
    ScrollView scroll=new ScrollView(this);scroll.addView(body);scroll.setTag("finance:scroll");
    AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
    Button send=button("Monthly bulletin PDF",()->{dialog.dismiss();bulletin33(month);});
    send.setTag("finance:pdf");send.setSingleLine(false);body.addView(send,0,fill());gap(body,12);dialog.show();
   });
  });
 }
