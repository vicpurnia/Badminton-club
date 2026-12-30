from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(old,new):
 global s
 assert s.count(old)==1,(old,s.count(old))
 s=s.replace(old,new)
shutil.copyfile(src/"Backup41.java",app/"Backup41.java")
p=app/"MainActivity.java"
s=p.read_text()
key="super.onActivityResult(req,resultCode,data);"
change(key,key+"""
   if(req==CHECK_JSON41){
    if(resultCode==RESULT_OK&&data!=null)check41(data.getData());
    return;
   }""")
change('    reviewRow25(body,"Current ledger",ledger);','    health41(body,local,external,externalFile);\n    reviewRow25(body,"Current ledger",ledger);')
change('    Button readiness=secondaryButton("Release readiness",this::readiness25);','''    Button readiness=secondaryButton("Release readiness · backup health",this::readiness25);
    readiness.setSingleLine(false);''')
p.write_text(s[:s.rindex('}')]+(src/'Ui41.inc').read_text()+'}\n')
