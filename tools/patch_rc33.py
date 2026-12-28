from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
for item in ['Finance33.java','Archive33.java']:shutil.copyfile(src/item,app/item)
p=app/'MainActivity.java';s=p.read_text()
change('rows.size()-6','rows.size()-12')
change('spending · up to 6 months','spending · up to 12 months')
change('    sectionHeading("Backup health",','''    Button dashboard33=button("12-month dashboard",()->finance33(period));dashboard33.setSingleLine(false);
    dashboard33.setTag("home:finance33");content.addView(dashboard33,fill());gap(content,14);
    sectionHeading("Backup health",''')
change('    Button checks=secondaryButton("Month-end checklist",','''    Button audit33=secondaryButton("Check all private backups",this::archive33);audit33.setSingleLine(false);
    audit33.setTag("home:archive33");content.addView(audit33,fill());gap(content,8);
    Button checks=secondaryButton("Month-end checklist",''')
change('    String supply28=Club28.forecast(','''    notice("Next shuttle purchase",Finance33.order(java.time.LocalDate.now(),java.time.YearMonth.parse(selected),
     stockPosition==null?null:Long.valueOf(stockPosition.remainingShuttles),reorderAt,usage289));
    String supply28=Club28.forecast(''')
change('  reportTile("▤","Monthly club summary PDF",','''  reportTile("▤","Monthly bulletin PDF","Share one page of club totals without individual transactions",()->bulletin33(reportMonth));
  reportTile("◷","12-month dashboard","Compare quarters and years, review spending and plan shuttle purchases",()->finance33(reportMonth));
  reportTile("▤","Monthly club summary PDF",''')
p.write_text(s[:s.rindex('}')]+(src/'Ui33.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
p.write_text(s[:s.rindex('}')]+(src/'Pdf33.inc').read_text()+'}\n')
