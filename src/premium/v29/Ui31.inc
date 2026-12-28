 private void memberYear31(Member person){
  java.time.YearMonth at=java.time.YearMonth.parse(reportMonth);
  new AlertDialog.Builder(this).setTitle("Annual payment calendar")
   .setItems(new String[]{"January – December "+at.getYear(),"April – March "+Period289.yearLabel(Period289.yearStart(at,true),true)},
   (dlg,choice)->yearReport31(person,at,choice==1)).setNegativeButton("Cancel",null).show();
 }
 private void yearReport31(Member person,java.time.YearMonth at,boolean fiscal){
  boolean individual=person!=null;
  java.time.YearMonth start=individual?Period289.yearStart(at,fiscal):at.minusMonths(11);
  String title=individual?"Private payment calendar":"Shuttle purchases and usage";
  String info=individual?person.name+" · One member only. Check the name and period before sharing.":"Club expenses and usage. Review missing logs before estimating consumption.";
  String file=(individual?"Member_calendar_":"Shuttle_analysis_")+start+"_"+start.plusMonths(11)+".pdf";
  RunnablePdf render=()->database.runInTransaction((Callable<File>)()->{
   LedgerDao dao=database.dao();
   Year31 year=individual?Year31.member(dao,person.id,at,fiscal,java.time.YearMonth.now()):Year31.stock(dao,at);
   return new ClubPdf289().year31(this,year);
  });
  new AlertDialog.Builder(this).setTitle(title).setMessage(start.format(Period289.LABEL)+" – "+start.plusMonths(11).format(Period289.LABEL)+"\n"+info)
   .setNegativeButton("Cancel",null).setNeutralButton("Save PDF",(dlg,w)->savePdf(file,render))
   .setPositiveButton("Preview",(dlg,w)->previewPdf(render,title,"")).show();
 }
 private void quick31(Member member,Contribution payment){
  previewPdf(()->database.runInTransaction((Callable<File>)()->new ClubPdf289().compose28(this,database.dao(),
   member,payment.feeMonth,payment,null,true,0,false,"",false,null)),member.name+" · Receipt only","");
 }
 private void reminder31(Club28.Balance b,Club28.Ageing a){
  String standard=b.reminder(a.club,a.end);
  String concise="Hello "+b.name+", please check the pending fee of ₹"+Club28.indian(b.due)+" through "+a.end.format(Period289.LABEL)+". Please let us know if already paid. Thank you.";
  edit31(b.name,standard,concise);
 }
 private void edit31(String name,String initial,String shorter){
  LinearLayout body=col();pad(body,14,10);
  body.addView(text("Check the amount and choose only "+name+" as recipient.",14,DARK,true));gap(body,7);
  EditText edit=PremiumV283Ui.field(this);edit.setTag("reminder:message");edit.setText(initial);
  edit.setMinLines(3);edit.setMaxLines(9);edit.setSaveEnabled(false);body.addView(edit,fill());
  Button variant=secondaryButton("Use short reminder",()->{});variant.setTag("reminder:short");
  variant.setOnClickListener(v->{
   String old=edit.getText().toString();
   boolean reset=old.equals(shorter);
   Runnable apply=()->{edit.setText(reset?initial:shorter);variant.setText(reset?"Use short reminder":"Use detailed reminder");};
   if(reset||initial.equals(old))apply.run();
   else new AlertDialog.Builder(this).setTitle("Replace your edits?").setNegativeButton("Keep editing",null)
    .setPositiveButton("Replace draft",(dlg,w)->apply.run()).show();
  });
  body.addView(variant,fill());ScrollView pane=new ScrollView(this);pane.addView(body);
  AlertDialog draft=new AlertDialog.Builder(this).setTitle("Review reminder · "+name).setView(pane)
   .setNegativeButton("Cancel",null).setNeutralButton("Choose app",null).setPositiveButton("WhatsApp",null).show();
  for(int buttonId:new int[]{DialogInterface.BUTTON_NEUTRAL,DialogInterface.BUTTON_POSITIVE}){
   draft.getButton(buttonId).setOnClickListener(v->{
    if(edit.getText().toString().trim().isEmpty()){edit.setError("Enter a message first");return;}
    draft.dismiss();sendNote2820(edit,buttonId==DialogInterface.BUTTON_POSITIVE);
   });
  }
 }
