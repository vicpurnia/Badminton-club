from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Year35.java',app/'Year35.java')
p=app/'MainActivity.java';s=p.read_text()
a=s.index(' private void bulletin33(String month){')
b=s.index(' private void chart33(',a)
s=s[:a]+s[b:]
change('  String message=Safety25.privateStatus(this,database,now)+"\\n"+Safety25.external(this,now);','''  String private35=Safety25.privateStatus(this,database,now),external35=Safety25.external(this,now);
  String message=Year35.health(private35,external35)+"\\n"+private35+"\\n"+external35;''')
change('    sectionHeading("Backup health",','''    Button performance=secondaryButton("Annual performance & targets",()->performance35(period,false));
    performance.setSingleLine(false);performance.setTag("home:year35");content.addView(performance,fill());gap(content,9);
    sectionHeading("Backup health",''')
change('  reportTile("▤","Monthly bulletin PDF","Share one page of club totals without individual transactions",','''  reportTile("▤","Annual performance PDF","Fee targets, income, expenses, surplus and shuttle cost per playing day",()->performance35(reportMonth,false));
  reportTile("▤","Monthly bulletin PDF","One page · totals by default, contributor names only by choice",''')
change('    send.setTag("finance:pdf");','''    Button annual35=secondaryButton("Annual performance",()->{dialog.dismiss();performance35(month,false);});
    annual35.setSingleLine(false);body.addView(annual35,0,fill());
    send.setTag("finance:pdf");''')
p.write_text(s[:s.rindex('}')]+(src/'Ui35.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
p.write_text(s[:s.rindex('}')]+(src/'Pdf35.inc').read_text()+'}\n')
