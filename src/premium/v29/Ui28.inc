 private void progress28(Club28.Progress progress,String display){
  LinearLayout wrap=col();wrap.setTag("home:progress28");
  wrap.addView(text("FEE COLLECTION   /   "+dateLabel(display),12,GRAY,true));
  gap(wrap,6);wrap.addView(text(progress.label(),17,DARK,true));
  if(progress.target>0){
   ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
   bar.setMax(100);bar.setProgress(progress.percent());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
   bar.setContentDescription(progress.label());wrap.addView(bar,new LinearLayout.LayoutParams(-1,dp(18)));
  }
  wrap.addView(text("Each payment counts up to that member’s fee after waivers. Unrated members excluded · "+progress.unknown,13,GRAY,false));
  gap(wrap,8);Button open=secondaryButton("Dues by age & reminders",()->age28(display));
  open.setTag("home:age28");wrap.addView(open,fill());panel(content,wrap);
 }
 private void age28(String period){
  background(()->{
   requireImportedLedger();
   Club28.Ageing a=database.runInTransaction((Callable<Club28.Ageing>)()->new Club28.Ageing(database.dao(),period,java.time.YearMonth.now()));
   postRecoveryUi(()->{
    if(!period.equals(reportMonth))return;
    LinearLayout body=col();pad(body,18,12);body.setTag("dues:age28");
    body.addView(text(rupee(a.total)+" outstanding",20,DARK,true));
    body.addView(text("The selected fee month counts as month one. Each balance appears once. Unrated member months excluded · "+a.unrated,14,GRAY,false));
    for(int i=0;i<5;i++){
     gap(body,7);body.addView(text(Club28.AGES[i]+"    ·    "+rupee(a.amounts[i]),15,GREEN,true));
    }
    for(Club28.Balance b:a.pending){
     LinearLayout row=col();row.addView(text(b.name+"    "+rupee(b.due),16,DARK,true));
     for(int i=0;i<5;i++)if(b.amount[i]>0)row.addView(text(Club28.AGES[i]+"    ·    "+rupee(b.amount[i]),14,GRAY,false));
     if(b.active){
      Button edit=secondaryButton("Review reminder",()->note2820(b.name,b.reminder(a.club,a.end)));
      edit.setTag("dues:edit:"+b.member.id);row.addView(edit,fill());
     }else row.addView(text("Archived member",13,GRAY,false));
     gap(body,10);panel(body,row);
    }
    ScrollView pane=new ScrollView(this);pane.addView(body);
    new AlertDialog.Builder(this).setTitle("Dues through "+a.end.format(Period289.LABEL)).setView(pane).setNegativeButton("Close",null).show();
   });
  });
 }
 private void period28(Member who,String month){
  java.time.YearMonth at=java.time.YearMonth.parse(month);
  java.time.LocalDate[] dates={at.atDay(1),at.atEndOfMonth()};
  LinearLayout body=col();pad(body,18,10);
  body.addView(text("Choose actual payment dates, including both days. Unknown dates and grouped archives are excluded.",14,GRAY,false));
  for(int i=0;i<2;i++){
   final int j=i;String label=i==0?"From   ":"Through   ";
   Button select=secondaryButton(label+dates[j],()->{});
   select.setTag(i==0?"range:from":"range:to");
   select.setOnClickListener(v->{
    java.time.LocalDate dt=dates[j];
    new DatePickerDialog(this,(view,y,m,d)->{
     dates[j]=java.time.LocalDate.of(y,m+1,d);select.setText(label+dates[j]);
    },dt.getYear(),dt.getMonthValue()-1,dt.getDayOfMonth()).show();
   });
   gap(body,8);body.addView(select,fill());
  }
  ScrollView pane=new ScrollView(this);pane.addView(body);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(who.name+" · date range").setView(pane)
   .setPositiveButton("Preview",null).setNegativeButton("Cancel",null).setNeutralButton("Save PDF",null).show();
  for(int w:new int[]{DialogInterface.BUTTON_POSITIVE,DialogInterface.BUTTON_NEUTRAL})dialog.getButton(w).setOnClickListener(v->{
   java.time.LocalDate first=dates[0],last=dates[1];
   if(last.isBefore(first)){Toast.makeText(this,"End date must be on or after the start.",Toast.LENGTH_LONG).show();return;}
   dialog.dismiss();
   RunnablePdf make=()->database.runInTransaction((Callable<File>)()->new ClubPdf289().dated28(this,new Club28.Statement(database.dao(),who.id,first,last)));
   if(w==DialogInterface.BUTTON_POSITIVE)previewPdf(make,who.name+" · received payments","");
   else savePdf("Member_payments_"+first+"_"+last+".pdf",make);
  });
 }
