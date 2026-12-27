package com.vinayak.badminton.nativepreview;
import java.time.YearMonth;
import java.util.*;
import org.json.*;

/** One pass over payments and corrections per snapshot. Never infer a rate from receipts. */
final class Fees2820 {
 final String raw;
 final YearMonth opening;
 final List<PremiumV26State.FeePolicy> policies;
 final Map<String,MonthlyCloseV258.MonthState> locks;
 final Map<String,Map<String,Long>> cash=new HashMap<>(),credits=new HashMap<>();
 Fees2820(LedgerMeta meta,List<Contribution> payments){
  raw=meta.inventoryStockJson;opening=YearMonth.parse(meta.openingMonth);
  policies=PremiumV26State.policies(raw,null);locks=MonthlyCloseV258.read(raw);
  Map<String,CashCorrectionsV256.State> corrected=CashCorrectionsV256.states(raw,payments);
  for(Contribution c:payments)if("cash".equals(c.kind)){
   long amount=corrected.containsKey(c.id)?corrected.get(c.id).effective:c.amount;
   cash.computeIfAbsent(c.memberId,k->new HashMap<>()).merge(c.feeMonth,amount,Math::addExact);
  }
  for(PremiumV26State.Waiver w:PremiumV26State.waivers(raw,null))
   credits.computeIfAbsent(w.member,k->new HashMap<>()).merge(w.month,w.amount,Math::addExact);
 }
 long paid(String id,String month){return cash.getOrDefault(id,Collections.emptyMap()).getOrDefault(month,0L);}
 long due(String id,String month){
  if(month.compareTo(opening.toString())<0||!PremiumV26State.billableMonth(raw,id,month))return 0;
  long rate=PremiumV26State.rateFor(policies,id,month);
  if(rate<0)return -1;
  return Rules2820.due(rate,credits.getOrDefault(id,Collections.emptyMap()).getOrDefault(month,0L),paid(id,month));
 }
 String oldest(String id,YearMonth through){
  if(policies.isEmpty())return null;
  for(YearMonth m=opening;!m.isAfter(through);m=m.plusMonths(1)){
   String k=m.toString();MonthlyCloseV258.MonthState lock=locks.get(k);
   if((lock==null||!lock.closed())&&due(id,k)>0)return k;
  }
  return null;
 }
 static final class Month {
  long total;int partial,unpaid,unknown;
  Month(Fees2820 index,List<Member> roster,String month){
   for(Member m:roster){
    long amount=index.due(m.id,month);
    if(amount<0)unknown++;
    else if(amount>0){total=Math.addExact(total,amount);if(index.paid(m.id,month)>0)partial++;else unpaid++;}
   }
  }
 }
 static String audit(LedgerDao dao,Contribution p)throws Exception{
  String json=dao.meta().inventoryStockJson;
  List<Contribution> rows=dao.contributions();
  CashCorrectionsV256.states(json,rows);
  Contribution verified=null;
  for(Contribution row:rows)if(row.id.equals(p.id)&&row.memberId.equals(p.memberId)&&"cash".equals(row.kind))verified=row;
  if(verified==null)throw new IllegalArgumentException("Receipt unavailable");
  StringBuilder s=new StringBuilder(verified.feeMonth+"  •  Original ₹"+ClubPdf289.num(verified.amount));
  JSONArray events=new JSONObject(json==null||json.trim().isEmpty()?"{}":json).optJSONArray(CashCorrectionsV256.KEY);
  int count=0;
  if(events!=null)for(int i=0;i<events.length();i++){
   JSONObject e=events.getJSONObject(i);
   if(!verified.id.equals(e.getString("paymentId")))continue;
   s.append("\n\n").append(++count).append(". ").append(e.getString("action")).append("   ₹")
    .append(ClubPdf289.num(e.getLong("before"))).append(" → ₹").append(ClubPdf289.num(e.getLong("after")))
    .append("\n").append(e.getString("at")).append("\n").append(e.getString("reason"));
  }
  if(count==0)s.append("\n\nNo corrections or cancellations recorded.");
  return s.toString();
 }
}
