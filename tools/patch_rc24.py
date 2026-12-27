from pathlib import Path
import shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
src=Path("src/premium/v29")
shutil.copyfile(src/"PeriodSummary24.java",app/"PeriodSummary24.java")
def replace(a,b,n=1):
 global s
 assert s.count(a)==n,(a,s.count(a))
 s=s.replace(a,b)
def splice(a,b,new):
 global s
 i=s.index(a)
 j=s.index(b,i)
 s=s[:i]+new+s[j:]
p=app/"ClubPdf289.java"
s=p.read_text()
# Preserve the file attachment entry point for the pre-existing compatibility tests.
replace("   if(size!=0){",'''   return finish24(ctx,doc,dao,member,anchor,size,balance,message);
  }finally{doc.close();}
 }
 File finish24(Context ctx,PdfDocument doc,LedgerDao dao,Member member,String anchor,int size,boolean balance,String message)throws Exception{
  LedgerMeta meta=dao.meta();
  Period289.History h=size==0?null:history(dao,member.id,anchor,size);
  YearMonth opening=YearMonth.parse(meta.openingMonth);
   if(size!=0){''')
splice('  LedgerMeta meta=dao.meta();\n  Period289.History h=size==0','  PdfDocument doc=new PdfDocument();','')
replace('   return save(ctx,doc,"Receipt_private_",count);\n  }finally{doc.close();}', '   return save(ctx,doc,"Receipt_private_",count);')
i=s.index('   PdfDocument.Page page=',s.index(' File standardReceipt('))
j=s.index('   return save(ctx,doc,"Member_receipt_',i)
drawing=s[i:j]
s=s[:i]+'   drawCash24(doc,person,payment,meta,copy);\n'+s[j:]
s=s[:s.rindex('}')]+''' void drawCash24(PdfDocument doc,Member person,Contribution payment,LedgerMeta meta,boolean copy){
'''+drawing+' }\n'+(src/'Receipt24.inc').read_text()+(src/'Trend24.inc').read_text()+'}\n'
replace('  for(ReportMath.Result r:ReportMath.monthly(dao,period.last.toString()))if(period.includes(r.month)){','''  List<ReportMath.Result> monthly=ReportMath.monthly(dao,period.last.toString());
  StringBuilder marked=new StringBuilder();
  for(ReportMath.Result r:monthly)if(period.includes(r.month)){
   if(r.difference!=0&&flags<3){if(marked.length()>0)marked.append(", ");marked.append(r.month);}''')
replace('  int pages=Math.max(1,(members.size()+15)/16);','''  if(flags>3)marked.append(" +").append(flags-3);
  PeriodSummary24 summary=new PeriodSummary24(meta,members,entries,period.first,period.last,YearMonth.now());
  List<ReportMath.Result> trend=rows.size()==1?monthly.subList(Math.max(0,monthly.size()-6),monthly.size()):rows;
  int pages=Math.max(1,(members.size()+15)/16);''')
replace('int y=187+19*i;if(i++%2==0)box(401,y,414,19,LIGHT,2);','int y=187+15*i;if(i++%2==0)box(401,y,414,15,LIGHT,2);')
splice('     if(rows.size()<=3){','    }finally{doc.finishPage(page);}', '''     trend24(trend,bought,shuttleCost,other,packCount,used,!usage.isEmpty(),Math.max(247,190+15*rows.size()));
     periodFooter24(summary,Math.subtractExact(income,memberTotal),flags,marked.toString());
''')
replace('left("MONTHLY TREND",411','left(trend.size()==1?"MONTHLY TOTALS":"MONTHLY TREND",411')
replace('Gap = official collections less member cash. Green and red bars share one scale. Only matching months enter the comparison.', 'Gap = ledger collections less member cash. Original totals are preserved. Both bars use the same scale.')
p.write_text(s)
p=app/'MainActivity.java'
s=p.read_text()
replace('String filename,RunnablePdf original,boolean legacy){','Contribution payment,LegacyEntry historical,boolean copy){\n  boolean legacy=historical!=null;')
splice('  receiptOptions(member,payment.feeMonth,',' }\n private void shareHistoricalStatement','  receiptOptions(member,payment.feeMonth,payment,null,true);\n')
splice('  receiptOptions(member,reportMonth,',' }\n\n private static final class ReceiptIndexLine','  receiptOptions(member,reportMonth,null,historical,true);\n')
replace('receiptOptions(m,c.feeMonth,"Receipt_"+c.id+".pdf",()->renderCashReceipt(m,c,false),false);','receiptOptions(m,c.feeMonth,c,null,false);')
replace('CashCorrectionPdfV256.make(this,member,found,dao.meta(),state):','new ClubPdf289().compose24(this,dao,member,found.feeMonth,found,null,true,0,false,""):')
replace('  body.addView(custom);gap(body,8);','''  body.addView(custom);gap(body,8);
  EditText caption24=PremiumV283Ui.field(this);caption24.setSaveEnabled(false);caption24.setTag("receipt:whatsapp");
  caption24.setHint("Optional WhatsApp caption");caption24.setMaxLines(3);
  caption24.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(160)});
  body.addView(caption24);gap(body,5);
  body.addView(text("Only the WhatsApp button includes this caption. The PDF and other sharing options leave it out.",13,GRAY,false));gap(body,9);''')
