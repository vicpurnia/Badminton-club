package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;

/** Effective cash grouped by fee month. Early payment is a subset of collections.
 * No estimated dates, noncash donations or inter-month offsetting. */
final class PeriodSummary24 {
 long dues,early,future;
 int unknown,assessed,undated;
 PeriodSummary24(LedgerMeta meta,List<Member> roster,List<Contribution> entries,YearMonth first,YearMonth last,YearMonth today){
  Fees2820 fees=new Fees2820(meta,entries);
  YearMonth start=first.isBefore(fees.opening)?fees.opening:first;
  YearMonth end=last.isAfter(today)?today:last;
  for(YearMonth m=start;!m.isAfter(end);m=m.plusMonths(1)){
   String key=m.toString();
   for(Member player:roster){
    if(!PremiumV26State.billableMonth(fees.raw,player.id,key))continue;
    long d=fees.due(player.id,key);
    if(d<0)unknown++;
    else{assessed++;dues=Math.addExact(dues,d);}
   }
  }
  Map<String,CashCorrectionsV256.State> corrected=CashCorrectionsV256.states(meta.inventoryStockJson,entries);
  for(Contribution row:entries){
   if(!"cash".equals(row.kind))continue;
   long amount=corrected.containsKey(row.id)?corrected.get(row.id).effective:row.amount;
   if(amount<=0)continue;
   YearMonth fee=YearMonth.parse(row.feeMonth);
   if(fee.isAfter(today))future=Math.addExact(future,amount);
   if(fee.isBefore(start)||fee.isAfter(last))continue;
   if(row.approximate||row.receivedDate==null){undated++;continue;}
   try{
    if(YearMonth.from(LocalDate.parse(row.receivedDate)).isBefore(fee))early=Math.addExact(early,amount);
   }catch(java.time.format.DateTimeParseException invalid){undated++;}
  }
 }
 String dueText(){return assessed==0?"No assessments":"₹ "+ClubPdf289.num(dues);}
}
