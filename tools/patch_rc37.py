from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Insights37.java',app/'Insights37.java')
p=app/'Finance33.java';s=p.read_text()
change('span!=3&&span!=12','span!=1&&span!=3&&span!=12')
change('    "\\nNow     "+balance(current.net())+"\\nPrior    "+balance(previous.net())+', '''    "\\nNow    Income ₹"+Club28.indian(current.income)+" · Spent ₹"+Club28.indian(current.spent)+"\\n"+balance(current.net())+
    "\\nPrior    Income ₹"+Club28.indian(previous.income)+" · Spent ₹"+Club28.indian(previous.spent)+"\\n"+balance(previous.net())+''')
p.write_text(s)
p=app/'Archive33.java';s=p.read_text()
change('String run=BackupRecoveryV259.dryRun(ctx,json);','String run=BackupRecoveryV259.dryRun(ctx,json)+"\\n"+Insights37.rehearsal(ctx,json);')
p.write_text(s)
p=app/'MainActivity.java';s=p.read_text()
change('bar.setProgress(progress.percent());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));','bar.setProgress(progress.percent());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(Insights37.tint(progress.percent())));')
change('  wrap.addView(text("Each payment counts', '''  if(progress.target>0)wrap.addView(text("Remaining target   "+rupee(progress.target-progress.covered),14,DARK,true));
  wrap.addView(text("Each payment counts''')
change('  reportTile("▤","Annual performance PDF"', '''  reportTile("▤","Annual payment map","Private member heatmap · calendar or April financial year",()->map37(reportMonth));
  reportTile("▤","Annual performance PDF"''')
change('   String order=database.runInTransaction', '''   String[] overview37=new String[2];
   String order=database.runInTransaction''')
change('    for(ReportMath.Result r:ReportMath.monthly(dao,month))rows.put', '''    List<ReportMath.Result> timeline37=ReportMath.monthly(dao,month);
    overview37[0]=Continuity30.carry(timeline37);overview37[1]=dao.meta().club;
    for(ReportMath.Result r:timeline37)rows.put''')
change('    return Finance33.order(java.time.LocalDate.now(),end,pos==null?null:Long.valueOf(pos.remainingShuttles),PremiumV26State.reorderThreshold(inventory),used);','''    Long stock37=pos==null?null:Long.valueOf(pos.remainingShuttles);
    long reserve37=PremiumV26State.reorderThreshold(inventory);
    return Finance33.order(java.time.LocalDate.now(),end,stock37,reserve37,used)+"\\n"+
     Insights37.stock(java.time.LocalDate.now(),end,stock37,reserve37,used);''')
change('new Finance33.Comparison(rows,end,12,4)};', 'new Finance33.Comparison(rows,end,12,4),new Finance33.Comparison(rows,end,1,1)};')
change('    for(int i=0;i<3;i++){\n     body.addView(text(titles[i]', '''    body.addView(text("Month vs previous month",17,DARK,true));
    TextView monthly37=text(comparisons[3].summary(),14,DARK,false);monthly37.setTag("finance:monthly37");body.addView(monthly37);gap(body,14);
    for(int i=0;i<3;i++){
     body.addView(text(titles[i]''')
change('    body.addView(text("Next shuttle purchase"', '''    body.addView(text("Year-end reconciliation",17,DARK,true));
    body.addView(text(overview37[0],14,DARK,false));gap(body,14);
    body.addView(text("Next shuttle purchase"''')
change('    send.setTag("finance:pdf");','''    Button compare37=secondaryButton("Period comparison PDF",()->{
     dialog.dismiss();
     previewPdf(()->new ClubPdf289().comparison37(this,overview37[1],new Finance33.Comparison[]{comparisons[3],comparisons[0],comparisons[1],comparisons[2]},overview37[0]),"Income and expenditure","");
    });
    compare37.setTag("finance:compare37");compare37.setSingleLine(false);body.addView(compare37,0,fill());
    Button map=secondaryButton("Private payment map",()->{dialog.dismiss();map37(month);});
    map.setTag("finance:map37");map.setSingleLine(false);body.addView(map,0,fill());
    send.setTag("finance:pdf");''')
p.write_text(s[:s.rindex('}')]+(src/'Ui37.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
p.write_text(s[:s.rindex('}')]+(src/'Pdf37.inc').read_text()+'}\n')
