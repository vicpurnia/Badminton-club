 private void checks29(String month){
  background(()->{
   requireImportedLedger();
   Review29.Month review=database.runInTransaction((Callable<Review29.Month>)()->new Review29.Month(database.dao(),month,java.time.YearMonth.now()));
   String local=Safety25.privateStatus(this,database,System.currentTimeMillis());
   postRecoveryUi(()->{
    if(!reportMonth.equals(month))return;
    LinearLayout body=col();pad(body,14,12);body.setTag("check:body");
    body.addView(text(review.status(),18,DARK,true));gap(body,6);
    body.addView(text((review.closed?"Closed":"Open")+"   ·   Review only. No cash or month status changes here.",14,GRAY,false));
    ReportMath.Result row=review.result;
    reviewRow25(body,"1   Cash and member entries","Ledger "+rupee(row.collections)+"   ·   Members "+rupee(row.memberEntries)+
     "\nDifference "+rupee(row.difference)+"   ·   Closing "+rupee(row.closing));
    reviewRow25(body,"2   Check payments",review.eligible?
     "Assessed dues "+rupee(review.outstanding)+"\n"+(review.pending.isEmpty()?"No assessed shortfalls.":String.join("\n",review.pending))+
     (review.unknown.isEmpty()?"":"\nNo fee rate · "+String.join(", ",review.unknown))+
     "\nA gap in the records alone does not prove nonpayment.":"Future fees are excluded.");
    reviewRow25(body,"3   Receipt checks","Possible duplicate receipts · "+review.possible+"\nMissing or approximate dates · "+review.undated);
    reviewRow25(body,"4   Expenses and shuttle count","Expense entries "+rupee(review.expenses)+"   ·   Ledger "+rupee(row.expenses)+
     "\nShuttles used · "+(review.usageLogged?String.valueOf(review.used):"No log. Check the count."));
    reviewRow25(body,"5   Historical differences through "+month,review.flags.isEmpty()?"No differences recorded.":
     String.join("\n",review.flags)+"\nRecorded controls are preserved. Do not add a balancing payment.");
    reviewRow25(body,"6   Backup status",local+(review.capacity.isEmpty()?"":"\n"+review.capacity));
    for(String line:new String[]{"Checked receipt and expense evidence","Checked physical shuttle count","Compared a separate backup"}){
     CheckBox box=new CheckBox(this);box.setText(line);box.setSaveEnabled(false);box.setTextColor(DARK);body.addView(box,fill());
    }
    body.addView(text("Ticks are for this review only. Recheck if the ledger changes.",13,GRAY,false));
    ScrollView scroll=new ScrollView(this);scroll.addView(body);
    new AlertDialog.Builder(this).setTitle("Month-end checklist · "+month).setView(scroll)
     .setNegativeButton("Close",null).setPositiveButton("Financial review",(d,w)->openMonthEndReview(month)).show();
   });
  });
 }
