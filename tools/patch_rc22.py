from pathlib import Path
import os
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
def replace(old,new,count=1):
    global s
    assert s.count(old)==count,(old,s.count(old))
    s=s.replace(old,new)
main=app/"MainActivity.java"
s=main.read_text()
rc=os.environ.get("BADMINTON_TEST_MILESTONE",os.environ["GITHUB_RUN_NUMBER"])
replace('?"v28.20 PILOT":"v29.0 RC TEST"',f'?"v29.0 PILOT · RC{rc}":"v29.0 RC{rc} TEST"',2)
replace('amount.setHint("Actual payment amount (₹)")','amount.setTag("rc:amount");amount.setHint("Actual payment amount (₹)")')
replace('form.addView(text("CONTRIBUTION MONTH",11,GRAY,true));gap(form,9);\n   EditText month=PremiumV283Ui.field(this);month.setSingleLine(true);month.setText(reportMonth);\n   month.setFocusable','form.addView(text("CONTRIBUTION MONTH",11,GRAY,true));gap(form,9);\n   EditText month=PremiumV283Ui.field(this);month.setSingleLine(true);month.setText(reportMonth);month.setTag("rc:month");\n   month.setFocusable')
replace('});form.addView(save);gap(form,9);TextView disclaimer','});save.setTag("rc:save");form.addView(save);gap(form,9);TextView disclaimer')
replace('submissionId,existing);','submissionId,existing,recognized);',3)
replace('String submissionId,int reviewedCount){','String submissionId,int reviewedCount,long reviewedNet){',2)
replace('submissionId,reviewedCount)','submissionId,reviewedCount,reviewedNet)',2)
marker='Rules2820.unchanged(reviewedCount,dao.existingCash(m.id,fee));'
replace(marker,marker+'''
    long currentNet=new Fees2820(dao.meta(),dao.contributions()).paid(m.id,fee);
    if(currentNet!=reviewedNet)throw new IllegalStateException("The amount for this month changed. Review the ledger before collecting again.");''')
replace('private void previewPdf(RunnablePdf renderer){','''private void previewPdf(RunnablePdf renderer){previewPdf(renderer,"PDF preview");}
 private void previewPdf(RunnablePdf renderer,String caption){''')
replace('new Preview2815(this,copy,pages,"PDF preview")','new Preview2815(this,copy,pages,caption)')
replace('finally{base.delete();}\n    }));','''finally{base.delete();}
    }),member.name+" · "+(legacy?"Statement":"Receipt")+(size==0?"":" + "+size+" mo")+(showBalance?" + dues":"")+(privateNote.isEmpty()?"":" + note"));''')
replace('if(selected==null){who.setError("Choose a player from the list");','''if(selected!=null)for(Member other:members)if(!other.id.equals(selected.id)&&effectiveName(other,profiles).equalsIgnoreCase(name)){
     who.setError("Two players have this name. Give them distinct display names before collecting.");reviewing.set(false);return;
    }
    if(selected==null){who.setError("Choose a player from the list");''')
main.write_text(s)
preview=app/"Preview2815.java"
s=preview.read_text()
a=s.index('      Uri uri=FileProvider.getUriForFile(owner,')
b=s.index('      if(whatsapp){',a)
s=s[:a]+'''      Intent payload=attachment(owner,copy,null);
'''+s[b:]
replace('new Intent(payload).setPackage("com.whatsapp")','attachment(owner,copy,"com.whatsapp")')
replace('new Intent(payload).setPackage("com.whatsapp.w4b")','attachment(owner,copy,"com.whatsapp.w4b")')
replace(' void deliver(boolean whatsapp){',''' static Intent attachment(android.content.Context ctx,PremiumV2799PdfShare.Share copy,String pkg){
  if(pkg!=null&&!"com.whatsapp".equals(pkg)&&!"com.whatsapp.w4b".equals(pkg))throw new IllegalArgumentException("Invalid sharing destination");
  Uri uri=FileProvider.getUriForFile(ctx,ctx.getPackageName()+".files",copy.file);
  Intent payload=new Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM,uri);
  payload.setClipData(ClipData.newRawUri("Badminton PDF",uri));
  payload.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  if(pkg!=null)payload.setPackage(pkg);
  return payload;
 }
 void deliver(boolean whatsapp){''')
preview.write_text(s)
