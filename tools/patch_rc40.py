from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Receipt40.java',app/'Receipt40.java')
p=app/'Receipt36.java';s=p.read_text()
change(' final String reference,date,method,scope;', ''' List<Club28.Entry> dated=Collections.emptyList();
 final String reference,date,method,scope;''')
change('total=h.total;scope=start','dated=h.items;total=h.total;scope=start')
p.write_text(s)
p=app/'ClubPdf289.java';s=p.read_text()
a=s.index(' File compact36(');b=s.index(' File heat37(',a)
before,after=s[:a],s[b:];s=s[a:b]
sig=s[:s.index('\n')]
change(sig,sig+'''
  return compact36(ctx,dao,member,selected,copy,months,dates,balance,today,false);
 }
'''+sig.replace('today)','today,boolean thanks)'))
change('left("Received   "+r.date+"    /    "+r.method','left((r.exact?"Received   "+java.time.LocalDate.parse(r.date).format(Receipt40.DAY):r.date)+"    /    "+r.method')
s=s[:s.index('    int top=')]+(src/'Pdf40.inc').read_text()+s[s.index('    if(balance){'):]
change('"Dues through "+last','"Dues through "+last.format(Period289.LABEL)')
change('"Advance after "+last','"Advance after "+last.format(Period289.LABEL)')
change('    left("Use the receipt number to find the full ledger entry. Sharing records no new cash.",28,823,540,11,MUTED,false);','''    int footer=balance?823:811;
    if(thanks&&r.net>0)left("Thank you for supporting the club.",28,footer,273,13,TEAL,true);
    right("Copy only. No new payment recorded.",566,footer,258,12,MUTED);''')
p.write_text(before+s+after)
p=app/'MainActivity.java';s=p.read_text()
a=s.index(' private void receiptOptions(');b=s.index('sheet.setContentView(frame);sheet.show();',a)
before,after=s[:a],s[b:];s=s[a:b]
change('  boolean legacy=historical!=null;', '''  if(historical!=null){receiptOptions40(member,anchor,payment,historical,copy,13);return;}
  background(()->{
   int nearest=database.runInTransaction((java.util.concurrent.Callable<Integer>)()->
     Receipt40.undated(database.dao(),member.id,java.time.YearMonth.parse(anchor)));
   postRecoveryUi(()->receiptOptions40(member,anchor,payment,historical,copy,nearest));
  });
 }
 private void receiptOptions40(Member member,String anchor,Contribution payment,LegacyEntry historical,boolean copy,int nearest){
  boolean legacy=historical!=null;''')
change('Receipt only by default. For one page, choose history or balance below. Use the full preview for itemised payments or a private note.', 'Receipt only by default. Choose what to include, then check the preview before sending.')
change('rolling.setChecked(true);rolling.setText("Use actual payment dates through today (untick for fee months)")','''boolean[] manual40={false};
  rolling.setChecked(nearest>6);rolling.setText("Use exact payment dates through today instead of fee months")''')
change('dates.setText(rolling.isChecked()?now28.minusMonths(n).plusDays(1)+" – "+now28+" · exact dates only":','''dates.setText((rolling.isChecked()?Receipt40.range(now28,n)+" · exact dates only":''')
change('+" · fee months");','''+" · fee months")+(nearest<=n?
    (rolling.isChecked()?"\\nPayments without exact dates are excluded.":"\\nIncludes payments without exact dates."):""));''')
change('update.run();sizes.setOnCheckedChangeListener((g,i)->{if(i!=-1)update.run();});','''rolling.setOnClickListener(v->manual40[0]=true);
  update.run();sizes.setOnCheckedChangeListener((g,i)->{
   if(i==-1)return;
   if(!manual40[0])rolling.setChecked(nearest>(int)g.findViewById(i).getTag());
   update.run();
  });''')
change('details.setChecked(false);rolling.setChecked(true);','''details.setChecked(false);manual40[0]=false;
    sizes.check(sizes.getChildAt(1).getId());rolling.setChecked(nearest>6);''')
change('Show payment dates and individual amounts','Full PDF only · itemised payments')
change('  EditText custom=', '''  CheckBox thanks40=new CheckBox(this);thanks40.setTag("receipt:thanks40");
  thanks40.setChecked(false);thanks40.setSaveEnabled(false);thanks40.setTextColor(DARK);
  thanks40.setText("One page · add a thank-you for a positive payment");
  if(!legacy)body.addView(thanks40);
  int action40=body.getChildCount();
  EditText custom=''')
change('WhatsApp preview','WhatsApp · full PDF')
change('body.addView(quick,3,fill());body.addView(fast,4,fill());','body.addView(quick,fill());body.addView(fast,fill());')
change('body.addView(combined,5,fill());','body.addView(combined,fill());')
change('body.addView(single36,3,fill());','body.addView(single36,action40,fill());')
change('Use Preview for itemised payments or a private note, or clear those options.', 'Choose Full PDF for itemised payments or a private note, or clear those options.')
change('boolean dates36=rolling.isChecked(),extras36=balance.isChecked();','boolean dates36=rolling.isChecked(),extras36=balance.isChecked(),thanks=thanks40.isChecked();')
change('span,dates36,extras36,now28)),','span,dates36,extras36,now28,thanks)),')
change('member.name+" · "+Receipt36.code(payment.id)+(span==0?"":" · "+span+" mo")','"Receipt "+Receipt36.code(payment.id)+(span==0?"":" · "+span+" mo")')
change('setPositiveButton("Preview & share"','setPositiveButton("Full PDF"')
change('Button preview=button("Preview",','Button preview=button("Full PDF",')
p.write_text(before+s+after)
