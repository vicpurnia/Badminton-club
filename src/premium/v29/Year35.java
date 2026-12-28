package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;

/** One read snapshot for dashboard and report. No attendance inference. */
final class Year35 {
 static final class Line {
  final ReportMath.Result cash;final Club28.Progress fees;final long net;
  Line(ReportMath.Result c,Club28.Progress f){cash=c;fees=f;net=Math.subtractExact(c.collections,c.expenses);}
 }
 final List<Line> lines=new ArrayList<>();
 final String club;
 final boolean fiscal;
 final YearMonth first,last,period;
 final int possibleDays;
 int unknown,flags;
 long income,spent,net,opening,closing,target,covered,shuttle,scale=1;
 Year35(LedgerDao dao,YearMonth chosen,boolean fy,LocalDate today){
  if(chosen.isAfter(YearMonth.from(today)))throw new IllegalArgumentException("Select a current or past month for performance.");
  fiscal=fy;period=Period289.yearStart(chosen,fy);last=chosen;
  LedgerMeta meta=dao.meta();club=meta.club;
  List<Member> players=dao.members();Fees2820 index=new Fees2820(meta,dao.contributions());
  first=period.isBefore(index.opening)?index.opening:period;
  if(chosen.isBefore(first))throw new IllegalArgumentException("Select a month within your ledger.");
  LocalDate stop=chosen.atEndOfMonth().isAfter(today)?today:chosen.atEndOfMonth();
  possibleDays=1+(int)java.time.temporal.ChronoUnit.DAYS.between(first.atDay(1),stop);
  for(ReportMath.Result r:ReportMath.monthly(dao,chosen.toString())){
   YearMonth key=YearMonth.parse(r.month);if(key.isBefore(first)||key.isAfter(last))continue;
   if(!key.equals(first.plusMonths(lines.size())))throw new IllegalStateException("Check the missing fee month.");
   if(lines.isEmpty())opening=r.opening;
   else if(closing!=r.opening)throw new IllegalStateException("Check the cash carried forward into "+r.month);
   closing=r.closing;income=Math.addExact(income,r.collections);spent=Math.addExact(spent,r.expenses);
   if(r.difference!=0)flags++;
   Club28.Progress p=new Club28.Progress(index,players,key);
   unknown+=p.unknown;covered=Math.addExact(covered,p.covered);target=Math.addExact(target,p.target);
   Line line=new Line(r,p);lines.add(line);
   scale=Math.max(scale,Math.max(Math.max(r.collections,r.expenses),Math.abs(line.net)));
  }
  net=Math.subtractExact(income,spent);
  if(lines.isEmpty()||!first.plusMonths(lines.size()-1).equals(last)||Math.addExact(opening,net)!=closing)
   throw new IllegalStateException("Review this period before exporting.");
  for(Expense e:dao.expenses())if(e.month.compareTo(first.toString())>=0&&e.month.compareTo(last.toString())<=0&&
    e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle"))shuttle=Math.addExact(shuttle,e.amount);
 }
 String label(){return (fiscal?"Financial year":"Calendar year")+"   ·   "+first.format(Period289.LABEL)+" – "+last.format(Period289.LABEL);}
 String status(){return "Target ₹"+Club28.indian(target)+"   ·   Matched ₹"+Club28.indian(covered)+"   ·   Due ₹"+Club28.indian(target-covered);}
 String notes(){return unknown+" unrated member-months excluded from targets   ·   "+flags+" months with historical differences retained";}
 int days(String text){
  String s=text.trim();if(s.isEmpty())return 0;
  if(s.matches("[0-9]{1,3}")){
   int d=Integer.parseInt(s);if(d>0&&d<=possibleDays)return d;
  }
  throw new IllegalArgumentException("Enter 1 to "+possibleDays+" playing days, or leave blank.");
 }
 String cost(int days){
  if(days==0)return "No attendance count supplied";
  if(days<0||days>possibleDays)throw new IllegalArgumentException("Review playing days.");
  return days+" playing days   ·   ₹"+Year31.mean(shuttle,days)+" per day";
 }
 static String health(String privateCheck,String external){
  if(!privateCheck.startsWith("Recent · exact private match")){
   if(privateCheck.startsWith("Refresh needed"))return "Private backup overdue · refresh now";
   return "Check private backup before updating";
  }
  if(external.startsWith("Refresh needed"))return "External backup overdue · refresh now";
  if(!external.startsWith("Recent external save"))return "Private copy current · check external copy";
  return "Private copy current · external save recent";
 }
 static class Payer{
  String name;long amount;
  Payer(String name,long amount){this.name=name;this.amount=amount;}
 }
 static final class Roster {
  final String club,month;
  final List<Payer> people=new ArrayList<>();
  final ReportMath.Result cash;
  long total,packs,used,shuttle,gifts;boolean logged;
  Roster(LedgerDao dao,String month){
   this.month=month;LedgerMeta meta=dao.meta();club=meta.club;
   List<ReportMath.Result> rows=ReportMath.monthly(dao,month);
   if(rows.isEmpty()||!month.equals(rows.get(rows.size()-1).month))throw new IllegalArgumentException("Choose a ledger month.");
   cash=rows.get(rows.size()-1);
   List<Member> players=dao.members();List<Contribution> payments=dao.contributions();
   Fees2820 index=new Fees2820(meta,payments);
   Set<String> ids=new HashSet<>();for(Member m:players)ids.add(m.id);
   Map<String,PremiumV26State.Profile> profiles=PremiumV26State.profiles(meta.inventoryStockJson,ids);
   for(Member player:players){
    long amount=index.paid(player.id,month);if(amount<=0)continue;
    PremiumV26State.Profile profile=profiles.get(player.id);
    people.add(new Payer(profile==null?player.name:profile.name,amount));total=Math.addExact(total,amount);
   }
   people.sort(Comparator.comparing(a->a.name,String.CASE_INSENSITIVE_ORDER));
   for(Expense e:dao.expenses())if(month.equals(e.month)&&e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
    packs=Math.addExact(packs,e.quantity);shuttle=Math.addExact(shuttle,e.amount);
   }
   for(StockUsage u:dao.stockUsages())if(month.equals(u.month)){logged=true;used=Math.addExact(used,u.shuttles);}
   for(Contribution c:payments)if(month.equals(c.feeMonth)&&"packs".equals(c.kind))gifts=Math.addExact(gifts,c.amount);
   if(people.size()>100)throw new IllegalArgumentException("More than 100 contributors. Use the private multi-page monthly report or omit names.");
  }
 }
}
