"""Apply only after the complete v28.3 overlay and its integrity gates."""
from pathlib import Path
import shutil
root = Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src = Path("src/premium/v28_9")
activity = root/"MainActivity.java"
s = activity.read_text()
def edit(old, new):
    global s
    assert s.count(old)==1, (old, s.count(old))
    s=s.replace(old,new)
def after(key,extra):
    edit(key,key+"\n"+extra)
after("public final class MainActivity extends Activity {",(src/"Actions289.inc").read_text())
after("super.onActivityResult(req,resultCode,data);","  if(req==WRITE_PHOTOS||req==READ_PHOTOS){vaultResult(req,resultCode,data);return;}")
after('state.putString("v283.ui.tab",tab);','  state.putBoolean("v289.vaultPicker",vaultPicker);')
after('String restoredTab=state.getString("v283.ui.tab","Home");','  vaultPicker=state.getBoolean("v289.vaultPicker",false);')
edit('sharePdf("Receipt_"+c.id+".pdf",()->PdfReports.receipt(this,m,c,database.dao().meta()));',
     'receiptOptions(m,c.feeMonth,"Receipt_"+c.id+".pdf",()->PdfReports.receipt(this,m,c,database.dao().meta()),false);')
edit('''sharePdf("Recorded_Receipt_"+payment.id+".pdf",
   ()->renderCashReceipt(member,payment));''','''receiptOptions(member,payment.feeMonth,"Recorded_Receipt_"+payment.id+".pdf",
   ()->renderCashReceipt(member,payment),false);''')
edit('''sharePdf("Historical_Statement_"+member.id+"_"+historical.period+".pdf",
   ()->HistoricalReceiptsV253.legacy(this,member,historical,database.dao().meta()));''','''receiptOptions(member,reportMonth,"Historical_Statement_"+member.id+"_"+historical.period+".pdf",
   ()->HistoricalReceiptsV253.legacy(this,member,historical,database.dao().meta()),true);''')
after('memberPanel.addView(memberPhotoAction(item.member,item.name),fill());','''      if(item.active&&("Partial".equals(item.status)||"Unpaid".equals(item.status))){
       gap(memberPanel,7);
       memberPanel.addView(secondaryButton("Review fee reminder",()->reminder289(item,viewedMonth)),fill());
      }''')
after('content.addView(safetyActions);gap(content,20);','    trend289(summaries,display);')
after('long reorderAt=stockMeta==null?-1:PremiumV26State.reorderThreshold(stockMeta.inventoryStockJson);','''   Map<String,Long> usage289=new HashMap<>();
   for(StockUsage u:issued)usage289.merge(u.month,(long)u.shuttles,Math::addExact);
   String forecast289=Period289.forecast(selected,stockPosition==null?null:Long.valueOf(stockPosition.remainingShuttles),usage289);''')
edit('sectionHeading("Selected-month summary",dateLabel(selected));','''notice("Estimated stock cover",forecast289);
    sectionHeading("Selected-month summary",dateLabel(selected));''')
after(" setupReportCatalogue();",'''  reportTile("▤","Premium monthly PDF","Member contributions, spending and shuttles for the selected month",()->premiumReport(1));
  reportTile("▤","Premium quarterly PDF","Calendar quarter through the selection. Select Mar, Jun, Sep or Dec for the full quarter",()->premiumReport(3));
  reportTile("▤","Premium annual PDF","January through the selected month. Select December for a full year",()->premiumReport(12));
  reportTile("▣","Encrypted photo backup","Save a separate password-protected .bphotos file",()->photoVault(null));
  reportTile("✓","Verify or restore photo backup","Review against member IDs and restore missing portraits only",this::openPhotoArchive);''')
edit('final String result=PremiumV28ReleaseAudit.review(this,database);','''final String result=PremiumV28ReleaseAudit.review(this,database)+"\\n\\nPHOTO INTEGRITY\\n"+
    PortraitVault289.inspect(this,database.dao().members());''')
edit('captions.addView(text("Receipt preview",20,DARK,true))','captions.addView(text(file.getName().startsWith("Club_")?"Report preview":"Receipt preview",20,DARK,true))')
s=s.replace("v28.3 DEVELOPMENT CANDIDATE","v28.9 DEVELOPMENT CANDIDATE")
assert s.count("receiptOptions(")==4 and s.count("dao.insertPayment(c)")==1
assert "v28.9 DEVELOPMENT CANDIDATE" in s
activity.write_text(s)
for name in ("ClubPdf289.java","Period289.java","PortraitVault289.java"):
    shutil.copyfile(src/name,root/name)
build=Path("app/build.gradle")
g=build.read_text()
assert g.count("28.3-dev.")==1
build.write_text(g.replace("28.3-dev.","28.9-dev."))
print("PASS v28.9 reports, opt-in cash history, reminders, forecast, photo transfer")
