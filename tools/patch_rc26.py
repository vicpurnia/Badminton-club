from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
shutil.copyfile(src/"ReceiptSearch26.java",app/"ReceiptSearch26.java")
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
def splice(a,b,v):
 global s
 i=s.index(a);j=s.index(b,i);s=s[:i]+v+s[j:]
p=app/"ClubPdf289.java"
s=p.read_text()
for name,tail,call in [
 ("compose24","boolean copy,int size,boolean balance,String note","ctx,dao,person,anchor,requested,archived,copy,size,balance,note"),
 ("finish24","int size,boolean balance,String message","ctx,doc,dao,member,anchor,size,balance,message")]:
 i=s.index(" File "+name+"(");j=s.index("{",i)+1
 sig=s[i:j]
 change(sig,sig+"\n  return "+name[:-2]+"26("+call+",false);\n }\n"+sig.replace(name,name[:-2]+"26").replace(tail,tail+",boolean details"))
change("return finish24(ctx,doc,dao,person,anchor,size,balance,note);","return finish26(ctx,doc,dao,person,anchor,size,balance,note,details);")
change("   int count=size==0?1:2;","   int count=size==0?1:2;\n   if(details&&h!=null)count=detail26(doc,dao,member,h,count);")
change('left("Member note",34','left(balance?"Member balance":"Member note",34')
change('    y=451;', '''    long future=advances26(meta,dao.contributions(),last).getOrDefault(member.id,0L);
    left("Advance for fee months after "+last,35,433,322,13,BLUE,true);
    right("₹ "+num(future),543,433,170,16,TEAL);
    y=462;''')
change('left("Prior year and selected year   /   Monthly cashbook",21,110,795,14,INK,true);','''left((period.financial?"Financial year":"Calendar year")+"    /    "+Period289.yearLabel(first,period.financial),21,110,380,14,INK,true);
      right("Compared with "+Period289.yearLabel(first.minusYears(1),period.financial)+"   •   "+matched+" matching months",817,110,397,13,BLUE);''')
change('      box(19,461,804,58,NAVY,6);','''      long delta=0;int diffs=0;String marked="";
      for(ReportMath.Result rr:rows.values())if(period.includes(rr.month)&&rr.difference!=0){
       delta=Math.addExact(delta,rr.difference);diffs++;marked=rr.month;
      }
      box(19,454,804,65,NAVY,6);''')
change('left("Gap = ledger collections less member cash. Original totals are preserved. Both bars use the same scale.",22,546,799,11,MUTED,false);','''gap26(delta,diffs,diffs==1?marked:diffs+" months",526);''')
change('left(matched==0?"No comparable prior months":"Like-for-like totals   /   "+matched+" matched months",32,483,760,13,WHITE,true);','''left(matched==0?"No comparable prior months":"Like-for-like totals   /   "+matched+" matched months",32,478,324,13,WHITE,true);
      if(matched>0)right("Change in net cash   ₹ "+num(Math.subtractExact(Math.subtractExact(nowIn,nowOut),Math.subtractExact(prevIn,prevOut))),807,478,417,13,WHITE);''')
splice('  boolean gap=flags>0','\n }','  gap26(difference,flags,marked,561);')
s=s[:s.rindex('}')]+(src/"Reports26.inc").read_text()+'}\n'
p.write_text(s)
p=app/"MainActivity.java";s=p.read_text()
change('  body.addView(sizes);body.addView(dates);','''  body.addView(sizes);body.addView(dates);
  CheckBox details=new CheckBox(this);details.setTag("receipt:details");details.setSaveEnabled(false);
  details.setText("Show payment dates and individual amounts");details.setTextColor(DARK);
  details.setVisibility(View.GONE);body.addView(details);
  include.setOnCheckedChangeListener((b,v)->{
   sizes.setVisibility(v?View.VISIBLE:View.GONE);dates.setVisibility(sizes.getVisibility());
   details.setVisibility(sizes.getVisibility());if(!v)details.setChecked(false);
  });''')
