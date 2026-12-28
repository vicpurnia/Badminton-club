package com.vinayak.badminton.nativepreview;
import java.time.YearMonth;
import java.util.*;

final class Review29 {
 static final int LIMIT=20000;
 static String warning(int payments,int expenses,int usage){
  StringBuilder result=new StringBuilder();
  int[] counts={payments,expenses,usage};
  String[] names={"Contribution entries","Expenses","Shuttle usage entries"};
  for(int i=0;i<3;i++)if(counts[i]>=18000){
   if(result.length()>0)result.append("\n");
   result.append(names[i]).append("   ").append(Club28.indian(counts[i])).append(" of 20,000 · ")
    .append(Math.max(0,LIMIT-counts[i])).append(" remaining");
  }
  if(result.length()>0)result.append("\nExport and verify a separate backup now. Keep every record. The 12 MB file limit also applies.");
  return result.toString();
 }
 static void room(int size){
  if(size>=LIMIT)throw new IllegalStateException("Backup capacity reached for this record type. No entry was added. Export and verify this ledger before continuing. Keep all historical data.");
 }
 static final class Search {
  final String text,ref,net;
  Search(String names,String period,long amount,String id,String date,String method,long original){
   ref=id.toLowerCase(Locale.ROOT);net=Long.toString(amount);
   if(date.length()==10)date+=" "+date.substring(8)+"/"+date.substring(5,7)+"/"+date.substring(0,4);
   text=(names+" "+period+" "+net+" "+ref+" "+date+" "+method+" "+original).toLowerCase(Locale.ROOT);
  }
  boolean matches(String query,String[] words,boolean flagged){
   if(query.isEmpty())return true;
   if(query.equals("!"))return flagged;
   if(query.startsWith("="))return net.equals(query.substring(1).trim());
   if(query.startsWith("#"))return query.length()>1&&ref.contains(query.substring(1));
   for(String s:words)if(!text.contains(s))return false;
   return true;
  }
 }
 static final class Month {
  final String period,capacity;
  final List<String> pending=new ArrayList<>(),unknown=new ArrayList<>(),flags=new ArrayList<>();
  final ReportMath.Result result;
  final boolean closed,eligible;
  int possible,undated;
  long outstanding,expenses,used;
  boolean usageLogged;
  Month(LedgerDao dao,String month,YearMonth today){
   LedgerMeta meta=dao.meta();period=month;
   List<ReportMath.Result> periods=ReportMath.monthly(dao,month);
   if(periods.isEmpty()||!month.equals(periods.get(periods.size()-1).month))throw new IllegalArgumentException("Choose a month with available records.");
   result=periods.get(periods.size()-1);
   for(ReportMath.Result r:periods)if(r.difference!=0)flags.add(r.month+"   ₹"+Club28.indian(r.difference));
   eligible=!YearMonth.parse(month).isAfter(today);
   List<Contribution> list=dao.contributions();Fees2820 index=new Fees2820(meta,list);
   MonthlyCloseV258.MonthState lock=index.locks.get(month);closed=lock!=null&&lock.closed();
   if(eligible)for(Member m:dao.members()){
    long due=index.due(m.id,month);
    if(due<0)unknown.add(m.name);
    else if(due>0){
     outstanding=Math.addExact(outstanding,due);
     pending.add(m.name+"   ·   "+(index.paid(m.id,month)==0?"No recorded payment":"Partial payment")+"   ·   ₹"+Club28.indian(due)+" due");
    }
   }
   Recovery27.Duplicates dup=new Recovery27.Duplicates(meta,list);
   for(Contribution c:list)if("cash".equals(c.kind)&&month.equals(c.feeMonth)){
    if(dup.ids.contains(c.id))possible++;
    if(c.approximate||c.receivedDate==null||c.receivedDate.isEmpty())undated++;
   }
   List<Expense> bills=dao.expenses();List<StockUsage> history=dao.stockUsages();
   for(Expense e:bills)if(month.equals(e.month))expenses=Math.addExact(expenses,e.amount);
   for(StockUsage u:history)if(month.equals(u.month)){usageLogged=true;used=Math.addExact(used,u.shuttles);}
   capacity=warning(list.size(),bills.size(),history.size());
  }
  String status(){
   if(!eligible)return "Future fee month · no overdue assessment";
   if(result.difference!=0||expenses!=result.expenses)return "Review the cash difference";
   if(!pending.isEmpty()||!unknown.isEmpty()||possible>0||undated>0)return "Check member records";
   return "Cash reconciles · complete the remaining checks";
  }
 }
}
