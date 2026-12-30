package com.vinayak.badminton.nativepreview;

import java.util.*;
import java.time.*;

/** Single-member, no contact details or notes. One line per allocation, including voids. */
final class Member43 {
 final String name,club;
 final YearMonth through;
 long total,ahead,due,packs;
 int unrated;
 final List<String[]> rows=new ArrayList<>();
 static final int PER_PAGE=14;
 int pages(){return Math.max(1,(rows.size()+PER_PAGE-1)/PER_PAGE);}
 Member43(LedgerDao dao,String id,YearMonth now){
  through=now;LedgerMeta meta=dao.meta();club=meta.club;
  Set<String> ids=new HashSet<>();Member member=null;
  for(Member m:dao.members()){ids.add(m.id);if(id.equals(m.id))member=m;}
  if(member==null)throw new IllegalArgumentException("Select a current ledger member.");
  PremiumV26State.Profile profile=PremiumV26State.profiles(meta.inventoryStockJson,ids).get(id);
  name=profile==null?member.name:profile.name;
  List<Contribution> payments=dao.contributions();
  Map<String,CashCorrectionsV256.State> states=CashCorrectionsV256.states(meta.inventoryStockJson,payments);
  Fees2820 fees=new Fees2820(meta,payments,states);
  for(LegacyEntry l:dao.legacy())if(id.equals(l.memberId)){
   if("cash".equals(l.kind))total=Math.addExact(total,l.amount);
   else if("packs".equals(l.kind))packs=Math.addExact(packs,l.amount);else continue;
   rows.add(new String[]{l.period==null?"Archive":l.period,"Grouped","Archive","packs".equals(l.kind)?"Donated packs":"Cash",Club28.indian(l.amount)});
  }
  List<String[]> current=new ArrayList<>();
  for(Contribution c:payments)if(id.equals(c.memberId)){
   boolean cash="cash".equals(c.kind);if(!cash&&!"packs".equals(c.kind))continue;
   long net=cash&&states.containsKey(c.id)?states.get(c.id).effective:c.amount;
   boolean future=c.feeMonth.compareTo(now.toString())>0;
   if(cash){
    total=Math.addExact(total,net);
    if(future)ahead=Math.addExact(ahead,net);
   }else packs=Math.addExact(packs,net);
   String type=!cash?"Donated packs":net==0?"Void":net!=c.amount?(future?"Adjusted advance":"Adjusted"):future?"Advance":"Cash";
   current.add(new String[]{c.feeMonth,Receipt40.missing(c)?"Undated":c.receivedDate,Receipt36.code(c.id),type,Club28.indian(net)});
  }
  current.sort(Comparator.comparing((String[] r)->r[0]).thenComparing(r->r[1]).thenComparing(r->r[2]));
  rows.addAll(current);
  for(YearMonth at=fees.opening;!at.isAfter(now);at=at.plusMonths(1)){
   long d=fees.due(id,at.toString());
   if(d<0)unrated++;else if(d>0){
    due=Math.addExact(due,d);
    rows.add(new String[]{at.toString(),"–","Balance","Outstanding",Club28.indian(d)});
   }
  }
 }
 static String greeting(String name,String id,boolean hi){
  String who=name.replaceAll("[\\p{Cntrl}\\s]+"," ").trim();
  if(who.length()>48)who="";
  String ref=Receipt36.code(id);
  return hi?"धन्यवाद"+(who.isEmpty()?"":" "+who+" जी")+"। आपकी बैडमिंटन रसीद "+ref+" संलग्न है। कृपया विवरण जाँच लें।":
    "Thank you"+(who.isEmpty()?"":", "+who)+". Your badminton receipt "+ref+" is attached. Please check the details.";
 }
}
