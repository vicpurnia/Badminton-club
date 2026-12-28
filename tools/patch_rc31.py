from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Year31.java',app/'Year31.java')
p=app/'MainActivity.java';s=p.read_text()
change('  body.addView(fast,3,fill());','''  Button quick=secondaryButton("WhatsApp preview",requestPreview);
  quick.setTag("receipt:wa31");quick.setSingleLine(false);
  body.addView(quick,3,fill());body.addView(fast,4,fill());''')
for target in ['options','sheet']:
 change('fast.setOnClickListener(v->{'+target+'.dismiss();six26.run();});'.strip(),
        'quick.setOnClickListener(v->{'+target+'.dismiss();requestPreview.run();});\n   fast.setOnClickListener(v->{'+target+'.dismiss();six26.run();});')
change('      card.addView(actions);\n      if(!item.isHistorical()){','''      card.addView(actions);
      if(!item.isHistorical()){
       if(item.amount()>0){
        TextView quick31=inlineButton("WhatsApp preview · receipt only",GREEN,()->quick31(item.member,item.payment));
        quick31.setTag("library:wa31:"+item.payment.id);card.addView(quick31);
       }''')
change('    Button dates28=secondaryButton(','''    Button calendar31=secondaryButton("Annual payment calendar",()->{memberDialog.dismiss();memberYear31(m);});
    calendar31.setTag("wallet:year31");body.addView(calendar31,fill());gap(body,7);
    Button dates28=secondaryButton(''')
change('    String supply28=Club28.forecast(','''    content.addView(secondaryButton("12-month purchase and usage PDF",()->yearReport31(null,java.time.YearMonth.parse(selected),false)),fill());
    gap(content,9);
    String supply28=Club28.forecast(''')
change('  reportTile("✓","Year-end review",','''  reportTile("▤","Shuttle purchases and usage PDF","12 months through the selection · price per pack, donations and logged consumption",()->yearReport31(null,java.time.YearMonth.parse(reportMonth),false));
  reportTile("✓","Year-end review",''')
change('()->note2820(b.name,b.reminder(a.club,a.end))','()->reminder31(b,a)')
p.write_text(s[:s.rindex('}')]+(src/'Ui31.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
change('  PeriodSummary24 summary=new PeriodSummary24(meta,members,entries,period.first,period.last,YearMonth.now());','''  PeriodSummary24 summary=new PeriodSummary24(entries,period.first,period.last,YearMonth.now(),new Fees2820(meta,entries,changes),members,changes);''')
change('     right("CONTRIBUTIONS   /   INR     •     "+(index+1)+" OF "+pages,815,24,304,10,WHITE);','''     right("NET CASH   ₹ "+num(Math.subtractExact(income,spending))+"     /     "+(index+1)+" OF "+pages,815,24,310,11,WHITE);''')
change('     periodFooter24(summary,Math.subtractExact(income,memberTotal),flags,marked.toString());','''     periodFooter24(summary,Math.subtractExact(income,memberTotal),flags,marked.toString(),usage.size(),rows.size());''')
change('void periodFooter24(PeriodSummary24 summary,long difference,int flags,String marked){','void periodFooter24(PeriodSummary24 summary,long difference,int flags,String marked,int logs,int periods){')
change('  gap26(difference,flags,marked,561);','''  boolean gap=flags>0||difference!=0;
  box(25,561,790,28,gap?0xffffe9dc:0xffe2f5ef,5);
  String info=gap?"Review "+marked+"   /   Ledger less member cash   ₹ "+num(difference)+"   /   Historical totals retained.":
   "Member cash matches ledger collections. Donated packs are excluded from cash.";
  left(info,36,579,542,10,gap?ALERT:TEAL,true);
  right("Usage logs   "+logs+" / "+periods+" months    •    —  No log",804,579,218,10,logs<periods?ALERT:TEAL);''')
p.write_text(s[:s.rindex('}')]+(src/'Pdf31.inc').read_text()+'}\n')
