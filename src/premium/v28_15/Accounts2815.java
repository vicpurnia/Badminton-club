package com.vinayak.badminton.nativepreview;

import java.time.YearMonth;
import java.util.*;

/** Monthly fee assessments stay distinct from receipts and donated stock. */
final class Accounts2815 {
 static final class Line {
  final YearMonth month;
  final String status;
  final long paid,packs,waived,due;
  final boolean assessed;
  Line(YearMonth m,String status,long paid,long packs,long waived,long due,boolean assessed){
   month=m;this.status=status;this.paid=paid;this.packs=packs;this.waived=waived;this.due=due;this.assessed=assessed;
  }
 }
 static final class Statement {
  final String club,name,id,title;
  final YearMonth first,through;
  final List<Line> lines=new ArrayList<>();
  long cash,dues,donated,waived;
  int unknown;
  Statement(LedgerDao dao,Member member,YearMonth selected,boolean fiscal){
   LedgerMeta meta=dao.meta();
   String raw=meta.inventoryStockJson;
   id=member.id;club=meta.club;
   Set<String> known=new HashSet<>();for(Member m:dao.members())known.add(m.id);
   if(!known.contains(id))throw new IllegalArgumentException("Member no longer available");
   PremiumV26State.Profile profile=PremiumV26State.profiles(raw,known).get(id);
   name=profile==null?member.name:profile.name;
   first=Period289.yearStart(selected,fiscal);through=selected;
   title=(fiscal?"Financial year ":"Calendar year ")+Period289.yearLabel(first,fiscal);
   List<Contribution> rows=dao.contributions();
   YearMonth opening=YearMonth.parse(meta.openingMonth);
   Map<String,Long> gifts=new HashMap<>();
   for(Contribution r:rows)if(id.equals(r.memberId)&&"packs".equals(r.kind))
    gifts.merge(r.feeMonth,(long)r.amount,Math::addExact);
   for(int i=0;i<12;i++){
    YearMonth m=first.plusMonths(i);
    if(m.isAfter(through)||m.isBefore(opening)){
     lines.add(new Line(m,m.isAfter(through)?"Later":"No data",0,0,0,0,false));continue;
    }
    String key=m.toString();
    PremiumV26State.FeeSummary f=PremiumV26State.feeSummary(raw,id,key,key,rows);
    boolean billable=PremiumV26State.billableMonth(raw,id,key);
    String status=PremiumV26State.monthStatus(f,billable);
    if("Unconfigured".equals(status))unknown++;
    long donatedHere=gifts.getOrDefault(key,0L);
    cash=Math.addExact(cash,f.paid);dues=Math.addExact(dues,f.arrears);
    donated=Math.addExact(donated,donatedHere);waived=Math.addExact(waived,f.waived);
    lines.add(new Line(m,status,f.paid,donatedHere,f.waived,f.arrears,billable&&f.configuredMonths==1));
   }
  }
 }

 static final class YearReview {
  final boolean fiscal;
  final YearMonth start,end;
  final String metaHash,proof;
  final List<ReportMath.Result> months=new ArrayList<>();
  final List<String> open=new ArrayList<>(),flags=new ArrayList<>();
  final long opening,closing,carry;
  long received,spent,memberCash;
  YearReview(LedgerDao dao,YearMonth selected,boolean fiscal){
   this.fiscal=fiscal;start=Period289.yearStart(selected,fiscal);end=start.plusMonths(11);
   LedgerMeta meta=dao.meta();String raw=meta.inventoryStockJson;
   if(start.isBefore(YearMonth.parse(meta.openingMonth)))throw new IllegalArgumentException("This year starts before monthly records. A full year is required for closing.");
   metaHash=PremiumV27CloseReview.fingerprint(raw);
   Map<String,MonthlyCloseV258.MonthState> states=MonthlyCloseV258.read(raw);
   Map<String,ReportMath.Result> byMonth=new HashMap<>();
   for(ReportMath.Result r:ReportMath.monthly(dao,end.plusMonths(1).toString()))
    if(byMonth.put(r.month,r)!=null)throw new IllegalStateException("Duplicate month");
   StringBuilder audit=new StringBuilder(metaHash);
   for(int i=0;i<12;i++){
    String key=start.plusMonths(i).toString();ReportMath.Result r=byMonth.get(key);
    if(r==null||r.closing!=Math.subtractExact(Math.addExact(r.opening,r.collections),r.expenses)||
       r.difference!=Math.subtractExact(r.collections,r.memberEntries)||(i>0&&r.opening!=months.get(i-1).closing))
     throw new IllegalStateException("Reconcile the monthly balances before closing "+key);
    MonthlyCloseV258.MonthState state=states.get(key);
    if(state==null||!state.closed())open.add(key);
    else if(state.opening!=r.opening||state.collections!=r.collections||state.memberCash!=r.memberEntries||
       state.expenses!=r.expenses||state.closing!=r.closing||state.difference!=r.difference)
     throw new IllegalStateException("Saved close differs for "+key+". Review the original close first.");
    months.add(r);if(r.difference!=0)flags.add(key+"  ·  ₹"+ClubPdf289.num(r.difference));
    received=Math.addExact(received,r.collections);spent=Math.addExact(spent,r.expenses);
    memberCash=Math.addExact(memberCash,r.memberEntries);
    audit.append('|').append(key).append('/').append(r.opening).append('/').append(r.collections)
     .append('/').append(r.memberEntries).append('/').append(r.expenses).append('/').append(r.closing);
   }
   opening=months.get(0).opening;closing=months.get(11).closing;
   ReportMath.Result next=byMonth.get(end.plusMonths(1).toString());
   if(next==null||next.opening!=closing)throw new IllegalStateException("Opening balance carry-forward mismatch");
   carry=next.opening;proof=audit.toString();
  }
  boolean eligible(YearMonth now){return !open.isEmpty()&&Period289.completed(start,now);}
  // Call only inside a Room transaction. No additional cash row is needed for the carry.
  void commit(LedgerDao dao,String reason,boolean acknowledge,YearMonth now){
   if(!eligible(now))throw new IllegalStateException("Only completed years with open months can be closed");
   if(!flags.isEmpty()&&!acknowledge)throw new IllegalArgumentException("Review each difference before closing");
   String why=reason.trim();
   if(why.length()<8||why.length()>150)throw new IllegalArgumentException("Enter an audit reason of 8–150 characters");
   YearReview current=new YearReview(dao,start,fiscal);
   if(!current.proof.equals(proof))throw new IllegalStateException("Ledger changed. Review the year again.");
   String raw=dao.meta().inventoryStockJson;
   String batch="year-"+UUID.randomUUID(),at=new Date().toString();
   for(ReportMath.Result r:current.months)if(current.open.contains(r.month)){
    String id=batch+"-"+r.month;
    raw=MonthlyCloseV258.record(raw,r.month,"CLOSE",start+" to "+end+" / "+why,id,at,r);
    AuditEvent a=new AuditEvent();a.id=id;a.createdAt=at;a.action="Month "+r.month+" CLOSE";
    a.details="Year review "+batch+" / closing "+r.closing+" / difference "+r.difference+" / "+why;dao.audit(a);
   }
   if(dao.updateInventoryJson(raw)!=1)throw new IllegalStateException("Unable to save year closing");
   YearReview after=new YearReview(dao,start,fiscal);
   if(!after.open.isEmpty()||after.carry!=carry)throw new IllegalStateException("Year closing could not be verified");
  }
 }
}
