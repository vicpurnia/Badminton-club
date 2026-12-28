package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Read-only presentation. Keep the statement cutoff and allocate each dated entry once. */
final class Receipt40 {
 static final DateTimeFormatter DAY=DateTimeFormatter.ofPattern("d MMM uuuu",Locale.ENGLISH);
 static final DateTimeFormatter SHORT=DateTimeFormatter.ofPattern("d MMM",Locale.ENGLISH);
 static String range(LocalDate to,int n){
  return to.minusMonths(n).plusDays(1).format(DAY)+" – "+to.format(DAY);
 }
 static boolean missing(Contribution c){
  if(c.approximate||c.receivedDate==null)return true;
  try{LocalDate.parse(c.receivedDate);return false;}catch(DateTimeException e){return true;}
 }
 // Distance of nearest positive allocation lacking an exact date, within the available spans.
 static int undated(LedgerDao dao,String id,YearMonth end){
  int nearest=13;
  List<Contribution> rows=dao.contributions();
  LedgerMeta meta=dao.meta();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,rows);
  for(Contribution c:rows)if(id.equals(c.memberId)&&"cash".equals(c.kind)&&missing(c)){
   if((changes.containsKey(c.id)?changes.get(c.id).effective:c.amount)>0)
    nearest=Math.min(nearest,distance(end,c.feeMonth));
  }
  for(LegacyEntry row:dao.legacy())if(id.equals(row.memberId)&&"cash".equals(row.kind)&&row.amount>0){
   String m="Dec25".equalsIgnoreCase(row.period)?"2025-12":row.period;
   if(m!=null&&m.compareTo(meta.openingMonth)<0)nearest=Math.min(nearest,distance(end,m));
  }
  return nearest;
 }
 static int distance(YearMonth end,String month){
  if(month!=null)for(int i=0;i<12;i++)if(end.minusMonths(i).toString().equals(month))return i+1;
  return 13;
 }
 static String status(String code){
  switch(code){
   case "PAID":return "Paid";
   case "ADV":return "Advance";
   case "PART":return "Part paid";
   case "DUE":return "Due";
   case "SET":return "Settled";
   case "CASH":return "Received";
   case "N/A":return "No bill or rate";
   default:return "Future";
  }
 }
 final String[] labels,states;
 final long[] cash;
 final String scope;
 Receipt40(Receipt36 r,int n,boolean dates,LocalDate end,Fees2820 fees,String id){
  labels=new String[n];states=new String[n];cash=new long[n];
  scope=dates?range(end,n)+"   /   Actual payment dates":r.scope;
  int i=0;
  if(dates){
   // Anchor every boundary to the original cutoff. Repeated subtraction drifts at month end.
   for(;i<n;i++){
    LocalDate start=end.minusMonths(n-i).plusDays(1),last=end.minusMonths(n-i-1);
    labels[i]=start.format(SHORT)+" – "+last.format(SHORT);
    for(Club28.Entry e:r.dated)if(!e.date.isBefore(start)&&!e.date.isAfter(last))
     cash[i]=Math.addExact(cash[i],e.net);
    states[i]=cash[i]>0?"Received":"No dated cash";
   }
  }else for(Map.Entry<YearMonth,Long> e:r.history.entrySet()){
   labels[i]=e.getKey().format(Period289.LABEL);cash[i]=e.getValue();
   states[i]=status(Collections38.status(fees,id,e.getKey(),YearMonth.from(end),false,cash[i]));i++;
  }
  long sum=0;for(long value:cash)sum=Math.addExact(sum,value);
  if(i!=n||sum!=r.total)throw new IllegalStateException("Reopen this receipt to refresh the history.");
 }
}
