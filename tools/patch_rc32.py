from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
def change(a,b,count=1):
 global s
 assert s.count(a)==count,(a,s.count(a))
 s=s.replace(a,b)
def splice(a,b,v):
 global s
 i=s.index(a);j=s.index(b,i);s=s[:i]+v+s[j:]
shutil.copyfile(src/'Fees32.java',app/'Fees32.java')
p=app/'MainActivity.java';s=p.read_text()
change('"All","Paid","Partial","Pending","Unpaid","Settled","Not due","Unconfigured"','"All","Pending","Partial","Advance","Paid","Unpaid","Settled","Not due","Unconfigured"',2)
change('for(Member member:members)sums.put(member.id,new long[3]);','''for(Member member:members)sums.put(member.id,new long[4]);
    String now32=java.time.YearMonth.now().toString();''')
change('      if(viewedMonth.equals(item.feeMonth))amount[0]=','''      if(item.feeMonth.compareTo(now32)>0&&effective>0)amount[3]=Math.addExact(amount[3],effective);
      if(viewedMonth.equals(item.feeMonth))amount[0]=''')
change('     if(!Period289.matches(filter,status))continue;', '''     if("Advance".equals(filter)){if(totals[3]<=0)continue;}
     else if(!Period289.matches(filter,status))continue;
     if(viewedMonth.compareTo(now32)>0&&Arrays.asList("Pending","Unpaid","Partial").contains(filter))continue;''')
change('     rows.add(new MemberCardData(member,name,status,detail,','''     if("Advance".equals(filter))detail+=" · Future fees after "+now32+"   "+rupee(totals[3]);
     rows.add(new MemberCardData(member,name,status,detail,''')
change('  content.addView(strip);gap(content,14);','''  content.addView(strip);gap(content,14);
  if("Advance".equals(memberFilter))notice("Advance payments","Players with net cash assigned to future fee months. Each status still describes the selected month.");''')
change('       memberPanel.addView(secondaryButton("Review fee reminder",()->reminder289(item,viewedMonth)),fill());','''       LinearLayout pair32=PremiumV283Ui.compact(this)?col():row();
       Button next32=secondaryButton("Collect dues",()->payment32(item.member.id,true));
       next32.setTag("member:collect32:"+item.member.id);
       Button remind32=secondaryButton("Reminder",()->reminder289(item,viewedMonth));
       remind32.setTag("member:remind32:"+item.member.id);
       for(Button action32:new Button[]{next32,remind32}){
        action32.setSingleLine(false);pair32.addView(action32,PremiumV283Ui.compact(this)?fill():new LinearLayout.LayoutParams(0,-2,1));
       }
       memberPanel.addView(pair32,fill());''')
change('if(item.active&&("Partial".equals(item.status)||"Unpaid".equals(item.status)))','if(viewedMonth.compareTo(now32)<=0&&item.active&&("Partial".equals(item.status)||"Unpaid".equals(item.status)))')
change('memberDialog.dismiss();openPayment(m.id);','memberDialog.dismiss();payment32(m.id,true);')
change(' private void openPayment(String chosen){background(()->{requireImportedLedger();',''' private void openPayment(String chosen){payment32(chosen,false);}
 private void payment32(String chosen,boolean autofill){background(()->{requireImportedLedger();
   Fees32.Suggestion initial32=autofill?database.runInTransaction((Callable<Fees32.Suggestion>)()->new Fees32.Suggestion(
     new Fees2820(database.dao().meta(),database.dao().contributions()),chosen,java.time.YearMonth.now())):null;''')
change('   smart2820(form,dialog,who,month,amount,members,profiles);','''   Fees32.Suggestion[] held32={null};
   smart2820(form,dialog,who,month,amount,members,profiles,held32,initial32);
   close.setTag("payment:close32");who.setTag("payment:who32");''')
change('                        List<Member> members,Map<String,PremiumV26State.Profile> profiles){\n  TextView tip=', '''                        List<Member> members,Map<String,PremiumV26State.Profile> profiles,Fees32.Suggestion[] held32,Fees32.Suggestion initial32){
  TextView tip=''')
