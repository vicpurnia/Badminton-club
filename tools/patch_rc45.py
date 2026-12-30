from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(old,new):
 global s
 assert s.count(old)==1,(old,s.count(old))
 s=s.replace(old,new)
# Reuse the same checked snapshot across the readiness screen. Never hold a Room
# transaction while waiting for external storage. Keep the standalone checker.
p=app/"Safety25.java";s=p.read_text()
key=' static String privateStatus(Context ctx,LedgerDatabase db,long now){'
change(key,key+'''
  return privateStatus(ctx,db,now,null);
 }
 static String privateStatus(Context ctx,LedgerDatabase db,long now,MigrationCodec.Preview snapshot){''')
change('MigrationCodec.Preview current=MigrationCodec.inspect(MigrationCodec.exportVerified(db));',
 'MigrationCodec.Preview current=snapshot!=null?snapshot:MigrationCodec.inspect(MigrationCodec.exportVerified(db));')
p.write_text(s)
p=app/"MainActivity.java";s=p.read_text()
i=s.index(' private void readiness25(){')
j=s.index('    dlg.show();',i)
before,after=s[:i],s[j:];s=s[i:j]
key='   MigrationCodec.Preview snapshot=MigrationCodec.inspect(MigrationCodec.exportVerified(database));'
change(key,'')
change('   String local=Safety25.privateStatus(this,database,now)',key+'''
   String local=Safety25.privateStatus(this,database,now,snapshot)''')
change('Pilot checks cover this sample ledger only.', 'Checks apply to this installation only.')
change('    reviewRow25(body,"Device checks pending",','    reviewRow25(body,"Device checklist",')
s=before+s+after
p.write_text(s)
# The RC40 classic PDF, database, migration and signing sources are outside this patch.
