from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
def splice(a,b,new):
 global s
 i=s.index(a);j=s.index(b,i);s=s[:i]+new+s[j:]
shutil.copyfile(src/'Review29.java',app/'Review29.java')
p=app/'Fees2820.java';s=p.read_text()
change(' Fees2820(LedgerMeta meta,List<Contribution> payments){',''' Fees2820(LedgerMeta meta,List<Contribution> payments){
  this(meta,payments,CashCorrectionsV256.states(meta.inventoryStockJson,payments));
 }
 Fees2820(LedgerMeta meta,List<Contribution> payments,Map<String,CashCorrectionsV256.State> corrected){''')
change('  Map<String,CashCorrectionsV256.State> corrected=CashCorrectionsV256.states(raw,payments);','')
change('  long rate=PremiumV26State.rateFor(policies,id,month);','''  return dueForBillable29(id,month);
 }
 long dueForBillable29(String id,String month){
  long rate=PremiumV26State.rateFor(policies,id,month);''')
p.write_text(s)
p=app/'PeriodSummary24.java';s=p.read_text()
change('  Fees2820 fees=new Fees2820(meta,entries);','''  this(entries,first,last,today,new Fees2820(meta,entries),roster,CashCorrectionsV256.states(meta.inventoryStockJson,entries));
 }
 PeriodSummary24(List<Contribution> entries,YearMonth first,YearMonth last,YearMonth today,Fees2820 fees,List<Member> roster,Map<String,CashCorrectionsV256.State> corrected){''')
change('  Map<String,CashCorrectionsV256.State> corrected=CashCorrectionsV256.states(meta.inventoryStockJson,entries);','')
change('    long d=fees.due(player.id,key);','    long d=fees.dueForBillable29(player.id,key);')
p.write_text(s)
p=app/'MainActivity.java';s=p.read_text()
change('Grouped historical statement. History ends at the selected reporting month.', 'Grouped statement. Optional history ends at the reporting month unless you choose actual dates through today.')
change('Receipt only by default. History adds a private page ending at the receipt’s fee month.', 'Receipt only by default. Optional history can cover fee months or actual payments through today.')
change('   PeriodSummary24 position24=new PeriodSummary24(meta,members,payments,java.time.YearMonth.parse(meta.openingMonth),java.time.YearMonth.parse(display),java.time.YearMonth.now());\n   Fees2820 index28=new Fees2820(meta,payments);','''   Fees2820 index28=new Fees2820(meta,payments,effective);
   PeriodSummary24 position24=new PeriodSummary24(payments,index28.opening,java.time.YearMonth.parse(display),java.time.YearMonth.now(),index28,members,effective);
   String limit29=Review29.warning(payments.size(),0,0);''')
change('    interrupted25(pending25,message25);','''    interrupted25(pending25,message25);
    if(!limit29.isEmpty())notice("Backup capacity",limit29);''')
change('    Button readiness=secondaryButton("Release readiness",','''    Button checks=secondaryButton("Month-end checklist",()->checks29(period));checks.setTag("home:check29");
    content.addView(checks,fill());gap(content,8);
    Button readiness=secondaryButton("Release readiness",''')
change('  reportTile("✓","Release readiness",','''  reportTile("✓","Month-end checklist","Review unpaid fees, missing dates, historical differences, stock and backup checks",()->checks29(reportMonth));
  reportTile("✓","Release readiness",''')
change('   String build=getPackageManager().getPackageInfo(getPackageName(),0).versionName;', '''   String capacity29=Review29.warning(snapshot.payments,snapshot.expenses,snapshot.stockUsage);
   String build=getPackageManager().getPackageInfo(getPackageName(),0).versionName;''')
change('    reviewRow25(body,"Current ledger",ledger);','''    reviewRow25(body,"Current ledger",ledger);
    reviewRow25(body,"Backup capacity",capacity29.isEmpty()?"Below 90% of each 20,000 entry limit. The separate 12 MB size limit still applies.":capacity29);
    reviewRow25(body,"Release decision","On hold. Keep the stable APK installed. Pilot checks cover this sample ledger only.");''')
