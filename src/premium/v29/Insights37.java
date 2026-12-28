package com.vinayak.badminton.nativepreview;
import android.content.Context;
import java.time.*;
import java.util.*;
import java.math.BigInteger;

final class Insights37 {
 static int tint(int pct){return pct>=100?0xff007260:pct>=75?0xff2556bb:pct>=50?0xff99540a:0xffad3045;}
 static final class Row{
  final String name;
  final String[] marks=new String[12];
  long paid,due;
  Row(String name){this.name=name;}
 }
 static final class Grid {
  final String club;
  final YearMonth start,today;
  final List<Row> rows=new ArrayList<>();
  long paid,due;int unknown;
  Grid(LedgerDao dao,YearMonth at,boolean fy,YearMonth now){
   start=Period289.yearStart(at,fy);today=now;
   LedgerMeta meta=dao.meta();club=meta.club;
   List<Member> players=dao.members();Set<String> ids=new HashSet<>();for(Member m:players)ids.add(m.id);
   Fees2820 fees=new Fees2820(meta,dao.contributions());
   Map<String,PremiumV26State.Profile> profiles=PremiumV26State.profiles(fees.raw,ids);
   for(Member m:players){
    PremiumV26State.Profile p=profiles.get(m.id);
    Row row=new Row(p==null?m.name:p.name);rows.add(row);
    for(int i=0;i<12;i++){
     YearMonth key=start.plusMonths(i);String month=key.toString();String status;
     if(key.isBefore(fees.opening)){row.marks[i]="–";continue;}
     long amount=fees.paid(m.id,month);
     row.paid=Math.addExact(row.paid,amount);
     if(key.isAfter(now))status=amount>0?"ADV":"–";
     else if(!PremiumV26State.billableMonth(fees.raw,m.id,month))status=amount>0?"CASH":"N/A";
     else{
      long open=fees.dueForBillable29(m.id,month);
      if(open<0){unknown++;status=amount>0?"CASH":"?";}
      else{
       status=open>0?(amount>0?"PART":"DUE"):(amount>0?"PAID":"SET");
       row.due=Math.addExact(row.due,open);
      }
     }
     row.marks[i]=status;
    }
    paid=Math.addExact(paid,row.paid);due=Math.addExact(due,row.due);
   }
   rows.sort(Comparator.comparing(x->x.name,String.CASE_INSENSITIVE_ORDER));
  }
 }
 static String stock(LocalDate now,YearMonth end,Long remaining,long reserve,Map<String,Long> use){
  if(!end.equals(YearMonth.from(now)))return "Select the current month for a purchase forecast.";
  long used=0;int days=0;
  for(int i=1;i<=3;i++){
   YearMonth m=end.minusMonths(i);Long n=use.get(m.toString());
   if(n==null||n<0)return "No forecast · incomplete usage logs for the last three completed months.";
   used=Math.addExact(used,n);days+=m.lengthOfMonth();
  }
  if(used==0)return "No recent consumption to project.";
  BigInteger units=BigInteger.valueOf(used).multiply(BigInteger.valueOf(30)).add(BigInteger.valueOf(days-1)).divide(BigInteger.valueOf(days));
  // Android 11 has no BigInteger.longValueExact(). Check the positive range first.
  if(units.signum()<0||units.bitLength()>63)throw new ArithmeticException("Demand exceeds the supported range");
  long demand=units.longValue();
  String line="30-day demand · "+Club28.indian(demand)+" shuttles";
  if(remaining==null||remaining<0)return line+"\nCheck physical stock before buying.";
  long buffer=reserve<0?1+(used-1)/3:reserve;
  long add=Math.max(0,Math.subtractExact(Math.addExact(buffer,demand),remaining));
  return line+"\nEstimated purchase · "+Club28.indian(add)+" individual shuttles to retain "+Club28.indian(buffer)+" in reserve.";
 }
 static String rehearsal(Context ctx,String json)throws Exception{
  MigrationCodec.Preview saved=MigrationCodec.inspect(json);
  LedgerDatabase temp=androidx.room.Room.inMemoryDatabaseBuilder(ctx,LedgerDatabase.class).build();
  try{
   MigrationCodec.importChecked(temp,saved);
   MigrationCodec.Preview exported=MigrationCodec.inspect(MigrationCodec.exportVerified(temp));
   if(!PremiumV26BackupCompare.compare(saved.ledger,exported.ledger).exact||saved.closingBalance!=exported.closingBalance)
    throw new IllegalStateException("Recovered ledger differs from backup");
   List<Contribution> rows=temp.dao().contributions();
   Map<String,List<Contribution>> parts=new HashMap<>();
   for(Contribution c:rows)if(Collection34.grouped(c.id))
    parts.computeIfAbsent(Receipt36.base(c.id),k->new ArrayList<>()).add(c);
   for(List<Contribution> group:parts.values())Collection34.group(group,group.get(0));
   return "Import and re-export matched · "+saved.players+" members · "+saved.payments+" entries · ₹"+Club28.indian(saved.closingBalance)+" closing · "+parts.size()+" allocated receipts checked.";
  }finally{temp.close();}
 }
}
