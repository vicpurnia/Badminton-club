package com.vinayak.badminton.nativepreview;
import java.math.BigInteger;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

final class Club28 {
 static String indian(long amount){
  String s=Long.toString(amount);int start=amount<0?1:0;
  if(s.length()-start<=3)return s;
  StringBuilder out=new StringBuilder();
  for(int i=0;i<s.length();i++){
   int left=s.length()-i;
   if(i>start&&left>=3&&(left-3)%2==0)out.append(',');
   out.append(s.charAt(i));
  }
  return out.toString();
 }
 static int age(YearMonth fee,YearMonth end){
  long n=ChronoUnit.MONTHS.between(fee,end);
  if(n<0)throw new IllegalArgumentException("Future fees cannot be overdue");
  return n<3?(int)n:n<5?3:4;
 }
 static final String[] AGES={"1 month","2 months","3 months","4–5 months","6+ months"};
 static final class Balance {
  final Member member;final String name;final boolean active;
  final long[] amount=new long[5];
  final List<String> months=new ArrayList<>();
  long due;
  Balance(Member m,PremiumV26State.Profile p){member=m;name=p==null?m.name:p.name;active=p==null?m.active:p.active;}
  void add(YearMonth fee,YearMonth end,long value){
   if(value<=0)return;
   int i=age(fee,end);amount[i]=Math.addExact(amount[i],value);
   due=Math.addExact(due,value);months.add(fee.format(Period289.LABEL));
  }
  String reminder(String club,YearMonth through){
   if(!active||due==0)throw new IllegalArgumentException("No payable balance for this active member.");
   return "Hello "+name+", our "+club+" records show ₹"+indian(due)+" outstanding through "+through.format(Period289.LABEL)+
    (months.size()<=6?" ("+String.join(", ",months)+")":" across "+months.size()+" fee months")+
    ". If you have already paid, please share the payment details so we can check. Thank you.";
  }
 }
 static final class Progress {
  long target,covered;int unknown,assessed;
  Progress(Fees2820 index,List<Member> roster,YearMonth at){
   String key=at.toString();
   if(at.isBefore(index.opening))return;
   for(Member m:roster){
    if(!PremiumV26State.billableMonth(index.raw,m.id,key))continue;
    long rate=PremiumV26State.rateFor(index.policies,m.id,key);
    if(rate<0){unknown++;continue;}
    long waived=index.credits.getOrDefault(m.id,Collections.emptyMap()).getOrDefault(key,0L);
    long net=Rules2820.due(rate,waived,0);
    target=Math.addExact(target,net);
    covered=Math.addExact(covered,Math.min(net,index.paid(m.id,key)));
    assessed++;
   }
  }
  int percent(){return target==0?0:BigInteger.valueOf(covered).multiply(BigInteger.valueOf(100)).divide(BigInteger.valueOf(target)).intValue();}
  String label(){return target==0?(assessed==0?"No assessed fees":"No fee payable"):percent()+"% collected   ·   ₹"+indian(covered)+" of ₹"+indian(target);}
 }
 static final class Ageing {
  final List<Balance> pending=new ArrayList<>();
  final YearMonth end;
  final String club;
  long total;int unrated;
  final long[] amounts=new long[5];
  Ageing(LedgerDao dao,String selected,YearMonth now){
   LedgerMeta meta=dao.meta();club=meta.club;
   Fees2820 index=new Fees2820(meta,dao.contributions());
   end=Rules2820.until(YearMonth.parse(selected),now);
   if(end.isBefore(index.opening))throw new IllegalArgumentException("Select a month within the ledger.");
   List<Member> roster=dao.members();Set<String> known=new HashSet<>();for(Member m:roster)known.add(m.id);
   Map<String,PremiumV26State.Profile> profiles=PremiumV26State.profiles(index.raw,known);
   for(Member m:roster){
    Balance b=new Balance(m,profiles.get(m.id));
    for(YearMonth k=index.opening;!k.isAfter(end);k=k.plusMonths(1)){
     long value=index.due(m.id,k.toString());
     if(value<0)unrated++;else b.add(k,end,value);
    }
    if(b.due>0){
     pending.add(b);total=Math.addExact(total,b.due);
     for(int i=0;i<5;i++)amounts[i]=Math.addExact(amounts[i],b.amount[i]);
    }
   }
   pending.sort(Comparator.comparingLong((Balance b)->b.due).reversed().thenComparing(b->b.name));
  }
 }
 static String forecast(YearMonth selected,YearMonth now,Long remaining,Map<String,Long> usage){
  if(remaining==null||selected.isAfter(now))return "";
  if(remaining<=0)return "No recorded stock available. Check the physical count before play.";
  YearMonth end=selected.equals(now)?now.minusMonths(1):selected;
  long used=0;
  for(int i=0;i<3;i++){
   Long n=usage.get(end.minusMonths(i).toString());
   if(n==null||n<0)return "Log all three completed months through "+end.format(Period289.LABEL)+" for a usage-based warning.";
   used=Math.addExact(used,n);
  }
  if(used==0)return "No usage in the three completed months. Check the physical count.";
  long month=(used-1)/3+1;
  return (remaining<=month?"Low stock · check supplies before the next session. ":"")+
   "About "+Math.round(remaining*91.31/used)+" days of cover at the last three completed months’ pace. "+
   "One month needs about "+indian(month)+" shuttles.";
 }
 static final class Entry {
  final LocalDate date;final String fee;final long net;
  Entry(LocalDate d,String f,long n){date=d;fee=f;net=n;}
 }
 static final class Statement {
  final String name,club;
  final LocalDate from,to;
  final List<Entry> items=new ArrayList<>();
  final SortedMap<YearMonth,Long> received=new TreeMap<>();
  long total;
  Statement(LedgerDao dao,String id,LocalDate start,LocalDate end){
   if(start==null||end==null||start.isAfter(end))throw new IllegalArgumentException("Choose a valid start and end date.");
   from=start;to=end;
   LedgerMeta meta=dao.meta();club=meta.club;
   Member found=null;for(Member m:dao.members())if(m.id.equals(id))found=m;
   if(found==null)throw new IllegalArgumentException("Reopen the member record.");
   name=found.name;
   List<Contribution> rows=dao.contributions();
   Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,rows);
   for(Contribution c:rows){
    if(!id.equals(c.memberId)||!"cash".equals(c.kind)||c.approximate||c.receivedDate==null)continue;
    LocalDate date;try{date=LocalDate.parse(c.receivedDate);}catch(DateTimeException e){continue;}
    if(date.isBefore(start)||date.isAfter(end))continue;
    long n=changes.containsKey(c.id)?changes.get(c.id).effective:c.amount;
    if(n<=0)continue;
    items.add(new Entry(date,c.feeMonth,n));
    received.merge(YearMonth.from(date),n,Math::addExact);total=Math.addExact(total,n);
   }
   items.sort(Comparator.comparing((Entry a)->a.date).thenComparing(a->a.fee));
  }
 }
}
