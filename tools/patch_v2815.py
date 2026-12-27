"""Compose on top of the verified v28.9 application. No schema, Classic or key edits."""
from pathlib import Path
from shutil import copyfile
dest = Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src = Path("src/premium/v28_15")
main = dest / "MainActivity.java"
code = main.read_text()
def rep(old, new, count=1):
    global code
    assert code.count(old)==count, (old,code.count(old))
    code=code.replace(old,new)
def block(first, last, new):
    rep(code[code.index(first):code.index(last,code.index(first))],new)
block(" private void receiptOptions(", " private void trend289(", (src/"Actions2815.inc").read_text())
rep("v28.9 DEVELOPMENT CANDIDATE","v28.15 DEVELOPMENT CANDIDATE",2)
rep('protected void onDestroy(){','protected void onDestroy(){if(viewer2815!=null)viewer2815.dialog.dismiss();')
rep('notice("Your backup status",BackupGuardian.status(this));','notice("Your backup status",BackupGuardian.status(this));backupReminder2815();')
rep('"Paid","Partial","Unpaid"','"Paid","Partial","Pending","Unpaid"',2)
rep('if(!"All".equals(filter)&&!filter.equals(status))continue;', 'if(!Period289.matches(filter,status))continue;')
rep('memberPanel.addView(memberPhotoAction(item.member,item.name),fill());','''memberPanel.addView(memberPhotoAction(item.member,item.name),fill());
      memberPanel.addView(secondaryButton("Payment calendar & statement",()->basis2815(viewedMonth,item.member)),fill());''')
rep('  reportTile("▣","Encrypted photo backup"', '''  reportTile("▤","Financial year PDF","April through the selected month. Choose March for a full year",()->premiumReport(12,true));
  reportTile("✓","Year-end review","Check the full year, recorded differences, monthly locks and next opening balance",()->basis2815(reportMonth,null));
  reportTile("▣","Encrypted photo backup"''')
rep('private File renderCashReceipt(Member member,Contribution payment) throws Exception {','''private File renderCashReceipt(Member member,Contribution payment) throws Exception {
  return renderCashReceipt(member,payment,true);
 }
 private File renderCashReceipt(Member member,Contribution payment,boolean copy) throws Exception {''')
rep('HistoricalReceiptsV253.payment(this,member,found,dao.meta());','new ClubPdf289().standardReceipt(this,member,found,dao.meta(),copy);')
rep('()->PdfReports.receipt(this,m,c,database.dao().meta()),false);','()->renderCashReceipt(m,c,false),false);')
block(' private void previewPdf(RunnablePdf renderer){',' private void sharePdf(',''' private void previewPdf(RunnablePdf renderer){
  background(()->{
   requireImportedLedger();
   File generated=renderer.make();
   if(generated==null)throw new IOException("Unable to generate PDF");
   final PremiumV2799PdfShare.Share copy;
   try{
    verifyClassicPdf(generated);
    copy=PremiumV2799PdfShare.snapshot(shareCacheDir(),generated);
   }finally{generated.delete();}
   final int pages;
   try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(copy.file,ParcelFileDescriptor.MODE_READ_ONLY);
       android.graphics.pdf.PdfRenderer pdf=new android.graphics.pdf.PdfRenderer(fd)){
    PremiumV2799PdfShare.verify(copy);pages=pdf.getPageCount();
    if(pages<1)throw new IOException("Empty PDF");
   }catch(Exception ex){copy.file.delete();throw ex;}
   postRecoveryUi(()->{
    if(viewer2815!=null)viewer2815.dialog.dismiss();
    viewer2815=new Preview2815(this,copy,pages,"PDF preview");
    viewer2815.show();
   },()->copy.file.delete());
  });
 }
''')
gradle=Path("app/build.gradle")
g=gradle.read_text()
assert g.count('28.9-dev.')==1
for name in ['Accounts2815.java','ClubPdf289.java','Period289.java','Preview2815.java']:
    copyfile(src/name,dest/name)
main.write_text(code)
gradle.write_text(g.replace('28.9-dev.','28.15-dev.'))
print("v28.15 assembled. Classic files and ledger schema unchanged.")
