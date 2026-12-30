from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(old,new):
 global s
 assert s.count(old)==1,(old,s.count(old))
 s=s.replace(old,new)
shutil.copyfile(src/"Trend44.java",app/"Trend44.java")
p=app/"Year35.java";s=p.read_text()
change(' final String club;', ' final List<ReportMath.Result> timeline;\n final List<Expense> expenses;\n final String club;')
change('  for(ReportMath.Result r:ReportMath.monthly(dao,chosen.toString())){','  timeline=ReportMath.monthly(dao,chosen.toString());\n  for(ReportMath.Result r:timeline){')
change('  for(Expense e:dao.expenses())if(e.month.compareTo(first','  expenses=dao.expenses();\n  for(Expense e:expenses)if(e.month.compareTo(first')
p.write_text(s)
p=app/"Period39.java";s=p.read_text()
change(' final Year35 y;', ' final Year35 y;\n final Trend44 trend;')
change('  List<StockUsage> logs=dao.stockUsages();','  trend=new Trend44(y,kind,y.timeline,y.expenses);\n  List<StockUsage> logs=dao.stockUsages();')
change('end.toString(),dao.expenses(),dao.contributions(),logs','end.toString(),y.expenses,dao.contributions(),logs')
p.write_text(s)
p=app/"ClubPdf289.java";s=p.read_text()
key=' File premium39(Context ctx,Period39 report,int days)throws Exception{'
change(key,key+'''
  return premium44(ctx,report,days,false);
 }
 File premium44(Context ctx,Period39 report,int days,boolean compare)throws Exception{''')
change('   return save(ctx,doc,"Club_finances_",1);','''   if(compare)trends44(doc,report);
   return save(ctx,doc,compare?"Club_trends_":"Club_finances_",compare?2:1);''')
p.write_text(s[:s.rindex('}')]+(src/'Pdf44.inc').read_text()+'}\n')
p=app/"MainActivity.java";s=p.read_text()
key='    String[] names={"Preview PDF","Save PDF to device","Keep in report archive"};'
change(key,'''    CheckBox graph44=new CheckBox(this);graph44.setTag("report:graph44");graph44.setSaveEnabled(false);
    graph44.setText("Add spending trends & shuttle cost page");graph44.setTextColor(DARK);
'''+key)
change('      RunnablePdf render=()->new ClubPdf289().premium39(this,data,count);','''      boolean compare44=graph44.isChecked();
      RunnablePdf render=()->new ClubPdf289().premium44(this,data,count,compare44);''')
change('    body.addView(text("Archived PDFs keep','    body.addView(graph44,fill());\n    body.addView(text("Archived PDFs keep')
change('Reports39.store(Reports39.dir(this),data,f);','Reports39.store(Reports39.dir(this),data,f,compare44);')
change('Type or end month · 2026-12','Type, trends, end month or saved date')
p.write_text(s)
p=app/"Reports39.java";s=p.read_text()
change('   label=Period39.NAMES[type]', '''   boolean trends=f.getName().endsWith("_trend.pdf");
   label=(trends?"Trends · ":"")+Period39.NAMES[type]''')
change('   key=(end+" "+Period39.NAMES[type]', '''   key=((trends?"trends ":"summary ")+stamp+" "+end+" "+Period39.NAMES[type]''')
change('[0-9a-f]{64}', '[0-9a-f]{64}(_trend)?')
key=' static synchronized Entry store(File dir,Period39 report,File pdf)throws Exception{'
change(key,key+'''
  return store(dir,report,pdf,false);
 }
 static synchronized Entry store(File dir,Period39 report,File pdf,boolean trends)throws Exception{''')
change('+"_"+hash+".pdf"','+"_"+hash+(trends?"_trend":"")+".pdf"')
p.write_text(s)
