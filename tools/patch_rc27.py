from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
shutil.copyfile("src/premium/v29/Recovery27.java",app/"Recovery27.java")
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
p=app/"BackupGuardian.java"
s=p.read_text()
i=s.index('   File temp=new File(dir,name+".tmp");')
j=s.index('   p.edit().putLong(LAST_OK',i)
s=s[:i]+'''   Recovery27.publish(dest,bytes,dir.getUsableSpace(),(stream,payload)->stream.write(payload));
'''+s[j:]
change(' static String verifyLatestExternal(Context context) throws Exception {',''' static String verifyLatestExternal(Context context) throws Exception {
  return external27(context,null);
 }
 static String external27(Context context,MigrationCodec.Preview current) throws Exception {''')
change('  return "EXTERNAL BACKUP READ CHECK PASSED.', '''  if(current!=null)return Recovery27.compare(current,preview);
  return "EXTERNAL BACKUP READ CHECK PASSED.''')
p.write_text(s)
p=app/"MainActivity.java";s=p.read_text()
change('   String ledger=snapshot.players+', '''   Recovery27.Duplicates review=new Recovery27.Duplicates(database.dao().meta(),database.dao().contributions());
   String externalFile=Recovery27.external(this,snapshot);
   long space=getFilesDir().getUsableSpace()/1048576;
   String ledger=snapshot.players+''')
change('    reviewRow25(body,"Interrupted payments",','''    reviewRow25(body,"Payment and receipt review",review.summary());
    reviewRow25(body,"Storage available",space+" MB on this device. Each backup is checked after writing.");
    reviewRow25(body,"Interrupted payments",''')
change('    reviewRow25(body,"Device checks pending",','''    reviewRow25(body,"Latest external file",externalFile);
    reviewRow25(body,"Device checks pending",''')
change('    body.addView(secondaryButton("Pre-upgrade checklist",','''    body.addView(secondaryButton("Review flagged receipts",()->{dlg.dismiss();receiptSearch="!";receiptFilter="All";selectTab("Collect");showReceiptLibrary();}),fill());gap(body,6);
    body.addView(secondaryButton("Pre-upgrade checklist",''')
change('   List<Contribution> indexedPayments=dao.contributions();','''   List<Contribution> indexedPayments=dao.contributions();
   Recovery27.Duplicates duplicates=new Recovery27.Duplicates(dao.meta(),indexedPayments);''')
change('      if(!ReceiptSearch26.match(query,','''      boolean flagged=paid26!=null&&duplicates.ids.contains(paid26.id);
      if("!".equals(query)&&!flagged)continue;
      if(!"!".equals(query)&&!ReceiptSearch26.match(query,''')
change('      labels.addView(text(detail,11,GRAY,false));','''      if(flagged)labels.addView(text("Review possible duplicate",13,DARK,true));
      labels.addView(text(detail,11,GRAY,false));''')
change('followed by a receipt ID.', 'followed by a receipt ID. Type ! for possible duplicates.')
change('      boolean advanced=java.time.YearMonth.parse(fee)', '''      String duplicate27=existing==0?"":new Recovery27.Duplicates(database.dao().meta(),database.dao().contributions())
       .warning(m.id,fee,value,java.time.LocalDate.now().toString());
      boolean advanced=java.time.YearMonth.parse(fee)''')
change('" Add only if separately received.")','" Add only if separately received."+duplicate27)')
i=s.index('   MigrationCodec.Preview result=MigrationCodec.inspect(out.toString(StandardCharsets.UTF_8.name()));')
j=s.index('    .setNegativeButton("Cancel",(d,w)->importGate.cancel(importReview))',i)
s=s[:i]+r'''   String source27=out.toString(StandardCharsets.UTF_8.name());
   MigrationCodec.Preview result=MigrationCodec.inspect(source27);
   String rehearsal=BackupRecoveryV259.dryRun(this,source27);
   if(database.dao().metaCount()>0){
    String summary=Recovery27.compare(MigrationCodec.inspect(MigrationCodec.exportVerified(database)),result);
    postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Restore preview • read only")
     .setMessage(summary+"\n\n"+rehearsal).setPositiveButton("Close",null).show());
    return;
   }
   final long importReview=importGate.stage(result);
   postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Verified ledger ready")
    .setMessage(Recovery27.preview(result)+"\n\n"+rehearsal+"\n\nImport into this EMPTY app?")
'''+s[j:]
change('      if(allowImport&&database.dao().metaCount()==0){',r'''      String overview=database.dao().metaCount()==0?Recovery27.preview(preview):
       Recovery27.compare(MigrationCodec.inspect(MigrationCodec.exportVerified(database)),preview);
      if(allowImport&&database.dao().metaCount()==0){''')
change('.setMessage(summary+"\\n\\nImport this verified ledger', '.setMessage(overview+"\\n\\n"+summary+"\\n\\nImport this verified ledger')
change('        .setMessage(summary+\n         (allowImport?', '        .setMessage(overview+"\\n\\n"+summary+\n         (allowImport?')
p.write_text(s)
