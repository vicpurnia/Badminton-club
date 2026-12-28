package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

final class Receipt36 {
 static String base(String id){return Collection34.grouped(id)?id.substring(0,id.lastIndexOf('-')):id;}
 // Display and search only. Full IDs remain authoritative.
 static String code(String id){
  String s=UUID.nameUUIDFromBytes(base(id).getBytes(StandardCharsets.UTF_8)).toString().replace("-","").toUpperCase(Locale.ROOT);
  return "R"+s.substring(0,5)+"-"+s.substring(5,10);
 }
 static String duplicate(LedgerDao dao,String who,long value,String day){
  List<Contribution> rows=dao.contributions();
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(dao.meta().inventoryStockJson,rows);
  Map<String,Long> amounts=new LinkedHashMap<>();
  for(Contribution c:rows)if(who.equals(c.memberId)&&"cash".equals(c.kind)&&!c.approximate&&day.equals(c.receivedDate)){
   long n=changes.containsKey(c.id)?changes.get(c.id).effective:c.amount;
   amounts.merge(base(c.id),n,Math::addExact);
  }
  for(Map.Entry<String,Long> e:amounts.entrySet())if(e.getValue()==value)
   return "Possible duplicate · check "+code(e.getKey())+". Same member, payment date and total, including other fee months.";
  return "";
 }
 final List<Contribution> parts;
 final long[] amounts;
 final LinkedHashMap<YearMonth,Long> history=new LinkedHashMap<>();
 final String reference,date,method,scope;
 final boolean exact;
 long original,net,total;
 Receipt36(LedgerDao dao,Member member,Contribution selected,int months,boolean dates,LocalDate today){
  if(months!=0&&months!=3&&months!=6&&months!=12)throw new IllegalArgumentException("Choose 3, 6 or 12 months.");
  List<Contribution> rows=dao.contributions();Contribution found=null;
  for(Contribution c:rows)if(c.id.equals(selected.id)){found=c;break;}
  if(found==null||!member.id.equals(found.memberId)||!member.id.equals(selected.memberId)||!"cash".equals(found.kind)||found.amount<=0||
     !found.feeMonth.equals(selected.feeMonth))throw new IllegalArgumentException("Reopen this member’s receipt.");
  parts=Collection34.grouped(found.id)?Collection34.group(rows,found):Collections.singletonList(found);
  reference=code(found.id);method=found.method==null?"":found.method;
  LocalDate day=null;
  if(!found.approximate&&found.receivedDate!=null)try{day=LocalDate.parse(found.receivedDate);}catch(DateTimeException ignored){}
  exact=day!=null;date=exact?day.toString():"Exact date unavailable";
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(dao.meta().inventoryStockJson,rows);
  amounts=new long[parts.size()];
  for(int i=0;i<amounts.length;i++){
   Contribution c=parts.get(i);original=Math.addExact(original,c.amount);
   amounts[i]=changes.containsKey(c.id)?changes.get(c.id).effective:c.amount;
   net=Math.addExact(net,amounts[i]);
  }
  if(months==0){scope="";return;}
  if(dates){
   LocalDate start=today.minusMonths(months).plusDays(1);
   Club28.Statement h=new Club28.Statement(dao,member.id,start,today);
   for(YearMonth m=YearMonth.from(start);!m.isAfter(YearMonth.from(today));m=m.plusMonths(1))
    history.put(m,h.received.getOrDefault(m,0L));
   total=h.total;scope=start+" to "+today+"   /   Actual payment dates";
  }else{
   Period289.History h=ClubPdf289.history(dao,member.id,parts.get(parts.size()-1).feeMonth,months);
   for(int i=0;i<months;i++)history.put(h.at(i),h.cash[i]);
   total=h.total();scope=h.at(0).format(Period289.LABEL)+" to "+h.end.format(Period289.LABEL)+"   /   Allocated fee months";
  }
 }
}