splice('     File base=original.make();','   };\n  String heading=legacy?', '''     return new ClubPdf289().compose24(this,database.dao(),member,anchor,payment,historical,copy,size,showBalance,privateNote);
    }),member.name+" · "+(legacy?"Statement":"Receipt")+(size==0?"":" + "+size+" mo")+(showBalance?" + dues":"")+(privateNote.isEmpty()?"":" + note"),Rules2820.note(caption24.getText().toString()));
''')
replace('previewPdf(renderer,"PDF preview");','previewPdf(renderer,"PDF preview","");')
replace('private void previewPdf(RunnablePdf renderer,String caption){','private void previewPdf(RunnablePdf renderer,String caption,String chat){')
replace('new Preview2815(this,copy,pages,caption);','new Preview2815(this,copy,pages,caption,chat);')
replace('   Fees2820.Month dashboardMonth=', '''   PeriodSummary24 position24=new PeriodSummary24(meta,members,payments,java.time.YearMonth.parse(meta.openingMonth),java.time.YearMonth.parse(display),java.time.YearMonth.now());
   Fees2820.Month dashboardMonth=''')
replace('    dues2820(dashboardMonth,display);','''    dues2820(dashboardMonth,display);
    LinearLayout summary=col();summary.setTag("home:summary24");
    summary.addView(text("Assessed dues · "+position24.dueText(),16,DARK,true));gap(summary,6);
    summary.addView(text("Through "+dateLabel(Rules2820.until(java.time.YearMonth.parse(display),java.time.YearMonth.now()).toString())+" from ledger opening. Unrated member months excluded · "+position24.unknown,13,GRAY,false));gap(summary,10);
    summary.addView(text("Future fee payments · "+rupee(position24.future),16,GREEN,true));
    summary.addView(text("All fee months after this calendar month. Advances stay with the chosen month.",13,GRAY,false));panel(content,summary);''')
p.write_text(s)
p=app/'Preview2815.java'
s=p.read_text()
replace(' Preview2815(Activity owner,PremiumV2799PdfShare.Share source,int pages,String caption){',''' final String chat;
 Preview2815(Activity owner,PremiumV2799PdfShare.Share source,int pages,String caption){this(owner,source,pages,caption,"");}
 Preview2815(Activity owner,PremiumV2799PdfShare.Share source,int pages,String caption,String chat){
  this.chat=Rules2820.note(chat);''')
replace('  LinearLayout share=line(root);','''  if(!this.chat.isEmpty()){
   TextView msg=label("WhatsApp  ·  "+this.chat);msg.setMaxLines(2);msg.setEllipsize(android.text.TextUtils.TruncateAt.END);
   msg.setTag("preview:caption");msg.setOnClickListener(v->new AlertDialog.Builder(owner).setTitle("WhatsApp caption").setMessage(this.chat).setPositiveButton("Close",null).show());
   root.addView(msg);
  }
  LinearLayout share=line(root);''')
replace('  if(pkg!=null&&!', '''  return attachment(ctx,copy,pkg,"");
 }
 static Intent attachment(android.content.Context ctx,PremiumV2799PdfShare.Share copy,String pkg,String message){
  if(pkg!=null&&!''')
replace('  if(pkg!=null)payload.setPackage(pkg);','''  if(pkg!=null){
   payload.setPackage(pkg);
   String clean=Rules2820.note(message);
   if(!clean.isEmpty())payload.putExtra(Intent.EXTRA_TEXT,clean);
  }''')
for pkg in ('com.whatsapp','com.whatsapp.w4b'):
 replace('attachment(owner,copy,"'+pkg+'")','attachment(owner,copy,"'+pkg+'",chat)')
p.write_text(s)
print("RC24 composed text PDFs, independent optional caption and fee-period summary.")
