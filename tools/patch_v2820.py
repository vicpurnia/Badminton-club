from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v28_20")
main=app/"MainActivity.java"
s=main.read_text()
def replace(old,new,count=1):
    global s
    assert s.count(old)==count,(old,s.count(old))
    s=s.replace(old,new)
def insert(marker,body):
    replace(marker,body+"\n"+marker)

replace('"v28.15 DEVELOPMENT CANDIDATE"','(getPackageName().endsWith(".pilot")?"v28.20 PILOT":"v29.0 RC TEST")',2)
replace("private static final int GREEN=","private int GREEN=")
replace("onCreate(Bundle b){super.onCreate(b);","onCreate(Bundle b){applyTheme2820();super.onCreate(b);")
replace("d.setColor(color);","d.setColor(surface2820(color));")
replace("t.setTextColor(color);","t.setTextColor(ink2820(color));")
replace("nav.setBackgroundColor(Color.WHITE)","nav.setBackgroundColor(surface2820(Color.WHITE))")
replace("tile.setBackgroundColor(0xfff2f5fa)","tile.setBackgroundColor(surface2820(0xfff2f5fa))")
replace("setAppearanceLightNavigationBars(true)","setAppearanceLightNavigationBars(!night2820)")
replace("setAppearanceLightStatusBars(true)","setAppearanceLightStatusBars(!night2820)")
replace("view.setBackground(bg(GREEN,12))","view.setBackground(bg(PremiumV283Ui.ACCENT,12))")
replace("option.equals(memberFilter)?GREEN:PALE","option.equals(memberFilter)?PremiumV283Ui.ACCENT:PALE")
replace('brandTitle=text("Badminton Club",','brandTitle=text(getPackageName().endsWith(".pilot")?"Badminton Pilot":"Badminton Club",')
replace('background(()->BackupGuardian.maybeDaily(this,database));','background(()->{BackupGuardian.maybeDaily(this,database);privateHealth2820();});')
insert('    sectionHeading("Quick actions"', '    dues2820(dashboardMonth,display);')
insert('   final int paymentCount=count;', '   Fees2820.Month dashboardMonth=new Fees2820.Month(new Fees2820(meta,payments),members,display);')
insert('    notice("Recovery readiness"', '''    healthLabel2820=text(health2820,14,DARK,true);healthLabel2820.setTag("home:health");content.addView(healthLabel2820);gap(content,10);
    content.addView(secondaryButton("Rehearse private backup recovery",this::rehearse2820),fill());gap(content,10);''')

replace('title("Overview","Your club at a glance");monthPicker();','''title("Overview","Your club at a glance");monthPicker();
  TextView mode=inlineButton(night2820?"Use light mode":"Use dark mode",GREEN,this::toggle2820);
  mode.setTag("home:theme");content.addView(mode,fill());gap(content,10);''')
replace('search.setHint("Search members by name")','search.setHint("Search by name or mobile number")')
replace('if(!name.toLowerCase(Locale.ROOT).contains(query))continue;', '''PremiumV26State.Profile contact2820=profiles.get(member.id);
     if(!Rules2820.match(query,name,contact2820==null?null:contact2820.contact))continue;''')
insert('      right.addView(inlineButton(recognized>0?', '''      right.addView(inlineButton("Correction history",GREEN,()->audit2820(c)));gap(right,4);''')
replace('notice("Estimated stock cover",forecast289);','''notice("Estimated stock cover",forecast289);
    String estimate2820=Rules2820.estimate(java.time.YearMonth.parse(selected),java.time.YearMonth.now(),
       stockPosition==null?null:Long.valueOf(stockPosition.remainingShuttles),usage289);
    if(!estimate2820.isEmpty())notice("Stock outlook",estimate2820);''')
insert('   form.addView(text("PAYMENT METHOD"', '   smart2820(form,dialog,who,month,amount,members,profiles);')
replace('int existing=database.dao().existingCash(m.id,fee);','''int existing=database.dao().existingCash(m.id,fee);
      long recognized=new Fees2820(database.dao().meta(),database.dao().contributions()).paid(m.id,fee);
      boolean advanced=java.time.YearMonth.parse(fee).isAfter(java.time.YearMonth.now());''')
replace('". Add another only if you actually received an additional separate payment."', '''". Net recorded "+rupee(recognized)+". New "+(advanced?"advance ":"payment ")+rupee(value)+
         (recognized==value?" matches the existing total.":".")+" Add only if separately received."''')
replace('else {dialog.dismiss();savePayment(m,fee,value,method,submissionId);}', '''else if(advanced)new AlertDialog.Builder(this).setTitle("Confirm advance")
        .setMessage(m.name+" · "+rupee(value)+" for "+fee+". Record today’s receipt against this future fee month?")
        .setNegativeButton("Keep editing",(d,w)->reviewing.set(false)).setOnCancelListener(d->reviewing.set(false))
        .setPositiveButton("Record advance",(d,w)->{dialog.dismiss();savePayment(m,fee,value,method,submissionId);}).show();
       else {dialog.dismiss();savePayment(m,fee,value,method,submissionId);}''')