change('   for(Member m:members)if(effectiveName(m,profiles).equalsIgnoreCase(typed)){selected=m;break;}','''   for(Member m:members)if(effectiveName(m,profiles).equalsIgnoreCase(typed)){
    if(selected!=null){who.setError("Two players have this name. Choose distinct display names first.");return;}
    selected=m;
   }''')
change('    String key=index.oldest(id,java.time.YearMonth.now());\n    long pending=key==null?0:index.due(id,key);','    Fees32.Suggestion hint32=new Fees32.Suggestion(index,id,java.time.YearMonth.now());')
splice('     if(key==null){tip.setText("No open, assessed dues','    });\n   });\n  });\n  due.setTag', '''     apply32(hint32,held32,month,amount,tip);
''')
change('  form.addView(tip);gap(form,12);','''  form.addView(tip);gap(form,12);
  attachSuggestion32(who,month,amount,tip,held32);
  if(initial32!=null&&!who.getText().toString().trim().isEmpty())apply32(initial32,held32,month,amount,tip);''')
change('    String method=via.getSelectedItem().toString();\n    background(()->{\n     try{\n      int existing=', '''    String method=via.getSelectedItem().toString();
    Fees32.Suggestion checked32=held32[0];
    background(()->{
     try{
      int existing=''')
change('      long recognized=new Fees2820(database.dao().meta(),database.dao().contributions()).paid(m.id,fee);','''      Fees2820 check32=new Fees2820(database.dao().meta(),database.dao().contributions());
      if(checked32!=null&&(!m.id.equals(checked32.id)||!fee.equals(checked32.month)||!checked32.valid(check32,java.time.YearMonth.now())))
       throw new IllegalStateException("Dues changed. Reopen the payment and check the amount.");
      long recognized=check32.paid(m.id,fee);''')
change('    dues2820(dashboardMonth,display);progress28(progress,display);','    dues2820(dashboardMonth,display);progress28(progress,display,Fees32.compare(summaries));')
change(' private void progress28(Club28.Progress progress,String display){',' private void progress28(Club28.Progress progress,String display,String comparison){')
change('  gap(wrap,8);Button open=secondaryButton("Dues by age & reminders"','''  gap(wrap,8);TextView prior32=text(comparison,14,DARK,true);prior32.setTag("home:compare32");wrap.addView(prior32);
  gap(wrap,8);Button open=secondaryButton("Dues by age & reminders"''')
change('    note2820(item.name,message);','''    edit31(item.name,message,"Hello "+item.name+", please check the outstanding fee of "+rupee(fees.arrears)+" for "+dateLabel(month)+". Thank you.",fees.arrears,java.time.YearMonth.parse(month),false);''')
change('  edit31(b.name,standard,concise);','  edit31(b.name,standard,concise,b.due,a.end,true);')
change('private void edit31(String name,String initial,String shorter){','private void edit31(String name,String initial,String shorter,long amount32,java.time.YearMonth period32,boolean cumulative32){')
splice('  Button variant=secondaryButton("Use short reminder"', 'ScrollView pane=new ScrollView(this);pane.addView(body);','''  templates32(body,edit,name,initial,shorter,amount32,period32,cumulative32);
  ''')
change('  body.addView(quick,3,fill());body.addView(fast,4,fill());','''  body.addView(quick,3,fill());body.addView(fast,4,fill());
  Button combined=secondaryButton("Preview 6 months + dues",()->{});
  combined.setTag("receipt:both32");combined.setSingleLine(false);
  body.addView(combined,5,fill());
  Runnable withBalance32=()->{include.setChecked(true);sizes.check(sizes.getChildAt(1).getId());balance.setChecked(true);requestPreview.run();};''')
for key in ['options','sheet']:
 change('quick.setOnClickListener(v->{'+key+'.dismiss();requestPreview.run();});','combined.setOnClickListener(v->{'+key+'.dismiss();withBalance32.run();});\n   quick.setOnClickListener(v->{'+key+'.dismiss();requestPreview.run();});')
p.write_text(s[:s.rindex('}')]+(src/'Ui32.inc').read_text()+'}\n')
