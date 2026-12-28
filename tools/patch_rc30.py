from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Continuity30.java',app/'Continuity30.java')
p=app/'Recovery27.java';s=p.read_text()
change('   Set<String> seen=new HashSet<>();\n   Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,rows);','''   this(rows,CashCorrectionsV256.states(meta.inventoryStockJson,rows));
  }
  Duplicates(List<Contribution> rows,Map<String,CashCorrectionsV256.State> changes){
   Set<String> seen=new HashSet<>();''')
p.write_text(s)
p=app/'Review29.java';s=p.read_text()
change('  final String period,capacity;', '  final String period,capacity,carry;')
change('   result=periods.get(periods.size()-1);','   result=periods.get(periods.size()-1);carry=Continuity30.carry(periods);')
p.write_text(s)
p=app/'MainActivity.java';s=p.read_text()
change('    for(String line:new String[]{"Checked receipt and expense evidence"', '''    reviewRow25(body,"7   Latest year transitions through "+month,review.carry);
    for(String line:new String[]{"Checked receipt and expense evidence"''')
change(' private boolean resumed25;', ''' private AlertDialog importDialog30;
 private long importToken30;
 private boolean resumed25;''')
change('onDestroy(){if(viewer2815', '''onDestroy(){
  if(importDialog30!=null){
   importGate.cancel(importToken30);importDialog30.dismiss();importDialog30=null;
  }
  if(viewer2815''')
change('postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Verified ledger ready")','''postRecoveryUi(()->{
    if(importDialog30!=null)importDialog30.dismiss();
    importToken30=importReview;
    importDialog30=new AlertDialog.Builder(this).setTitle("Verified ledger ready")''')
change('postRecoveryUi(()->new AlertDialog.Builder(this)\n        .setTitle("Encrypted migration verified · empty app")','''postRecoveryUi(()->{
        if(importDialog30!=null)importDialog30.dismiss();
        importToken30=importReview;
        importDialog30=new AlertDialog.Builder(this).setTitle("Encrypted migration verified · empty app")''')
assert s.count('        .show(),()->importGate.cancel(importReview));')==2
s=s.replace('        .show(),()->importGate.cancel(importReview));','''    .setOnDismissListener(dismissed30->{importGate.cancel(importReview);if(importToken30==importReview)importDialog30=null;})
    .show();},()->importGate.cancel(importReview));''')
change('   Recovery27.Duplicates duplicates=new Recovery27.Duplicates(snapshot29,indexedPayments);','')
change('     snapshot29.inventoryStockJson,indexedPayments);','''     snapshot29.inventoryStockJson,indexedPayments);
   Recovery27.Duplicates duplicates=new Recovery27.Duplicates(indexedPayments,corrections);''')
change('   Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(snapshot29.inventoryStockJson,knownMembers());','')
change('   for(Member m:dao.members())members.put(m.id,m);\n   ArrayList<ReceiptIndexLine>', '''   for(Member m:dao.members())members.put(m.id,m);
   Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(snapshot29.inventoryStockJson,members.keySet());
   ArrayList<ReceiptIndexLine>''')
change('ArrayList<Contribution> recent=new ArrayList<>(payments);Collections.reverse(recent);int n=0;', 'ListIterator<Contribution> recent=payments.listIterator(payments.size());int n=0;')
change('for(Contribution p:recent){if(!"cash".equals(p.kind))continue;', 'while(recent.hasPrevious()){Contribution p=recent.previous();if(!"cash".equals(p.kind))continue;')
change('      if(!item.key29.matches(query,parts29,item.flagged29))continue;', '''      if(query.equals("!changed")||query.equals("!void")){
       if(!Continuity30.include(query,item.correction!=null,item.amount()))continue;
      }else if(!item.key29.matches(query,parts29,item.flagged29))continue;''')
change('Type ! for possible duplicates.', 'Use ! for possible duplicates, !changed for correction history and !void for cancellations.')
change('      if(flagged)labels.addView(text("Review possible duplicate",13,DARK,true));', '''      if(flagged)labels.addView(text("Review possible duplicate",13,DARK,true));
      if(item.payment!=null&&(flagged||item.correction!=null)){
       if(item.correction!=null)labels.addView(text("Original "+rupee(item.payment.amount)+" · Net "+rupee(item.amount()),13,DARK,true));
       labels.addView(inlineButton("Review correction history",GREEN,()->audit2820(item.payment)));
      }''')
change('   String id=Safety25.pending(this),pending=Safety25.result(database.dao().contributions(),id);','''   List<Contribution> entries30=database.dao().contributions();
   String id=Safety25.pending(this),pending=Safety25.result(entries30,id);''')
change('new Recovery27.Duplicates(database.dao().meta(),database.dao().contributions());','new Recovery27.Duplicates(database.dao().meta(),entries30);')
change('    body.addView(secondaryButton("Pre-upgrade checklist",()->{dlg.dismiss();safety23();}),fill());','''    body.addView(secondaryButton("Review corrected and cancelled receipts",()->{dlg.dismiss();receiptSearch="!changed";receiptFilter="All";selectTab("Collect");showReceiptLibrary();}),fill());gap(body,6);
    body.addView(secondaryButton("Pre-upgrade checklist",()->{dlg.dismiss();safety23();}),fill());''')
change('  postRecoveryUi(()->{health2820=message;if(healthLabel2820!=null)healthLabel2820.setText(message);});','''  String dashboard30=message+"\\n"+Continuity30.copies(this)+"\\nChecked "+new java.text.SimpleDateFormat("dd MMM yyyy, HH:mm",Locale.ENGLISH).format(new Date(now))+" · Photo archive separate";
  postRecoveryUi(()->{health2820=dashboard30;if(healthLabel2820!=null)healthLabel2820.setText(dashboard30);});''')
change('    Button checks=secondaryButton("Month-end checklist",','''    Button recheck30=secondaryButton("Refresh backup health",()->background(this::privateHealth2820));
    recheck30.setTag("home:refresh30");content.addView(recheck30,fill());gap(content,8);
    Button checks=secondaryButton("Month-end checklist",''')
p.write_text(s)
