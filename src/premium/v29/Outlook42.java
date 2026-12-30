package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

final class Outlook42 {
 // Model only. Use completed months, never infer amounts from the current partial month.
 static String plan(List<ReportMath.Result> rows,YearMonth end,LocalDate today,int payers){
  if(rows.isEmpty()||end.isAfter(YearMonth.from(today)))return "Choose a recorded month.";
  YearMonth last=end.equals(YearMonth.from(today))?end.minusMonths(1):end;
  long income=0,expense=0;int count=0;
  for(ReportMath.Result r:rows){
   YearMonth m=YearMonth.parse(r.month);
   if(m.isAfter(last)||m.isBefore(last.minusMonths(2)))continue;
   income=Math.addExact(income,r.collections);expense=Math.addExact(expense,r.expenses);count++;
  }
  if(count!=3)return "Planning needs three earlier complete months.";
  long net=Math.subtractExact(income,expense);
  String share=payers==0||expense==0?"No contribution estimate":
   "Break-even share ₹"+BigDecimal.valueOf(expense).divide(BigDecimal.valueOf(3L*payers),0,RoundingMode.CEILING).toPlainString()+
   " each per month across "+payers+" assessed members";
  return last.minusMonths(2)+" – "+last+" · monthly average spend ₹"+Year31.mean(expense,3)+
    "\nNext 3 months at the same pace · "+Finance33.balance(net)+"\n"+share+
    "\nEstimate only. Assumes equal shares and unchanged costs. Rates and dues stay unchanged.";
 }
 static String supply(LocalDate today,YearMonth end,Long stock,long threshold,Map<String,Long> logs){
  if(!YearMonth.from(today).equals(end))return "Select the current month for stock planning.";
  String count=stock==null||stock<0?"Check physical stock":stock+" individual shuttles left";
  long total=0;
  for(int i=1;i<=3;i++){
   Long part=logs.get(end.minusMonths(i).toString());
   if(part==null||part<0)return count+(stock!=null&&stock>=0&&stock<=Math.max(0,threshold)?" · Low stock":"")+
    "\nAverage and run-out need three complete usage logs.";
   total=Math.addExact(total,part);
  }
  long point=threshold<0?total/3+(total%3>0?1:0):threshold;
  return count+(stock!=null&&stock>=0&&stock<=point?" · Low stock":"")+"\nAverage "+Year31.mean(total,3)+
    " used per month · last 3 completed months\n"+Period39.runway(today,end,stock,logs);
 }
 static String boundary(LedgerDao dao,YearMonth end)throws Exception{
  if(end.getMonthValue()!=12&&end.getMonthValue()!=3)throw new IllegalArgumentException("Choose March or December.");
  List<ReportMath.Result> rows=ReportMath.monthly(dao,end.plusMonths(1).toString());
  if(rows.size()<2)throw new IllegalStateException("No year boundary available.");
  ReportMath.Result last=rows.get(rows.size()-2),next=rows.get(rows.size()-1);
  if(!last.month.equals(end.toString())||!next.month.equals(end.plusMonths(1).toString())||last.closing!=next.opening)
   throw new IllegalStateException("Year boundary differs. Review the ledger before continuing.");
  return last.month+" closing ₹"+Club28.indian(last.closing)+"\n"+next.month+" opening ₹"+Club28.indian(next.opening)+
    "\nAutomatic carry-forward matches. No extra entry is needed."+
    (last.difference==0?"":"\nHistorical difference retained.");
 }
}
