from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Club28.java',app/'Club28.java')
p=app/'ClubPdf289.java';s=p.read_text()
change('return String.format(Locale.ENGLISH,"%,d",n);','return Club28.indian(n);')
i=s.index(' File compose26(');j=s.index('{',i)+1
sig=s[i:j]
change(sig,sig+'''
  return compose28(ctx,dao,person,anchor,requested,archived,copy,size,balance,note,details,null);
 }
'''+sig.replace('compose26','compose28').replace('boolean details)','boolean details,java.time.LocalDate today)'))
change('   return finish26(ctx,doc,dao,person,anchor,size,balance,note,details);','''   if(today!=null&&size!=0){
    if(size!=3&&size!=6&&size!=12)throw new IOException("Invalid period.");
    Club28.Statement a=new Club28.Statement(dao,person.id,today.minusMonths(size).plusDays(1),today);
    int pages=pages28(doc,1,a,details);
    if(balance||!note.isEmpty())extraReceiptPage(doc,++pages,dao,person,anchor,balance,note);
    return save(ctx,doc,"Receipt_private_",pages);
   }
   return finish26(ctx,doc,dao,person,anchor,size,balance,note,details);''')
p.write_text(s[:s.rindex('}')]+(src/'Pdf28.inc').read_text()+'}\n')
p=app/'MainActivity.java';s=p.read_text()
change('String.format(new Locale("en","IN"),"%,d",Math.abs(x))','Club28.indian(x).replace("-","")')
change('  EditText edit=PremiumV283Ui.field(this);edit.setText(message);','  EditText edit=PremiumV283Ui.field(this);edit.setTag("reminder:message");edit.setText(message);')
change('  TextView dates=text("",14,DARK,true);','''  CheckBox rolling=new CheckBox(this);rolling.setTag("receipt:today");rolling.setSaveEnabled(false);
  rolling.setText("Use actual payment dates through today");rolling.setTextColor(DARK);rolling.setVisibility(View.GONE);
  java.time.LocalDate now28=java.time.LocalDate.now();
  TextView dates=text("",14,DARK,true);''')
change('   dates.setText(end.minusMonths(n-1).format(Period289.LABEL)+" – "+end.format(Period289.LABEL));','''   dates.setText(rolling.isChecked()?now28.minusMonths(n).plusDays(1)+" – "+now28+" · exact dates only":
    end.minusMonths(n-1).format(Period289.LABEL)+" – "+end.format(Period289.LABEL)+" · fee months");''')
change('  body.addView(sizes);body.addView(dates);','''  rolling.setOnCheckedChangeListener((b,v)->update.run());
  body.addView(sizes);body.addView(rolling);body.addView(dates);''')
change('   details.setVisibility(sizes.getVisibility());if(!v)details.setChecked(false);','''   rolling.setVisibility(sizes.getVisibility());
   details.setVisibility(sizes.getVisibility());if(!v){details.setChecked(false);rolling.setChecked(false);}''')
change('Net cash by fee month. Grouped amounts are never split. Check the recipient before sending.', 'History uses fee months unless you choose actual dates. Approximate dates and grouped amounts are excluded from date ranges. Check the recipient.')
change('    boolean detailed=include.isChecked()', '''    java.time.LocalDate cutoff28=include.isChecked()&&rolling.isChecked()?now28:null;
    boolean detailed=include.isChecked()''')
change('.compose26(this,database.dao(),member,anchor,payment,historical,copy,size,showBalance,privateNote,detailed)', '.compose28(this,database.dao(),member,anchor,payment,historical,copy,size,showBalance,privateNote,detailed,cutoff28)')
change('   Fees2820.Month dashboardMonth=new Fees2820.Month(new Fees2820(meta,payments),members,display);','''   Fees2820 index28=new Fees2820(meta,payments);
   Fees2820.Month dashboardMonth=new Fees2820.Month(index28,members,display);
   Club28.Progress progress=new Club28.Progress(index28,members,java.time.YearMonth.parse(display));''')
change('    dues2820(dashboardMonth,display);','    dues2820(dashboardMonth,display);progress28(progress,display);')
change('    body.addView(hero);gap(body,17);','''    body.addView(hero);gap(body,17);
    Button dates28=secondaryButton("Statement by payment date",()->{memberDialog.dismiss();period28(m,reportMonth);});
    dates28.setTag("wallet:dates28");body.addView(dates28,fill());gap(body,10);''')
change('    notice("Estimated stock cover",forecast289);','''    String supply28=Club28.forecast(java.time.YearMonth.parse(selected),java.time.YearMonth.now(),
     stockPosition==null?null:Long.valueOf(stockPosition.remainingShuttles),usage289);
    if(!supply28.isEmpty())notice(supply28.startsWith("Low stock")?"Low shuttle stock":"Supply planning",supply28);
    notice("Estimated stock cover",forecast289);''')
change('  reportTile("▤","Monthly club summary PDF",','''  reportTile("◷","Dues by age and reminders","Review individual balances and edit one private reminder at a time",()->age28(reportMonth));
  reportTile("▤","Monthly club summary PDF",''')
p.write_text(s[:s.rindex('}')]+(src/'Ui28.inc').read_text()+'}\n')
