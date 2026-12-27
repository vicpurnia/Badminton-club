 private Preview2815 viewer2815;
 private void receiptOptions(Member member,String anchor,String filename,RunnablePdf original,boolean legacy){
  if(isFinishing()||isDestroyed())return;
  java.time.YearMonth end=java.time.YearMonth.parse(anchor);
  CheckBox include=new CheckBox(this);
  include.setText("Include this member’s payment history");
  include.setChecked(false);include.setSaveEnabled(false);include.setTag("receipt:history");
  include.setTextColor(DARK);include.setMinHeight(dp(48));
  LinearLayout body=col();pad(body,20,12);
  body.addView(text(member.name,17,DARK,true));gap(body,9);
  body.addView(text(legacy?"Grouped historical statement. History ends at the selected reporting month.":"Receipt only by default. History adds a private page ending at the receipt’s fee month.",14,GRAY,false));
  gap(body,10);body.addView(include);
  RadioGroup sizes=new RadioGroup(this);sizes.setOrientation(LinearLayout.HORIZONTAL);
  for(int n:new int[]{3,6,12}){
   RadioButton b=new RadioButton(this);b.setId(View.generateViewId());b.setTag(n);b.setText(n+" mo");
   b.setTextColor(DARK);b.setSaveEnabled(false);sizes.addView(b,new RadioGroup.LayoutParams(0,-2,1));
   if(n==6)sizes.check(b.getId());
  }
  TextView dates=text("",14,DARK,true);
  Runnable update=()->{
   int n=(int)sizes.findViewById(sizes.getCheckedRadioButtonId()).getTag();
   dates.setText(end.minusMonths(n-1).format(Period289.LABEL)+" – "+end.format(Period289.LABEL));
  };
  update.run();sizes.setOnCheckedChangeListener((g,i)->{if(i!=-1)update.run();});
  sizes.setVisibility(View.GONE);dates.setVisibility(View.GONE);
  include.setOnCheckedChangeListener((b,v)->{sizes.setVisibility(v?View.VISIBLE:View.GONE);dates.setVisibility(sizes.getVisibility());});
  body.addView(sizes);body.addView(dates);
  body.addView(text("Net cash by fee month. Grouped amounts are never split. Check the recipient before sending.",13,GRAY,false));
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  new AlertDialog.Builder(this).setTitle(legacy?"Share statement":"Share receipt")
   .setView(scroll).setNegativeButton("Cancel",null)
   .setPositiveButton("Preview & share",(d,w)->{
    int size=include.isChecked()?(int)sizes.findViewById(sizes.getCheckedRadioButtonId()).getTag():0;
    previewPdf(()->database.runInTransaction((java.util.concurrent.Callable<File>)()->{
     File base=original.make();if(size==0)return base;
     try{return new ClubPdf289().attach(this,database.dao(),member,anchor,base,size);}
     finally{base.delete();}
    }));
   }).show();
 }
 private void premiumReport(int span){premiumReport(span,false);}
 private void premiumReport(int span,boolean fiscal){
  Period289 period=new Period289(reportMonth,span,fiscal);
  String fname="Badminton_"+(fiscal?"Financial_Year":span==1?"Monthly":span==3?"Quarterly":"Annual")+"_"+period.last+".pdf";
  RunnablePdf render=()->database.runInTransaction((java.util.concurrent.Callable<File>)()->
   new ClubPdf289().report(this,database.dao(),period));
  new AlertDialog.Builder(this).setTitle(period.title+"\n"+period.first.format(Period289.LABEL)+" – "+period.last.format(Period289.LABEL))
   .setItems(new String[]{"Preview PDF","Save PDF to phone","Share club PDF · all members"},(d,i)->{
    if(i==0)previewPdf(render);else if(i==1)savePdf(fname,render);else sharePdf(fname,render);
   }).setNegativeButton("Cancel",null).show();
 }
 private void basis2815(String month,Member member){
  java.time.YearMonth at=java.time.YearMonth.parse(month);
  new AlertDialog.Builder(this).setTitle(member==null?"Review year containing "+month:"Payments through "+month)
   .setItems(new String[]{"Calendar year · Jan–Dec "+at.getYear(),"Financial year · Apr–Mar "+Period289.yearLabel(Period289.yearStart(at,true),true)},(d,i)->background(()->{
    if(member!=null){
     Accounts2815.Statement a=database.runInTransaction((java.util.concurrent.Callable<Accounts2815.Statement>)()->
      new Accounts2815.Statement(database.dao(),member,at,i==1));
     postRecoveryUi(()->calendar2815(a));
    }else{
     Accounts2815.YearReview r=database.runInTransaction((java.util.concurrent.Callable<Accounts2815.YearReview>)()->
      new Accounts2815.YearReview(database.dao(),at,i==1));
     postRecoveryUi(()->review2815(r));
    }
   })).setNegativeButton("Cancel",null).show();
 }
 private void calendar2815(Accounts2815.Statement a){
  LinearLayout body=col();pad(body,14,10);
  body.addView(text(a.title+" · through "+a.through.format(Period289.LABEL),15,DARK,true));
  body.addView(text("Received ₹"+ClubPdf289.num(a.cash)+" · Dues ₹"+ClubPdf289.num(a.dues)+"\nWaived ₹"+ClubPdf289.num(a.waived)+" · Donated packs "+a.donated,14,DARK,false));
  if(a.unknown>0)body.addView(text(a.unknown+" months have no fee set. Dues cover configured months only.",13,GRAY,false));
  for(int i=0;i<12;i+=2){
   gap(body,5);LinearLayout row=new LinearLayout(this);
   for(int j=i;j<i+2;j++){
    Accounts2815.Line l=a.lines.get(j);
    TextView tile=text(l.month.format(Period289.LABEL)+"\n"+l.status+
     (l.status.equals("Later")||l.status.equals("No data")?"":"\n₹"+ClubPdf289.num(l.paid)+" paid"+(l.due>0?"\n₹"+ClubPdf289.num(l.due)+" due":"")+(l.packs>0?"\n"+l.packs+" packs":"")),
     13,ClubPdf289.statusInk(l.status),true);
    tile.setBackgroundColor(0xfff2f5fa);tile.setPadding(dp(8),dp(8),dp(8),dp(8));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(3,0,3,0);row.addView(tile,lp);
   }
   body.addView(row);
  }
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  RunnablePdf pdf=()->new ClubPdf289().statement(this,a);
  new AlertDialog.Builder(this).setTitle(a.name).setView(scroll).setNegativeButton("Close",null)
   .setNeutralButton("Save PDF",(d,w)->savePdf("Member_Statement_"+a.first+"_"+a.through+".pdf",pdf))
   .setPositiveButton("Preview & share",(d,w)->previewPdf(pdf)).show();
 }
 private void review2815(Accounts2815.YearReview r){
  LinearLayout body=col();pad(body,18,10);
  body.addView(text(r.start+" – "+r.end+"  ·  "+r.open.size()+" open months",16,DARK,true));
  body.addView(text("Opening   ₹"+ClubPdf289.num(r.opening)+"\nOfficial receipts   ₹"+ClubPdf289.num(r.received)+"\nMember cash   ₹"+ClubPdf289.num(r.memberCash)+"\nExpenses   ₹"+ClubPdf289.num(r.spent)+"\nClosing   ₹"+ClubPdf289.num(r.closing)+"\nNext opening verified   ₹"+ClubPdf289.num(r.carry),15,DARK,false));
  for(ReportMath.Result m:r.months)body.addView(text(m.month+"  ·  ₹"+ClubPdf289.num(m.closing)+(r.open.contains(m.month)?"  open":"  locked"),13,GRAY,false));
  CheckBox accept=new CheckBox(this);accept.setSaveEnabled(false);accept.setText("I reviewed the differences. Preserve them as recorded.");
  if(!r.flags.isEmpty()){
   body.addView(text("Official less member cash\n"+android.text.TextUtils.join("\n",r.flags),14,0xff983c20,true));
   body.addView(accept);
  }
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Year-end review").setView(scroll).setNegativeButton("Back",null);
  if(r.eligible(java.time.YearMonth.now())){
   body.addView(text("Lock all open months in this year. Months shared with another reporting year are locked there too. No cash entry will be added.",14,DARK,true));
   EditText reason=new EditText(this);reason.setHint("Audit reason · 8–150 characters");body.addView(reason);
   b.setPositiveButton("Review locks",(d,w)->{
    String note=reason.getText().toString().trim();boolean ok=accept.isChecked();
    if(note.length()<8||note.length()>150||(!r.flags.isEmpty()&&!ok)){
     Toast.makeText(this,"Enter a valid reason and acknowledge any differences.",Toast.LENGTH_LONG).show();return;}
    new AlertDialog.Builder(this).setTitle("Lock "+r.open.size()+" months?").setMessage(android.text.TextUtils.join(", ",r.open)+"\n"+note)
     .setNegativeButton("Cancel",null).setPositiveButton("Lock months",(dd,ww)->background(()->{
      database.runInTransaction(()->{r.commit(database.dao(),note,ok,java.time.YearMonth.now());});
      BackupGuardian.save(this,database,"year-close",true);warnOnBackupFailure();
      postRecoveryUi(()->Toast.makeText(this,"Year locked. Opening balance verified.",Toast.LENGTH_LONG).show());
     })).show();
   });
  }else body.addView(text(r.open.isEmpty()?"All months are locked.":"Closing becomes available after the last month ends. Future months are provisional.",14,DARK,true));
  b.show();
 }
 private void backupReminder2815(){
  boolean folder=BackupGuardian.folderSelected(this);
  long saved=getSharedPreferences("vinayak_badminton_backup_guardian",MODE_PRIVATE).getLong("last_external_backup_ms",0L);
  if(!folder||!BackupGuardian.lastError(this).isEmpty()||Period289.remind(System.currentTimeMillis(),saved,7)){
   notice("Backup reminder",folder?"Your external backup needs attention. Save a verified copy now.":"Choose a private folder to keep a recovery copy outside this app.");
   if(!folder)content.addView(secondaryButton("Choose backup folder",this::pickBackupFolder),fill());
  }
 }
