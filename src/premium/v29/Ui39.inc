 private void periodMenu39(String month){
  LinearLayout body=col();pad(body,16,12);
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  AlertDialog choice=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
  body.addView(text("Premium reports · through "+month,18,DARK,true));
  body.addView(text("Choose a period ending in the selected reporting month. The quarter starts in January, April, July or October.",14,GRAY,false));gap(body,12);
  for(int i=0;i<4;i++){
   final int k=i;Button b=secondaryButton(Period39.NAMES[i],()->{choice.dismiss();detail39(month,k);});
   b.setSingleLine(false);b.setTag("premium39:"+i);body.addView(b,fill());gap(body,7);
  }
  Button saved=button("Search saved reports",()->{choice.dismiss();library39();});
  saved.setSingleLine(false);saved.setTag("premium39:saved");body.addView(saved,fill());choice.show();
 }
 private void detail39(String month,int kind){
  background(()->{
   Period39 data=database.runInTransaction((Callable<Period39>)()->new Period39(database.dao(),java.time.YearMonth.parse(month),kind,java.time.LocalDate.now()));
   postRecoveryUi(()->{
    LinearLayout body=col();pad(body,16,12);Year35 y=data.y;
    ScrollView scroll=new ScrollView(this);scroll.addView(body);
    AlertDialog dlg=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
    body.addView(text(Period39.NAMES[kind]+" · "+y.first+" – "+y.last,17,DARK,true));
    body.addView(text(data.coverage(),14,GRAY,false));gap(body,10);
    TextView summary=text("Opening "+rupee(y.opening)+"   ·   Closing "+rupee(y.closing)+"\nIncome "+rupee(y.income)+"   ·   Spent "+rupee(y.spent)+"\n"+y.status(),15,DARK,true);
    summary.setTag("premium39:summary");body.addView(summary);gap(body,12);
    body.addView(text(data.usageLine()+"\n"+data.projection,15,DARK,true));
    TextView limit=text("Playing days · 1–"+y.possibleDays+"\nCount each day once. Leave blank if unknown.",14,GRAY,false);
    limit.setTag("premium39:limit");limit.setSingleLine(false);body.addView(limit,fill());
    EditText days=PremiumV283Ui.field(this);days.setSaveEnabled(false);days.setTag("premium39:days");days.setHint("Days");days.setContentDescription("Playing days, 1 to "+y.possibleDays);
    days.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);body.addView(days,fill());
    String[] names={"Preview PDF","Save PDF to device","Keep in report archive"};
    for(int i=0;i<3;i++){
     final int action=i;
     Button b=secondaryButton(names[i],()->{
      int count;try{count=y.days(days.getText().toString());}catch(IllegalArgumentException e){days.setError(e.getMessage());return;}
      if(!dlg.isShowing())return;
      RunnablePdf render=()->new ClubPdf289().premium39(this,data,count);
      String label=Period39.NAMES[kind]+" · "+month;
      dlg.dismiss();
      if(action==0)previewPdf(render,label,"");
      else if(action==1)savePdf("Club_"+Period39.NAMES[kind].replace(" ","_")+"_"+month+".pdf",render);
      else background(()->{
       File f=render.make();
       try{Reports39.store(Reports39.dir(this),data,f);}
       finally{f.delete();}
       postRecoveryUi(()->{Toast.makeText(this,"Saved in report archive",Toast.LENGTH_SHORT).show();library39();});
      });
     });b.setSingleLine(false);b.setTag("premium39:action"+i);body.addView(b,fill());gap(body,8);
    }
    body.addView(text("Archived PDFs keep the figures shown here. They are private to this installation and separate from backups. Save a device copy before uninstalling.",13,GRAY,false));
    dlg.show();
   });
  });
 }
 private void library39(){
  background(()->{
   List<Reports39.Entry> files=Reports39.list(Reports39.dir(this));
   postRecoveryUi(()->{
    LinearLayout body=col();pad(body,16,10);
    ScrollView pane=new ScrollView(this);pane.addView(body);
    AlertDialog dlg=new AlertDialog.Builder(this).setView(pane).setNegativeButton("Close",null).create();
    body.addView(text("Saved reports",18,DARK,true));
    body.addView(text("These copies keep earlier figures. To include newer payments or corrections, generate a fresh report.",14,GRAY,false));
    EditText input=PremiumV283Ui.field(this);input.setSingleLine(true);input.setHint("Type or end month · 2026-12");input.setTag("archive39:query");body.addView(input,fill());
    TextView count=text("",14,GREEN,true);count.setTag("archive39:count");body.addView(count);
    LinearLayout results=col();body.addView(results,fill());int[] limit={20};
    Runnable show=new Runnable(){
     public void run(){
      results.removeAllViews();int matches=0;
      for(Reports39.Entry e:files){
       if(!e.matches(input.getText().toString()))continue;
       if(++matches>limit[0])continue;
       Button item=secondaryButton(e.label,()->{dlg.dismiss();previewPdf(()->e.preview(MainActivity.this),"Archived · "+e.label.split("\n")[0],"");});
       item.setSingleLine(false);item.setTag("archive39:"+matches);results.addView(item,fill());gap(results,6);
      }
      count.setText(files.isEmpty()?"No saved reports. Choose Keep in report archive from a premium report.":matches==1?"1 matching report":matches+" matching reports");
      if(matches>limit[0])results.addView(secondaryButton("Show more",()->{limit[0]+=20;run();}),fill());
     }
    };
    input.addTextChangedListener(new android.text.TextWatcher(){
     public void beforeTextChanged(CharSequence c,int start,int n,int after){}
     public void onTextChanged(CharSequence c,int start,int before,int n){}
     public void afterTextChanged(android.text.Editable e){limit[0]=20;show.run();}
    });show.run();dlg.show();
   });
  });
 }
