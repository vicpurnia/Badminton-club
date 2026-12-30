from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(old,new):
 global s
 assert s.count(old)==1,(old,s.count(old))
 s=s.replace(old,new)
shutil.copyfile(src/"Member43.java",app/"Member43.java")
p=app/"MainActivity.java";s=p.read_text()
key='    Button calendar31=secondaryButton('
change(key,'''    Button statement43=secondaryButton("Full member statement PDF",()->{memberDialog.dismiss();member43(m);});
    statement43.setSingleLine(false);statement43.setTag("wallet:statement43");body.addView(statement43,fill());gap(body,10);
'''+key)
key='if(!legacy)captions38(body,caption24,payment);'
change(key,'if(!legacy){captions38(body,caption24,payment);greeting43(body,caption24,member,payment);}')
key='      edit.setTag("dues:edit:"+b.member.id);'
change(key,'''      edit.setText("Edit WhatsApp reminder");edit.setSingleLine(false);
'''+key)
change('Has a separate payment been received?', 'Review matching receipts first. Did you receive this amount again?')
p.write_text(s[:s.rindex('}')]+(src/'Ui43.inc').read_text()+'}\n')
p=app/"ClubPdf289.java";s=p.read_text()
change('Includes payments assigned to fee months, even without an exact date.', 'Undated payments count by fee month. Received means the fee was unassessed.')
p.write_text(s[:s.rindex('}')]+(src/'Pdf43.inc').read_text()+'}\n')
