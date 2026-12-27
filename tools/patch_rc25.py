from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
shutil.copyfile(src/"Safety25.java",app/"Safety25.java")
main=app/"MainActivity.java"
s=main.read_text()
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
s=s[:s.index(" private void privateHealth2820(){")]+(src/"Dashboard25.inc").read_text()+s[s.index(" private void safety23(){"):]
change('   PeriodSummary24 position24=', '''   String pending25=Safety25.pending(this),message25=Safety25.result(payments,pending25);
   PeriodSummary24 position24=''')
change('    LinearLayout card=col();card.setBackground(gradient(0xFF233C62,0xFF14243B,24));','''    interrupted25(pending25,message25);
    LinearLayout card=col();card.setBackground(gradient(0xFF233C62,0xFF14243B,24));''')
change('    Button safety=secondaryButton("Pre-upgrade backup checklist"', '''    Button readiness=secondaryButton("Release readiness",this::readiness25);
    readiness.setTag("home:readiness");content.addView(readiness,fill());gap(content,10);
    Button safety=secondaryButton("Pre-upgrade backup checklist"''')
change('  reportTile("✓","Pre-upgrade backup checklist",','''  reportTile("✓","Release readiness","Review payment recovery, backup age and remaining device checks",this::readiness25);
  reportTile("✓","Pre-upgrade backup checklist",''')
change('   BackupGuardian.save(this,database,"manual",true);','   BackupGuardian.save(this,database,"manual",true);privateHealth2820();')
change(' private void warnOnBackupFailure(){',' private void warnOnBackupFailure(){\n  background(this::privateHealth2820);')
change(' private void openPayment(String chosen){background(()->{requireImportedLedger();',''' private void openPayment(String chosen){background(()->{requireImportedLedger();
   if(!Safety25.pending(this).isEmpty())throw new IllegalStateException("Finish the interrupted payment review on Home first.");''')
change('    dao.insertPayment(c);\n    AuditEvent a=new AuditEvent();','''    Safety25.begin(this,submissionId);
    dao.insertPayment(c);
    AuditEvent a=new AuditEvent();''')
change('   BackupGuardian.save(this,database,"payment",true);\n   warnOnBackupFailure();\n   runOnUiThread(()->{','''   BackupGuardian.save(this,database,"payment",true);
   boolean cleared=Safety25.clear(this,submissionId);
   warnOnBackupFailure();
   postRecoveryUi(()->{
    if(!cleared){selectTab("Home");return;}''')
main.write_text(s)
print("RC25 read-only dashboard, recovery marker and freshness checks assembled.")
