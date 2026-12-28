 private void bulletin33(String month){
  LinearLayout body=col();pad(body,16,12);
  body.addView(text(month+"   ·   One A4 landscape page. Check the recipient before sharing club finances.",14,DARK,false));
  CheckBox names=new CheckBox(this);names.setText("Include contributor names and amounts");names.setTag("bulletin:names35");
  names.setSaveEnabled(false);names.setChecked(false);names.setTextColor(DARK);names.setMinHeight(dp(48));body.addView(names,fill());
  body.addView(text("Private when ticked. Only share with authorised recipients. The named copy lists up to 100 paying members. No phone numbers or notes.",13,GRAY,false));
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  new AlertDialog.Builder(this).setTitle("Monthly club bulletin").setView(scroll)
   .setNegativeButton("Cancel",null).setNeutralButton("Save PDF",(d,w)->bulletin35(month,names.isChecked(),true))
   .setPositiveButton("Preview",(d,w)->bulletin35(month,names.isChecked(),false)).show();
 }
 private void bulletin35(String month,boolean detailed,boolean save){
  RunnablePdf render=()->database.runInTransaction((Callable<File>)()->{
   ClubPdf289 pdf=new ClubPdf289();LedgerDao dao=database.dao();
   return detailed?pdf.contributors35(this,new Year35.Roster(dao,month)):pdf.bulletin33(this,dao,month);
  });
  if(save)savePdf((detailed?"Private_contributors_":"Club_bulletin_")+month+".pdf",render);
  else previewPdf(render,detailed?"Private · member names included":"Club bulletin","");
 }
 private void performance35(String month,boolean fiscal){
  background(()->{
   requireImportedLedger();
   Year35 report=database.runInTransaction((Callable<Year35>)()->new Year35(database.dao(),java.time.YearMonth.parse(month),fiscal,java.time.LocalDate.now()));
   postRecoveryUi(()->{
    if(!month.equals(reportMonth))return;
    LinearLayout body=col();pad(body,16,12);body.setTag("year:body35");
    ScrollView scroll=new ScrollView(this);scroll.addView(body);
    AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
    body.addView(text(report.label(),17,DARK,true));gap(body,6);
    body.addView(text(Finance33.balance(report.net),20,report.net<0?0xff9a491e:GREEN,true));
    TextView status=text(report.status(),14,DARK,true);status.setTag("year:target35");body.addView(status);gap(body,7);
    body.addView(text("Income "+rupee(report.income)+"   ·   Expenses "+rupee(report.spent)+"\n"+report.notes(),13,GRAY,false));gap(body,9);
    Button toggle=secondaryButton(fiscal?"Use calendar year":"Use April financial year",()->{dialog.dismiss();performance35(month,!fiscal);});
    toggle.setTag("year:basis35");toggle.setSingleLine(false);body.addView(toggle,fill());gap(body,8);
    body.addView(text("Shuttle purchases "+rupee(report.shuttle),15,DARK,true));
    body.addView(text("Optional · count distinct playing days from attendance for this period. Used for this report only.",13,GRAY,false));
    EditText days=PremiumV283Ui.field(this);days.setSaveEnabled(false);days.setTag("year:days35");days.setHint("Playing days · 1–"+report.possibleDays);
    days.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);body.addView(days,fill());
    TextView cost=text(report.cost(0),14,DARK,true);cost.setTag("year:cost35");body.addView(cost);gap(body,10);
    days.addTextChangedListener(new android.text.TextWatcher(){
     public void beforeTextChanged(CharSequence x,int a,int b,int c){}
     public void afterTextChanged(android.text.Editable e){}
     public void onTextChanged(CharSequence x,int a,int b,int c){
      try{cost.setText(report.cost(report.days(x.toString())));}catch(IllegalArgumentException issue){cost.setText(issue.getMessage());}
     }
    });
    boolean small=PremiumV283Ui.compact(this);LinearLayout actions=small?col():row();
    for(boolean save:new boolean[]{false,true}){
     Button action=secondaryButton(save?"Save PDF":"Preview PDF",()->{
      int count;
      try{count=report.days(days.getText().toString());}catch(IllegalArgumentException issue){days.setError(issue.getMessage());return;}
      RunnablePdf render=()->new ClubPdf289().performance35(this,report,count);
      dialog.dismiss();
      if(save)savePdf("Performance_"+report.first+"_"+report.last+".pdf",render);
      else previewPdf(render,"Club performance · "+month,"");
     });
     action.setTag(save?"year:save35":"year:pdf35");action.setSingleLine(false);
     actions.addView(action,small?fill():new LinearLayout.LayoutParams(0,-2,1));
    }
    body.addView(actions,fill());gap(body,16);
    body.addView(text("Monthly performance",17,DARK,true));
    body.addView(text("Income and expenditure share a scale. Fee coverage is capped for each player. Open months may still change.",13,GRAY,false));
    for(Year35.Line l:report.lines){
     gap(body,14);TextView heading=text(dateLabel(l.cash.month)+" · "+Finance33.balance(l.net),15,DARK,true);
     heading.setTag("year:month:"+l.cash.month);body.addView(heading);gap(body,6);
     chart33(body,"Income "+rupee(l.cash.collections),l.cash.collections,report.scale,GREEN);
     chart33(body,"Spent "+rupee(l.cash.expenses),l.cash.expenses,report.scale,0xff9a491e);
     chart33(body,Finance33.balance(l.net),Math.abs(l.net),report.scale,l.net<0?0xff9a491e:0xff315dcc);
     chart33(body,l.fees.label(),l.fees.covered,Math.max(1L,l.fees.target),0xff007b69);
     body.addView(text("Target "+rupee(l.fees.target)+"   ·   Cash "+rupee(l.cash.collections)+"   ·   Unrated "+l.fees.unknown,13,GRAY,false));
    }
    dialog.show();
   });
  });
 }
