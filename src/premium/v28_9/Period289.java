package com.vinayak.badminton.nativepreview;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Calendar arithmetic shared by the Android UI and regression tests. */
final class Period289 {
 static final DateTimeFormatter LABEL=DateTimeFormatter.ofPattern("MMM uuuu",Locale.ENGLISH);
 final YearMonth first,last;
 final String title;
 Period289(String selected,int span){
  YearMonth at=YearMonth.parse(selected);
  if(span!=1&&span!=3&&span!=12)throw new IllegalArgumentException("Invalid reporting period");
  int q=(at.getMonthValue()-1)/3+1;
  first=at.withMonth(1+((at.getMonthValue()-1)/span)*span);
  last=at;
  title=span==1?"Monthly  /  "+at.format(LABEL):
        span==3?"Quarterly  /  Q"+q+" "+at.getYear():"Annual  /  "+at.getYear();
 }
 boolean includes(String month){
  return month!=null&&month.compareTo(first.toString())>=0&&month.compareTo(last.toString())<=0;
 }
 static final class History {
  final String member;
  final YearMonth end;
  final long[] cash=new long[6];
  final int[] records=new int[6];
  History(String id,String anchor){
   if(id==null||id.isEmpty())throw new IllegalArgumentException("Member required");
   member=id;end=YearMonth.parse(anchor);
  }
  YearMonth at(int i){return end.minusMonths(5-i);}
  void add(String id,String month,String kind,long effective){
   if(!member.equals(id)||!"cash".equals(kind))return;
   if(effective<0)throw new IllegalArgumentException("Invalid effective cash");
   YearMonth key=YearMonth.parse(month);
   for(int i=0;i<6;i++)if(key.equals(at(i))){
    cash[i]=Math.addExact(cash[i],effective);
    if(effective>0)records[i]++;
    return;
   }
  }
  long total(){long sum=0;for(long n:cash)sum=Math.addExact(sum,n);return sum;}
 }
 static String forecast(String through,Long remaining,Map<String,Long> usage){
  YearMonth end=YearMonth.parse(through),start=end.minusMonths(2);
  long used=0;
  for(int i=0;i<3;i++){
   Long units=usage.get(start.plusMonths(i).toString());
   if(units==null||units<0)return "Log usage for each month from "+start.format(LABEL)+" to "+end.format(LABEL)+" to estimate stock cover.";
   used=Math.addExact(used,units);
  }
  String average=String.format(Locale.ENGLISH,"%.1f shuttles/month over 3 months",used/3.0);
  if(remaining==null)return average+". Confirm opening stock to estimate cover.";
  if(remaining<0)return average+". Reconcile negative stock before forecasting.";
  if(used==0)return "No consumption recorded over 3 months. Cover unavailable.";
  return average+String.format(Locale.ENGLISH," · about %.1f months of cover at this rate.",remaining*3.0/used);
 }
}
