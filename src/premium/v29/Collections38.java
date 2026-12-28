package com.vinayak.badminton.nativepreview;
import java.util.*;
import java.time.YearMonth;

final class Collections38 {
 static final class Total {
  final Member member;final String name;final boolean active;
  long cash,packs,due,advance;int missing;
  Total(Member m,PremiumV26State.Profile p){
   member=m;name=p==null?m.name:p.name;active=p==null?m.active:p.active;
  }
  void add(String kind,long value){
   if("cash".equals(kind))cash=Math.addExact(cash,value);
   if("packs".equals(kind))packs=Math.addExact(packs,value);
  }
  String label(){
   return name+"   ·   "+member.id+(active?"":"   ·   Archived")+"\nLifetime net cash ₹"+Club28.indian(cash)+"   ·   "+packs+" donated packs"+
    "\nOutstanding ₹"+Club28.indian(due)+"   ·   Paid ahead ₹"+Club28.indian(advance)+(missing>0?"\nUnrated months excluded "+missing:"");
  }
 }
 static List<Total> totals(LedgerDao dao,YearMonth now){
  LedgerMeta meta=dao.meta();List<Contribution> payments=dao.contributions();List<Member> roster=dao.members();
  Map<String,CashCorrectionsV256.State> states=CashCorrectionsV256.states(meta.inventoryStockJson,payments);
  Fees2820 fees=new Fees2820(meta,payments,states);
  Set<String> ids=new HashSet<>();for(Member m:roster)ids.add(m.id);
  Map<String,PremiumV26State.Profile> profiles=PremiumV26State.profiles(fees.raw,ids);
  Map<String,Total> all=new LinkedHashMap<>();
  for(Member m:roster){
   Total t=new Total(m,profiles.get(m.id));all.put(m.id,t);
   for(YearMonth at=fees.opening;!at.isAfter(now);at=at.plusMonths(1)){
    long n=fees.due(m.id,at.toString());if(n<0)t.missing++;else t.due=Math.addExact(t.due,n);
   }
  }
  for(LegacyEntry l:dao.legacy()){Total t=all.get(l.memberId);if(t!=null)t.add(l.kind,l.amount);}
  for(Contribution c:payments){
   Total t=all.get(c.memberId);if(t==null)continue;
   long n=states.containsKey(c.id)?states.get(c.id).effective:c.amount;t.add(c.kind,n);
   if("cash".equals(c.kind)&&c.feeMonth.compareTo(now.toString())>0)t.advance=Math.addExact(t.advance,n);
  }
  List<Total> list=new ArrayList<>(all.values());
  list.sort(Comparator.comparing(t->t.name,String.CASE_INSENSITIVE_ORDER));return list;
 }
 static String status(Fees2820 fees,String id,YearMonth at,YearMonth now,boolean dates,long paid){
  if(dates)return paid>0?"RCVD":"NONE";
  String month=at.toString();
  if(at.isAfter(now))return paid>0?"ADV":"–";
  if(at.isBefore(fees.opening)||!PremiumV26State.billableMonth(fees.raw,id,month))return paid>0?"CASH":"N/A";
  long due=fees.dueForBillable29(id,month);
  if(due<0)return paid>0?"CASH":"N/A";
  if(due>0)return paid>0?"PART":"DUE";
  return paid>0?"PAID":"SET";
 }
 static String thanks(String id,boolean hindi){
  String ref=Receipt36.code(id);
  return hindi?"धन्यवाद। आपके बैडमिंटन शुल्क की रसीद "+ref+" संलग्न है। कृपया राशि और विवरण जाँच लें।":
    "Thank you. Your badminton fee receipt "+ref+" is attached. Please check the amount and details.";
 }
 static String match(LedgerDao dao,String id,long amount,String date){
  List<Contribution> rows=dao.contributions();
  Map<String,CashCorrectionsV256.State> states=CashCorrectionsV256.states(dao.meta().inventoryStockJson,rows);
  Map<String,Long> totals=new TreeMap<>();
  for(Contribution c:rows)if(id.equals(c.memberId)&&"cash".equals(c.kind)&&!c.approximate&&date.equals(c.receivedDate))
   totals.merge(Receipt36.base(c.id),states.containsKey(c.id)?states.get(c.id).effective:c.amount,Math::addExact);
  List<String> matches=new ArrayList<>();for(Map.Entry<String,Long> e:totals.entrySet())if(e.getValue()==amount)matches.add(e.getKey());
  return date+" / "+matches.toString();
 }
}