change('  include.setOnCheckedChangeListener((b,v)->{sizes.setVisibility(v?View.VISIBLE:View.GONE);dates.setVisibility(sizes.getVisibility());});','')
change('Add assessed dues through ','Add dues and advances. Dues through ')
change('    boolean showBalance=balance.isChecked();','    boolean detailed=include.isChecked()&&details.isChecked();boolean showBalance=balance.isChecked();')
change('.compose24(this,database.dao(),member,anchor,payment,historical,copy,size,showBalance,privateNote);','.compose26(this,database.dao(),member,anchor,payment,historical,copy,size,showBalance,privateNote,detailed);')
change('  String heading=legacy?"Share statement":"Share receipt";','''  Button fast=secondaryButton("Preview 6 months with dates",()->{
   include.setChecked(true);sizes.check(sizes.getChildAt(1).getId());details.setChecked(true);
   requestPreview.run();
  });
  fast.setTag("receipt:quick6");fast.setSingleLine(false);
  body.addView(fast,3,fill());
  String heading=legacy?"Share statement":"Share receipt";''')
change('   new AlertDialog.Builder(this).setTitle(heading).setView(scroll).setNegativeButton("Cancel",null)','   AlertDialog options=new AlertDialog.Builder(this).setTitle(heading).setView(scroll).setNegativeButton("Cancel",null)')
change('    .setPositiveButton("Preview & share",(d,w)->requestPreview.run()).show();','''    .setPositiveButton("Preview & share",(d,w)->requestPreview.run()).show();
   fast.setOnClickListener(v->{options.dismiss();include.setChecked(true);sizes.check(sizes.getChildAt(1).getId());details.setChecked(true);requestPreview.run();});''')
change('  sheet.setContentView(frame);sheet.show();','''  fast.setOnClickListener(v->{sheet.dismiss();include.setChecked(true);sizes.check(sizes.getChildAt(1).getId());details.setChecked(true);requestPreview.run();});
  sheet.setContentView(frame);sheet.show();''')
change('SEARCH MEMBER, PERIOD OR AMOUNT','SEARCH RECEIPTS')
change('  search.setHint("Player, month, receipt ID, amount, payment method");','''  search.setHint("Member, date, amount or receipt ID");
  filterCard.addView(text("Combine words or dates (DD/MM/YYYY). Use =600 for exact net cash or # followed by a receipt ID.",12,GRAY,false));''')
splice('      String haystack=(displayName+','      matches++;','''      Contribution paid26=item.payment;
      if(!ReceiptSearch26.match(query,displayName+" "+item.member.name,item.period(),item.amount(),
       paid26==null?"":paid26.id,paid26==null||paid26.approximate||paid26.receivedDate==null?"":paid26.receivedDate,
       paid26==null||paid26.method==null?"":paid26.method,paid26==null?item.amount():paid26.amount))continue;
''')
change('      labels.addView(text(detail,11,GRAY,false));','''      labels.addView(text(detail,11,GRAY,false));
      if(item.payment!=null){
       TextView ref=text("#"+item.payment.id,11,GRAY,false);ref.setTextIsSelectable(true);labels.addView(ref);
      }''')
change('  reportTile("▤","Premium monthly PDF",','''  reportTile("▤","Monthly club summary PDF","One page with balances, expenses and shuttle usage",()->club26(false));
  reportTile("▤","Member dues and advances PDF","All members • balances through the selected month and later fee payments",()->club26(true));
  reportTile("▤","Premium monthly PDF",''')
change(' private void premiumReport(int span){',''' private void club26(boolean balances){
  String when=reportMonth;
  RunnablePdf render=()->database.runInTransaction((java.util.concurrent.Callable<File>)()->{
   ClubPdf289 pdf=new ClubPdf289();
   return balances?pdf.balances26(this,database.dao(),when):pdf.snapshot26(this,database.dao(),when);
  });
  String name=(balances?"Club_balances_":"Club_summary_")+when+".pdf";
  new AlertDialog.Builder(this).setTitle((balances?"All members • club only":"Monthly club summary")+" · "+when)
   .setItems(new String[]{"Preview and share","Save PDF"},(d,i)->{if(i==0)previewPdf(render);else savePdf(name,render);})
   .setNegativeButton("Cancel",null).show();
 }
 private void premiumReport(int span){''')
p.write_text(s)
