package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;
import java.math.BigInteger;

/** Summary of recorded fee months. The playing-day count is local to this report. */
final class Period39 {
 static final String[] NAMES={"Monthly","Quarterly","Calendar year","April year"};
 final Year35 y;
 final int kind;
 final YearMonth start;
 final Map<String,Long> usage=new HashMap<>();
 int logged;long used;
 final String projection;
 final LocalDate today;
 static YearMonth start(YearMonth m,int kind){
  switch(kind){
   case 0:return m;
   case 1:return m.minusMonths((m.getMonthValue()-1)%3);
   case 2:case 3:return Period289.yearStart(m,kind==3);
   default:throw new IllegalArgumentException("Choose a report.");
  }
 }
 static String runway(LocalDate now,YearMonth end,Long stock,Map<String,Long> usage){
  if(!end.equals(YearMonth.from(now)))return "Forecast only for the current month";
  if(stock==null||stock<0)return "Check stock before projecting run-out";
  if(stock==0)return "No shuttles left in recorded stock";
  long total=0;int days=0;
  for(int i=1;i<=3;i++){
   YearMonth at=end.minusMonths(i);Long n=usage.get(at.toString());
   if(n==null||n<0)return "Forecast needs 3 complete usage logs";
   total=Math.addExact(total,n);days+=at.lengthOfMonth();
  }
  if(total==0)return "No recent use to project";
  BigInteger span=BigInteger.valueOf(stock).multiply(BigInteger.valueOf(days)).divide(BigInteger.valueOf(total));
  if(span.compareTo(BigInteger.valueOf(36525))>0)return "Beyond reliable forecast range";
  return stock+" left · "+span+" full days · est. empty "+now.plusDays(span.longValue());
 }
 Period39(LedgerDao dao,YearMonth end,int type,LocalDate date)throws Exception{
  kind=type;today=date;start=start(end,type);
  y=new Year35(dao,end,type==3,today,start);
  List<StockUsage> logs=dao.stockUsages();
  for(StockUsage u:logs)usage.merge(u.month,(long)u.shuttles,Math::addExact);
  for(Year35.Line l:y.lines){
   Long n=usage.get(l.cash.month);if(n!=null){logged++;used=Math.addExact(used,n);}
  }
  String raw=dao.meta().inventoryStockJson;
  Long stock=null;
  if(end.equals(YearMonth.from(today))&&InventoryCheckpoint.read(raw)!=null){
   StockReconciliationV257.Position p=StockReconciliationV257.calculate(raw,end.toString(),dao.expenses(),dao.contributions(),logs);
   if(p!=null)stock=Long.valueOf(p.remainingShuttles);
  }
  projection=runway(today,end,stock,usage);
 }
 String coverage(){
  int months=kind==0?1:kind==1?3:12;
  boolean partial=!start.equals(y.first)||y.lines.size()!=months||today.isBefore(y.last.atEndOfMonth());
  return y.lines.size()+" of "+months+(months==1?" month":" months")+"   /   "+(partial?"Partial period":"Full period");
 }
 String usageLine(){return logged==0?"No usage logs":Club28.indian(used)+" shuttles logged · "+logged+"/"+y.lines.size()+(y.lines.size()==1?" month":" months");}
 static String verifyTimeline(LedgerDao dao,String end,long expected)throws Exception{
  List<ReportMath.Result> timeline=ReportMath.monthly(dao,end);
  ReportMath.Result prev=null;
  for(ReportMath.Result r:timeline){
   if(prev!=null&&(!YearMonth.parse(prev.month).plusMonths(1).toString().equals(r.month)||r.opening!=prev.closing))
    throw new IllegalStateException("Recovered monthly opening mismatch");
   if(Math.addExact(r.opening,Math.subtractExact(r.collections,r.expenses))!=r.closing)
    throw new IllegalStateException("Recovered cash mismatch");
   prev=r;
  }
  if(prev==null||!end.equals(prev.month)||prev.closing!=expected)throw new IllegalStateException("Recovered closing mismatch");
  return timeline.size()+" monthly balances reconciled.";
 }
}
