from pathlib import Path
import shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def change(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
shutil.copyfile(src/'Receipt36.java',app/'Receipt36.java')
p=app/'MainActivity.java';s=p.read_text()
change('Grouped statement. Optional history ends at the reporting month unless you choose actual dates through today.','Grouped statement. History starts with exact dates through today. Untick actual dates for fee months.')
change('Receipt only by default. Optional history can cover fee months or actual payments through today.','Receipt only by default. For one page, choose history or balance below. Use the full preview for itemised payments or a private note.')
change('One receipt includes every allocated month. Optional history ends in "+anchor+" unless you select actual dates.','One payment includes every allocation. If using fee months, history ends in "+anchor+".')
change('rolling.setText("Use actual payment dates through today")','rolling.setChecked(true);rolling.setText("Use actual payment dates through today (untick for fee months)")')
change('details.setChecked(false);rolling.setChecked(false);','details.setChecked(false);rolling.setChecked(true);')
change('History uses fee months unless you choose actual dates. Approximate dates and grouped amounts are excluded from date ranges. Check the recipient.','Actual dates exclude undated entries, approximate dates and grouped archives. Check the recipient before sharing.')
change('details.setChecked(true);\n   requestPreview.run();','rolling.setChecked(false);details.setChecked(true);\n   requestPreview.run();')
change('Preview 6 months with dates','6 fee months · itemised dates')
change('  String heading=legacy?', '''  Button single36=button("WhatsApp · one-page preview",()->{});
  single36.setTag("receipt:compact36");single36.setSingleLine(false);
  if(!legacy)body.addView(single36,3,fill());
  java.util.function.Consumer<Runnable> open36=close->{
   if(details.isChecked()||!custom.getText().toString().trim().isEmpty()){
    Toast.makeText(this,"Use Preview for itemised payments or a private note, or clear those options.",Toast.LENGTH_LONG).show();return;
   }
   int span=include.isChecked()?(int)sizes.findViewById(sizes.getCheckedRadioButtonId()).getTag():0;
   boolean dates36=rolling.isChecked(),extras36=balance.isChecked();
   String caption=Rules2820.note(caption24.getText().toString());
   close.run();
   previewPdf(()->database.runInTransaction((java.util.concurrent.Callable<File>)()->new ClubPdf289().compact36(this,database.dao(),member,payment,copy,span,dates36,extras36,now28)),
    member.name+" · "+Receipt36.code(payment.id)+(span==0?"":" · "+span+" mo")+(extras36?" · dues":""),caption);
  };
  String heading=legacy?''')
change('   combined.setOnClickListener(v->{options.dismiss();','   single36.setOnClickListener(v->open36.accept(options::dismiss));\n   combined.setOnClickListener(v->{options.dismiss();')
change('  combined.setOnClickListener(v->{sheet.dismiss();','  single36.setOnClickListener(v->open36.accept(sheet::dismiss));\n  combined.setOnClickListener(v->{sheet.dismiss();')
change('c==null?"":c.id,c==null||c.approximate','c==null?"":c.id+" "+Receipt36.code(c.id),c==null||c.approximate')
change('detail="Fee month "+period+', 'detail=Receipt36.code(c.id)+" · Fee month "+period+')
change('      boolean advanced=java.time.YearMonth.parse(fee)', '''      String prior36=Receipt36.duplicate(database.dao(),m.id,value,java.time.LocalDate.now().toString());
      boolean advanced=java.time.YearMonth.parse(fee)''')
change('       if(existing>0)new AlertDialog.Builder(this).setTitle("Contribution already recorded")','       if(existing>0||!prior36.isEmpty())new AlertDialog.Builder(this).setTitle("Contribution already recorded")')
change('".")+" Add only if separately received."+duplicate27)', '".")+" Add only if separately received."+duplicate27+(prior36.isEmpty()?"":"\\n"+prior36))')
p.write_text(s)
p=app/'ClubPdf289.java';s=p.read_text()
change('"PAYMENT METHOD","ENTRY REFERENCE"', '"PAYMENT METHOD","ENTRY REFERENCE   /   "+Receipt36.code(payment.id)')
change('"PAYMENT DATE","ENTRY REFERENCE","LATEST ACTION"', '"PAYMENT DATE","ENTRY REFERENCE   /   "+Receipt36.code(row.id),"LATEST ACTION"')
change('left("Payment reference",34,725', 'left("Payment reference   /   "+Receipt36.code(row.id),34,725')
p.write_text(s[:s.rindex('}')]+(src/'Pdf36.inc').read_text()+'}\n')
