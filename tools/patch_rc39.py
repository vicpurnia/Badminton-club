from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
for name in ['Period39.java','Reports39.java']:shutil.copyfile(src/name,app/name)
p=app/'Year35.java';s=p.read_text()
change('YearMonth chosen,boolean fy,LocalDate today){','''YearMonth chosen,boolean fy,LocalDate today){
  this(dao,chosen,fy,today,Period289.yearStart(chosen,fy));
 }
 Year35(LedgerDao dao,YearMonth chosen,boolean fy,LocalDate today,YearMonth begin){''')
change('fiscal=fy;period=Period289.yearStart(chosen,fy);','fiscal=fy;period=begin;')
p.write_text(s)
p=app/'Insights37.java';s=p.read_text()
change('   return "Import and re-export matched', '''   String end39=new org.json.JSONObject(json).getJSONObject("summary").getString("closingMonth");
   String verified39=Period39.verifyTimeline(temp.dao(),end39,saved.closingBalance);
   return verified39+"\\nImport and re-export matched''')
p.write_text(s)
p=app/'MainActivity.java';s=p.read_text()
change('  reportTile("▤","Annual payment map"', '''  reportTile("▤","Premium financial reports","Monthly, quarterly, calendar or April year · income, expenses, fees and shuttle use",()->periodMenu39(reportMonth));
  reportTile("◷","Saved report archive","Search private PDF snapshots by reporting month or report type",this::library39);
  reportTile("▤","Annual payment map"''')
change('    Button dashboard33=button(','''    Button statement39=secondaryButton("Premium reports & archive",()->periodMenu39(period));
    statement39.setSingleLine(false);statement39.setTag("home:period39");content.addView(statement39,fill());gap(content,10);
    Button dashboard33=button(''')
change('     Insights37.stock(java.time.LocalDate.now(),end,stock37,reserve37,used);','''     Insights37.stock(java.time.LocalDate.now(),end,stock37,reserve37,used)+"\\n"+Period39.runway(java.time.LocalDate.now(),end,stock37,used);''')
change('    body.addView(text("Private · as of "+now+', '    if(!PremiumV283Ui.compact(this))body.addView(text("Private · as of "+now+')
change('setTitle("Collections & lifetime totals")','setTitle(PremiumV283Ui.compact(this)?"Collect · "+now:"Collections & lifetime totals")')
change('Optional · count distinct playing days from attendance for this period. Used for this report only.', 'Playing days · 1–"+report.possibleDays+". Count each day once. Leave blank if unknown.')
change('days.setHint("Playing days · 1–"+report.possibleDays);','days.setHint("Days");days.setContentDescription("Playing days, 1 to "+report.possibleDays);')
change('    Button review=button("Review monthly allocation"', '    future.setSingleLine(false);future.setMinHeight(dp(48));\n    Button review=button("Review monthly allocation"')
change('report.net<0?0xff9a491e:GREEN','report.net<0?ink2820(0xff983c20):GREEN')
change('TextView v=text(t.label(),15,t.active?DARK:GRAY,false);','TextView v=text(t.label(),15,t.active?DARK:GRAY,false);v.setSingleLine(false);v.setMinHeight(dp(48));')
p.write_text(s[:s.rindex('}')]+(src/'Ui39.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
p.write_text(s[:s.rindex('}')]+(src/'Pdf39.inc').read_text()+'}\n')
