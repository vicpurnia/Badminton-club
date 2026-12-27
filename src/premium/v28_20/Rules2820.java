package com.vinayak.badminton.nativepreview;
import java.time.*;
import java.util.*;

final class Rules2820 {
 static boolean match(String query,String name,String phone){
  String q=query.trim().toLowerCase(Locale.ROOT);
  if(name.toLowerCase(Locale.ROOT).contains(q))return true;
  if(phone==null||!q.matches("[0-9+() .-]+"))return false;
  String digits=q.replaceAll("[^0-9]","");
  return !digits.isEmpty()&&phone.replaceAll("[^0-9]","").contains(digits);
 }
 static YearMonth advance(YearMonth now,int months){
  if(months<1||months>12)throw new IllegalArgumentException("Choose 1 to 12 months ahead");
  return now.plusMonths(months);
 }
 static YearMonth until(YearMonth selected,YearMonth now){return selected.isAfter(now)?now:selected;}
 static String estimate(YearMonth selected,YearMonth now,Long balance,Map<String,Long> used){
  if(balance==null||balance<0||selected.isAfter(now))return "";
  if(balance==0)return "Recorded stock is exhausted.";
  long units=0;
  for(int i=0;i<3;i++){
   Long n=used.get(selected.minusMonths(i).toString());
   if(n==null||n<0)return "";
   units=Math.addExact(units,n);
  }
  if(units==0)return "";
  double months=3.0*balance/units;
  if(months>120)return "Estimated stock cover exceeds ten years. Check the recorded usage.";
  YearMonth empty=selected.plusMonths((long)Math.ceil(months));
  return "Estimated depletion in "+empty.format(Period289.LABEL)+" if usage continues at this rate and no stock is added. Based on the selected month-end balance.";
 }
 static void unchanged(int reviewed,int current){
  if(reviewed!=current)throw new IllegalStateException("Payments changed during review. Reopen the form before recording another payment.");
 }
 static String note(String raw){
  String clean=raw.trim().replaceAll("\\s+"," ");
  if(clean.length()>160)throw new IllegalArgumentException("Use up to 160 characters");
  return clean;
 }
 static long due(long rate,long waived,long paid){
  if(rate<0||waived<0||waived>rate||paid<0)throw new IllegalArgumentException("Review the fee assessment");
  return Math.max(0,Math.subtractExact(rate-waived,paid));
 }
}