change('    Safety25.begin(this,submissionId);','    Review29.room(dao.contributions().size());\n    Safety25.begin(this,submissionId);')
for line,source in [('database.dao().insertPayment(c);','database.dao().contributions()'),('dao.insertPayment(donation);','dao.contributions()'),('database.dao().insertStock(Collections.singletonList(entry));','database.dao().stockUsages()'),('database.dao().insertExpense(e);','database.dao().expenses()')]:
 change(line,'Review29.room('+source+'.size());'+line)
change('  final CashCorrectionsV256.State correction;\n  ReceiptIndexLine','  final CashCorrectionsV256.State correction;\n  Review29.Search key29;boolean flagged29;\n  ReceiptIndexLine')
change('   Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(dao.meta().inventoryStockJson,knownMembers());','''   LedgerMeta snapshot29=dao.meta();
   Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(snapshot29.inventoryStockJson,knownMembers());''')
change('   Recovery27.Duplicates duplicates=new Recovery27.Duplicates(dao.meta(),indexedPayments);','   Recovery27.Duplicates duplicates=new Recovery27.Duplicates(snapshot29,indexedPayments);')
change('     dao.meta().inventoryStockJson,indexedPayments);','     snapshot29.inventoryStockJson,indexedPayments);')
change('   all.sort((a,b)->{\n    if(a.isHistorical()', '''   for(ReceiptIndexLine item:all){
    Contribution c=item.payment;
    item.flagged29=c!=null&&duplicates.ids.contains(c.id);
    item.key29=new Review29.Search(effectiveName(item.member,displayProfiles)+" "+item.member.name,item.period(),item.amount(),
     c==null?"":c.id,c==null||c.approximate||c.receivedDate==null?"":c.receivedDate,c==null||c.method==null?"":c.method,c==null?item.amount():c.amount);
   }
   all.sort((a,b)->{
    if(a.isHistorical()''')
change('     int matches=0,rendered=0,recorded=0,archived=0;',r'''     String[] parts29=query.split("\\s+");
     int matches=0,rendered=0,recorded=0,archived=0;''')
splice('      String displayName=effectiveName(item.member,displayProfiles);\n      Contribution paid26=', '      LinearLayout card=col();','''      if(!item.key29.matches(query,parts29,item.flagged29))continue;
      matches++;
      if(rendered>=shownLimit[0])continue;
      rendered++;
      String displayName=effectiveName(item.member,displayProfiles);
      boolean flagged=item.flagged29;
''')
change('    if(summaries.stream().anyMatch(x->x.difference!=0))notice("Historical reconciliation","The February 2026 collection difference is retained. Historical totals have not been altered.");','''    if(summaries.stream().anyMatch(x->x.difference!=0))notice("Historical reconciliation","Review the affected months in the month-end checklist. Original control totals remain unchanged.");''')
change('    notice("Estimated stock cover",forecast289);','    notice("Estimate including selected month",forecast289);')
change('    if(!estimate2820.isEmpty())notice("Stock outlook",estimate2820);','    if(!estimate2820.isEmpty())notice("Selected month-end estimate",estimate2820);')
change('    if(checkpoint==null)notice("Stock balance not yet available",','''    String outstanding29=Review29.warning(contributions.size(),entries.size(),issued.size());
    if(!outstanding29.isEmpty())notice("Backup capacity",outstanding29);
    if(checkpoint==null)notice("Stock balance not yet available",''')
change('  if(database.dao().meta()==null)return;\n  long now=System.currentTimeMillis();','  if(database.dao().metaCount()==0)return;\n  long now=System.currentTimeMillis();')
change('   final Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(meta.inventoryStockJson,knownMembers());','''   Set<String> roster29=new HashSet<>();for(Member member29:members)roster29.add(member29.id);
   final Map<String,PremiumV26State.Profile> displayProfiles=PremiumV26State.profiles(meta.inventoryStockJson,roster29);''')
p.write_text(s[:s.rindex('}')]+(src/'Ui29.inc').read_text()+'}\n')
