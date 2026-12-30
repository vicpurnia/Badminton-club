from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(old,new):
 global s
 assert s.count(old)==1,(old,s.count(old))
 s=s.replace(old,new)
shutil.copyfile(src/"Outlook42.java",app/"Outlook42.java")
p=app/"MainActivity.java";s=p.read_text()
key='    dues2820(dashboardMonth,display);progress28(progress,display,Fees32.compare(summaries));'
change(key,'    summary42(summaries,display,position24,progress);\n'+key)
p.write_text(s[:s.rindex('}')]+(src/'Ui42.inc').read_text()+'}\n')
