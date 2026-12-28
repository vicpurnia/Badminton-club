package com.vinayak.badminton.nativepreview;
import java.time.YearMonth;
import java.util.*;
import java.math.*;
final class Year31 {
 static class Cell {
  final YearMonth month;
  String status;
  long paid,due,gift,bought,spent,used;
  boolean logged;
  Cell(YearMonth m){month=m;}
 }
 final Cell[] cells=new Cell[12];
 final YearMonth first,last,opening;
 final String club;
 String name;
 long paid,due,gift,bought,spent,used;
 int assessed,unknown,logged;
 Year31(LedgerDao dao,YearMonth start){
  first=start;last=start.plusMonths(11);
  LedgerMeta meta=dao.meta();club=meta.club;opening=YearMonth.parse(meta.openingMonth);
  for(int i=0;i<12;i++)cells[i]=new Cell(first.plusMonths(i));
 }
 Cell find(String key){
  if(key==null||key.compareTo(first.toString())<0||key.compareTo(last.toString())>0||key.compareTo(opening.toString())<0)return null;
  return cells[(int)java.time.temporal.ChronoUnit.MONTHS.between(first,YearMonth.parse(key))];
 }
 static Year31 member(LedgerDao dao,String id,YearMonth chosen,boolean fiscal,YearMonth now){
  Year31 y=new Year31(dao,Period289.yearStart(chosen,fiscal));
  LedgerMeta meta=dao.meta();Set<String> known=new HashSet<>();
  for(Member m:dao.members()){known.add(m.id);if(m.id.equals(id))y.name=m.name;}
  if(y.name==null)throw new IllegalArgumentException("Reopen the member.");
  List<Contribution> rows=dao.contributions();
  Fees2820 index=new Fees2820(meta,rows);
  PremiumV26State.Profile profile=PremiumV26State.profiles(index.raw,known).get(id);
  if(profile!=null)y.name=profile.name;
  for(Contribution c:rows)if(id.equals(c.memberId)&&"packs".equals(c.kind)){
   Cell m=y.find(c.feeMonth);if(m!=null){m.gift=Math.addExact(m.gift,c.amount);y.gift=Math.addExact(y.gift,c.amount);}
  }
  for(Cell m:y.cells){
   if(m.month.isBefore(y.opening)){m.status="No data";continue;}
   String key=m.month.toString();
   m.paid=index.paid(id,key);y.paid=Math.addExact(y.paid,m.paid);
   if(m.month.isAfter(now)){m.status=m.paid>0?"Advance":"Later";continue;}
   if(!PremiumV26State.billableMonth(index.raw,id,key)){m.status="Not billed";continue;}
   long due=index.dueForBillable29(id,key);
   if(due<0){m.status="No rate";y.unknown++;continue;}
   y.assessed++;m.due=due;y.due=Math.addExact(y.due,due);
   m.status=due>0?(m.paid>0?"Partial":"Unpaid"):(m.paid>0?"Paid":"Settled");
  }
  return y;
 }
 static Year31 stock(LedgerDao dao,YearMonth end){
  Year31 y=new Year31(dao,end.minusMonths(11));
  for(Expense e:dao.expenses())if(e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
   Cell m=y.find(e.month);if(m==null)continue;
   m.spent=Math.addExact(m.spent,e.amount);m.bought=Math.addExact(m.bought,e.quantity);
   y.spent=Math.addExact(y.spent,e.amount);y.bought=Math.addExact(y.bought,e.quantity);
  }
  for(Contribution c:dao.contributions())if("packs".equals(c.kind)){
   Cell m=y.find(c.feeMonth);if(m==null)continue;
   m.gift=Math.addExact(m.gift,c.amount);y.gift=Math.addExact(y.gift,c.amount);
  }
  for(StockUsage u:dao.stockUsages()){
   Cell m=y.find(u.month);if(m==null)continue;
   if(!m.logged){m.logged=true;y.logged++;}
   m.used=Math.addExact(m.used,u.shuttles);y.used=Math.addExact(y.used,u.shuttles);
  }
  return y;
 }
 static String mean(long value,long count){
  if(count==0)return "—";
  return BigDecimal.valueOf(value).divide(BigDecimal.valueOf(count),2,RoundingMode.HALF_UP).toPlainString();
 }
}
