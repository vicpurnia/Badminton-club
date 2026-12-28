from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b,n=1):
 global s
 assert s.count(a)==n,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Collections38.java',app/'Collections38.java')
p=app/'MainActivity.java';s=p.read_text()
change('    sectionHeading("Quick actions"', '''    Button fast38=button("Collect now · member totals",this::directory38);
    fast38.setTag("home:collect38");fast38.setSingleLine(false);content.addView(fast38,fill());gap(content,12);
    sectionHeading("Quick actions"''')
change('rupee(a.amounts[i]),15,GREEN,true','rupee(a.amounts[i]),15,ageInk38(i,a.amounts[i]),true')
change('rupee(b.amount[i]),14,GRAY,false','rupee(b.amount[i]),14,ageInk38(i,b.amount[i]),true')
change('body.addView(caption24);gap(body,5);','body.addView(caption24);gap(body,5);if(!legacy)captions38(body,caption24,payment);')
change('Allocate any excess to future fees','Allocate excess to future fees after review. Each advance reduces that month’s remaining fee.')
change('    TextView info=text(a.summary()', '''    if(a.future>0)body.addView(text("Existing advances already reduce the amounts offered for their fee months.",14,GREEN,true));
    TextView info=text(a.summary()''')
change('       dialog.dismiss();save34(member,plan);','''       if(plan.review.contains("Possible duplicate")){
        new AlertDialog.Builder(this).setTitle("Possible duplicate").setMessage(plan.name+" · "+rupee(plan.total)+" on "+plan.date+". Has a separate payment been received?")
         .setNegativeButton("Keep editing",null).setPositiveButton("Add separate payment",(confirm,which)->{
          if(dialog.isShowing()&&!isFinishing()&&!isDestroyed()){dialog.dismiss();save34(member,plan);}
         }).show();return;
       }
       dialog.dismiss();save34(member,plan);''')
change('      String prior36=Receipt36.duplicate(database.dao(),m.id,value,java.time.LocalDate.now().toString());','''      String day38=java.time.LocalDate.now().toString();
      String[] checked38=database.runInTransaction((Callable<String[]>)()->new String[]{
       Receipt36.duplicate(database.dao(),m.id,value,day38),Collections38.match(database.dao(),m.id,value,day38)});
      String prior36=checked38[0];''')
change('submissionId,existing,recognized);','submissionId,existing,recognized,checked38[1]);',3)
change('int reviewedCount,long reviewedNet){','int reviewedCount,long reviewedNet,String matches38){',2)
change('submissionId,reviewedCount,reviewedNet)','submissionId,reviewedCount,reviewedNet,matches38)',2)
change(' private void persistPayment(Member m,',''' private void persistPayment(Member m,String fee,long amount,String method,String submissionId,int reviewedCount,long reviewedNet){
  persistPayment(m,fee,amount,method,submissionId,reviewedCount,reviewedNet,"");
 }
 private void persistPayment(Member m,''')
change('    if(currentNet!=reviewedNet)', '''    if(!Collections38.match(dao,m.id,amount,c.receivedDate).equals(matches38))
     throw new IllegalStateException("The payment date or matching receipts changed. Review again before collecting.");
    if(currentNet!=reviewedNet)''')
p.write_text(s[:s.rindex('}')]+(src/'Ui38.inc').read_text()+'}\n')
p=app/'ClubPdf289.java';s=p.read_text()
change('     int cols=r.history.size()>8?', '''     Fees2820 fees38=dates?null:new Fees2820(meta,dao.contributions());
     int cols=r.history.size()>8?''')
change('      box(x,y,w-4,37,LIGHT,4);','''      String status38=Collections38.status(fees38,member.id,e.getKey(),YearMonth.from(today),dates,e.getValue());
      int ink38=status38.equals("DUE")||status38.equals("PART")?ALERT:e.getValue()>0?TEAL:MUTED;
      box(x,y,w-4,37,LIGHT,4);''')
change('right(num(e.getValue()),x+w-12,y+30,w-20,13,INK);i++;','''right(num(e.getValue()),x+w-12,y+30,w-20,13,INK);
      right(status38,x+w-11,y+14,32,9,ink38);i++;''')
change('Exact dates only. Advances count when paid. First and last months may be partial.','RCVD = received by date. NONE = no dated cash. Edge months can be partial.')
change('Only allocated cash is included. An advance appears in its fee month.','PART = partial. ADV = advance. SET = settled. CASH = unassessed. N/A = no bill or rate.')
p.write_text(s)