replace("savePayment(m,fee,value,method,submissionId)","savePayment(m,fee,value,method,submissionId,existing)",3)
replace("String method,String submissionId){","String method,String submissionId,int reviewedCount){",2)
replace("persistPayment(m,fee,amount,method,submissionId)","persistPayment(m,fee,amount,method,submissionId,reviewedCount)",2)
insert('    dao.insertPayment(c);','    Rules2820.unchanged(reviewedCount,dao.existingCash(m.id,fee));')
replace('if(value<=0)throw new NumberFormatException();}catch(Exception e){reviewing','if(value<=0||value>1000000000L)throw new NumberFormatException();}catch(Exception e){reviewing')
replace('Enter a valid YYYY-MM month and positive amount','Enter a valid YYYY-MM month and positive amount up to ₹100 crore')
insert('  body.addView(text("Net cash by fee month.', '''  CheckBox balance=new CheckBox(this);balance.setText("Add assessed dues through "+Rules2820.until(end,java.time.YearMonth.now()).format(Period289.LABEL));
  balance.setTag("receipt:balance");balance.setSaveEnabled(false);balance.setChecked(false);balance.setTextColor(DARK);body.addView(balance);
  EditText custom=PremiumV283Ui.field(this);custom.setSaveEnabled(false);custom.setTag("receipt:note");
  custom.setHint("Optional message on a private page");custom.setMaxLines(4);custom.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(160)});
  body.addView(custom);gap(body,8);''')
insert('    int size=include.isChecked()', '''    boolean showBalance=balance.isChecked();String privateNote=Rules2820.note(custom.getText().toString());''')
replace('if(size==0)return base;', 'if(size==0&&!showBalance&&privateNote.isEmpty())return base;')
replace('member,anchor,base,size);','member,anchor,base,size,showBalance,privateNote);')
start=s.index('    new AlertDialog.Builder(this).setTitle("Review fee reminder")')
end=s.index('   });\n  });',start)
s=s[:start]+'''    note2820(item.name,message);
'''+s[end:]
insert('  reportTile("▤","Financial year PDF"', '''  reportTile("▤","Annual comparison & member matrix","Calendar or financial year • compare income, expenses and member cash",()->
   new AlertDialog.Builder(this).setTitle("Comparison through "+reportMonth).setItems(new String[]{"Jan–Dec","Apr–Mar"},(d,i)->annual2820(i==1)).setNegativeButton("Cancel",null).show());''')
insert(' private Preview2815 viewer2815;', (src/'Main.inc').read_text())
main.write_text(s)
s=(app/'PremiumV283Ui.java').read_text()
insert('  field.setMinHeight(dp(context,50));','  boolean dark=context instanceof MainActivity&&((MainActivity)context).dark2820();')
replace('field.setBackground(surface(context,Color.WHITE,LINE,12));','''field.setBackground(surface(context,dark?0xff152334:Color.WHITE,dark?0xff3b506b:LINE,12));
  if(dark){field.setTextColor(Color.WHITE);field.setHintTextColor(0xffb8c7db);}''')
(app/'PremiumV283Ui.java').write_text(s)
s=(app/'ClubPdf289.java').read_text()
replace('  Period289.History h=history(dao,member.id,anchor,size);','''  return attach(ctx,dao,member,anchor,receipt,size,false,"");
 }
 File attach(Context ctx,LedgerDao dao,Member member,String anchor,File receipt,int size,boolean balance,String message)throws Exception{
  LedgerMeta meta=dao.meta();
  Period289.History h=size==0?null:history(dao,member.id,anchor,size);''')
replace('File receipt,int size)throws Exception{\n  LedgerMeta meta=dao.meta();','File receipt,int size)throws Exception{')
replace('   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,2)','   if(size!=0){\n   PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,2)')
replace('   return save(ctx,doc,"Receipt_with_history_",2);','''   }
   int count=size==0?1:2;
   if(balance||!message.isEmpty())extraReceiptPage(doc,++count,dao,member,anchor,balance,message);
   return save(ctx,doc,"Receipt_private_",count);''')
s=s[:s.rindex('}')]+(src/'Annual.inc').read_text()+'}\n'
(app/'ClubPdf289.java').write_text(s)
for name in ['Rules2820.java','Fees2820.java']:
    shutil.copyfile(src/name,app/name)
g=Path('app/build.gradle')
s=g.read_text()
replace('28.15-dev.','28.20-dev.')
g.write_text(s)
print("Premium v28.20 assembled on RC20 without schema or Classic changes.")
