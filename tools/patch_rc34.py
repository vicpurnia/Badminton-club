from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Collection34.java',app/'Collection34.java')
p=app/'MainActivity.java';s=p.read_text()
change('      panel(results,memberPanel);','''      if(item.active){
       Button split34=secondaryButton("Quick collection & history",()->collect34(item.member));
       split34.setSingleLine(false);split34.setTag("member:split34:"+item.member.id);memberPanel.addView(split34,fill());
      }
      panel(results,memberPanel);''')
change('  headline.addView(secondaryButton("▤  Find or share any past receipt",','''  Button many34=secondaryButton("Quick collection · multiple months",this::choose34);
  many34.setTag("collect:multi34");many34.setSingleLine(false);headline.addView(many34,fill());gap(headline,8);
  headline.addView(secondaryButton("▤  Find or share any past receipt",''')
change('  edit31(b.name,standard,concise,b.due,a.end,true);','''  String due34=String.join(", ",b.months);
  if(b.months.size()>6)standard+=" Fee months: "+due34+".";
  edit31(b.name,standard,concise+" Fee months: "+due34+".",b.due,a.end,true,due34);''')
change('java.time.YearMonth.parse(month),false);\n   });\n  });\n }\n', 'java.time.YearMonth.parse(month),false,"");\n   });\n  });\n }\n')
change('java.time.YearMonth period32,boolean cumulative32){','java.time.YearMonth period32,boolean cumulative32,String months34){')
change('amount32,period32,cumulative32);','amount32,period32,cumulative32,months34);')
change('java.time.YearMonth period,boolean cumulative){','java.time.YearMonth period,boolean cumulative,String months34){')
change('  int[] active={0};','''  if(!months34.isEmpty())for(int i=2;i<4;i++)drafts[i]+=" बकाया माह: "+months34+"।";
  int[] active={0};''')
change('  receiptOptions(member,payment.feeMonth,payment,null,true);','''  if(Collection34.grouped(payment.id)){
   background(()->{
    List<Contribution> allocated=Collection34.group(database.dao().contributions(),payment);
    Contribution last=allocated.get(allocated.size()-1);
    postRecoveryUi(()->receiptOptions(member,last.feeMonth,last,null,true));
   });return;
  }
  receiptOptions(member,payment.feeMonth,payment,null,true);''')
change('  gap(body,10);body.addView(include);','''  if(payment!=null&&Collection34.grouped(payment.id))body.addView(text("One receipt includes every allocated month. Optional history ends in "+anchor+" unless you select actual dates.",14,DARK,true));
  gap(body,10);body.addView(include);''')
p.write_text(s[:s.rindex('}')]+(src/'Ui34.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
change('    if(state.corrected())adjusted24(doc,meta,person,found,state);','''    if(Collection34.grouped(found.id))allocated34(doc,meta,person,found,entries,copy);
    else if(state.corrected())adjusted24(doc,meta,person,found,state);''')
p.write_text(s[:s.rindex('}')]+(src/'Pdf34.inc').read_text()+'}\n')
p=app/'Safety25.java';s=p.read_text()
change('  for(Contribution row:rows)if(id.equals(row.id))','''  if(Collection34.grouped(id))for(Contribution row:rows)if(id.equals(row.id)){
   List<Contribution> parts=Collection34.group(rows,row);long total=0;
   for(Contribution part:parts)total=Math.addExact(total,part.amount);
   return "Payment saved · ₹ "+ClubPdf289.num(total)+" allocated across "+parts.size()+" fee month(s). Check the full receipt before collecting again.";
  }
  for(Contribution row:rows)if(id.equals(row.id))''')
p.write_text(s)
