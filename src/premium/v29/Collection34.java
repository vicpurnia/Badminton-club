package com.vinayak.badminton.nativepreview;
import java.util.*;
import java.time.*;
import java.util.concurrent.Callable;

/** One reviewed total, one atomic commit. Each monthly share remains an ordinary cash row. */
final class Collection34 {
 static final String PREFIX="pay-m34-";
 static final class Account {
  final String id,name,club;
  final YearMonth now;
  final LinkedHashMap<String,Long> open=new LinkedHashMap<>();
  final List<String> owed=new ArrayList<>(),recent=new ArrayList<>();
  final Set<String> controls=new HashSet<>();
  final LedgerMeta meta;final Fees2820 fees;
  final List<Contribution> rows;
  final Recovery27.Duplicates duplicates;
  final Map<String,Long> received=new HashMap<>();
  long lifetime,packs,outstanding,locked,future;int unknown;
  Account(LedgerDao dao,String id,YearMonth now){
   this.id=id;this.now=now;
   meta=dao.meta();club=meta.club;
   Set<String> ids=new HashSet<>();Member selected=null;
   for(Member m:dao.members()){ids.add(m.id);if(m.id.equals(id))selected=m;}
   if(selected==null)throw new IllegalArgumentException("Reopen the member list.");
   PremiumV26State.requireActiveForCollection(meta.inventoryStockJson,id,ids);
   PremiumV26State.Profile profile=PremiumV26State.profiles(meta.inventoryStockJson,ids).get(id);
   if(profile==null&&!selected.active)throw new IllegalStateException("Archived member");
   name=profile==null?selected.name:profile.name;
   rows=dao.contributions();Map<String,CashCorrectionsV256.State> states=CashCorrectionsV256.states(meta.inventoryStockJson,rows);
   fees=new Fees2820(meta,rows,states);duplicates=new Recovery27.Duplicates(rows,states);
   for(MonthlyControl c:dao.controls())controls.add(c.month);
   for(LegacyEntry a:dao.legacy())if(id.equals(a.memberId)){
    if("cash".equals(a.kind))lifetime=Math.addExact(lifetime,a.amount);
    if("packs".equals(a.kind))packs=Math.addExact(packs,a.amount);
   }
   for(Contribution c:rows)if(id.equals(c.memberId)){
    if("packs".equals(c.kind))packs=Math.addExact(packs,c.amount);
    if(!"cash".equals(c.kind))continue;
    long net=states.containsKey(c.id)?states.get(c.id).effective:c.amount;
    lifetime=Math.addExact(lifetime,net);
    if(!c.approximate&&c.receivedDate!=null)received.merge(c.receivedDate+" / "+(grouped(c.id)?c.id.substring(0,c.id.lastIndexOf('-')):c.id),net,Math::addExact);
    if(c.feeMonth.compareTo(now.toString())>0)future=Math.addExact(future,net);
    if(net>0)recent.add((c.receivedDate==null||c.receivedDate.isEmpty()?"Undated":c.receivedDate)+"   ·   "+c.feeMonth+"   ·   ₹"+Club28.indian(net));
   }
   recent.sort(Collections.reverseOrder());
   for(YearMonth m=fees.opening;!m.isAfter(now.plusMonths(12));m=m.plusMonths(1)){
    String key=m.toString();long due=fees.due(id,key);
    if(due<0){if(!m.isAfter(now))unknown++;else break;continue;}
    if(due==0)continue;
    MonthlyCloseV258.MonthState state=fees.locks.get(key);
    boolean closed=state!=null&&state.closed();
    if(!m.isAfter(now)){
     owed.add(m.format(Period289.LABEL)+" ₹"+Club28.indian(due));outstanding=Math.addExact(outstanding,due);
     if(closed)locked=Math.addExact(locked,due);
    }
    if(!closed)open.put(key,due);
   }
  }
  String summary(){
   return "Assessed dues   ₹"+Club28.indian(outstanding)+"\nAlready paid ahead   ₹"+Club28.indian(future)+
    "\nLifetime net cash   ₹"+Club28.indian(lifetime)+"   ·   "+packs+" donated packs"+
    (locked==0?"":"\nLocked dues excluded from collection   ₹"+Club28.indian(locked))+
    (unknown==0?"":"\nNo rate for "+unknown+" month(s). Review those separately.")+
    (owed.isEmpty()?"":"\n\nUnpaid amounts\n"+String.join("\n",owed))+
    (recent.isEmpty()?"":"\n\nRecent payments · date / fee month / net\n"+String.join("\n",recent.subList(0,Math.min(6,recent.size()))));
  }
 }
 static final class Plan {
  final String id,name,method,date,base;
  final long total,remaining,advance;
  final List<Contribution> parts=new ArrayList<>();
  final String review;
  Plan(Account a,long amount,String method,LocalDate day,boolean allowAdvance,String base){
   if(amount<=0||amount>1000000000L)throw new IllegalArgumentException("Enter the total actually received, up to ₹100 crore.");
   if(!YearMonth.from(day).equals(a.now))throw new IllegalArgumentException("Refresh after month change.");
   if(!Arrays.asList("Cash","UPI","Bank transfer","Other").contains(method))throw new IllegalArgumentException("Check the payment method.");
   id=a.id;name=a.name;this.base=base;this.method=method;date=day.toString();total=amount;
   long left=amount,ahead=0;
   StringBuilder details=new StringBuilder();
   Recovery27.Duplicates dup=a.duplicates;
   for(Map.Entry<String,Long> prior:a.received.entrySet())if(prior.getKey().startsWith(date+" / ")&&prior.getValue()==amount){
    details.append("\nPossible duplicate · same player, date and total. Check receipt ").append(prior.getKey().substring(13)).append(".\n");break;
   }
   for(Map.Entry<String,Long> e:a.open.entrySet()){
    if(left==0||parts.size()==12)break;
    String fee=e.getKey();boolean next=fee.compareTo(a.now.toString())>0;
    if(next&&!allowAdvance)break;
    Contribution c=new Contribution();c.memberId=id;c.feeMonth=fee;c.receivedDate=date;c.method=method;c.kind="cash";
    c.amount=Math.min(e.getValue(),left);left-=c.amount;parts.add(c);
    if(next)ahead=Math.addExact(ahead,c.amount);
    long paid=a.fees.paid(id,fee);
    details.append("\n").append(fee).append(next?"   Advance  ":"   ").append("₹").append(Club28.indian(c.amount))
      .append("   ·   left ₹").append(Club28.indian(e.getValue()-c.amount));
    if(paid>0)details.append("\nSeparate instalment · already paid ₹").append(Club28.indian(paid));
    details.append(dup.warning(id,fee,c.amount,date));
    if(a.controls.contains(fee))details.append("\nHistorical control retained. Adds a separate adjustment.");
   }
   if(left>0)throw new IllegalArgumentException("₹"+Club28.indian(left)+" unassigned. Check future fees, open months and the amount. Each receipt covers up to 12 fee months. Nothing saved.");
   advance=ahead;remaining=Math.subtractExact(a.outstanding,amount-ahead);
   for(int i=0;i<parts.size();i++)parts.get(i).id=base+"-"+parts.size()+"-"+(i+1);
   Review29.room(Math.addExact(a.rows.size(),parts.size()-1));
   review=name+"   ·   "+date+"   ·   "+method+"\nOne payment   ₹"+Club28.indian(total)+"\n"+details+
    "\n\nRemaining assessed dues   ₹"+Club28.indian(remaining)+"\nNew advance   ₹"+Club28.indian(advance)+
    "\nTotal paid ahead   ₹"+Club28.indian(Math.addExact(advance,a.future))+
    (a.unknown>0?"\nMonths without rates excluded.":"")+"\nConfirm only money received separately.";
  }
 }
 static String newId(){return PREFIX+UUID.randomUUID();}
 static boolean commit(LedgerDatabase db,Plan plan,LocalDate today,Runnable before){
  return db.runInTransaction((Callable<Boolean>)()->{
   LedgerDao dao=db.dao();
   for(Contribution row:dao.contributions())if(row.id.startsWith(plan.base+"-"))return false;
   Account a=new Account(dao,plan.id,YearMonth.from(today));
   Plan fresh=new Plan(a,plan.total,plan.method,today,plan.advance>0,plan.base);
   if(!fresh.review.equals(plan.review))throw new IllegalStateException("Details changed. Review the allocation again.");
   for(Contribution part:fresh.parts)PremiumV26ClosingGuard.requireWritable(a.fees.raw,MigrationCodec.ym(part.feeMonth));
   before.run();
   for(Contribution c:fresh.parts){
    dao.insertPayment(c);
    AuditEvent audit=new AuditEvent();audit.id="audit-"+UUID.randomUUID();audit.createdAt=new Date().toString();
    audit.action="Contribution added";audit.details=c.id+" / "+c.feeMonth+" / INR "+c.amount+" / allocated payment";
    dao.audit(audit);
   }
   return true;
  });
 }
 static boolean grouped(String key){return key!=null&&key.matches("pay-m34-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}-(?:[1-9]|1[0-2])-(?:[1-9]|1[0-2])");}
 static List<Contribution> group(List<Contribution> rows,Contribution selected){
  String k=selected.id;String prefix=k.substring(0,k.lastIndexOf('-')+1);
  int count=Integer.parseInt(prefix.substring(prefix.lastIndexOf('-',prefix.length()-2)+1,prefix.length()-1));
  Map<String,Contribution> indexed=new HashMap<>();
  for(Contribution c:rows)if(c.id.startsWith(prefix))indexed.put(c.id,c);
  List<Contribution> result=new ArrayList<>();
  if(indexed.size()!=count)throw new IllegalStateException("Incomplete allocation. Review the ledger.");
  for(int i=1;i<=count;i++){
   Contribution c=indexed.get(prefix+i);
   if(c==null||!selected.memberId.equals(c.memberId)||!Objects.equals(c.receivedDate,selected.receivedDate)||
    !Objects.equals(c.method,selected.method)||!"cash".equals(c.kind)||c.amount<=0||
    (i>1&&c.feeMonth.compareTo(result.get(i-2).feeMonth)<=0))throw new IllegalStateException("Review allocated payment entries.");
   result.add(c);
  }
  return result;
 }
}
