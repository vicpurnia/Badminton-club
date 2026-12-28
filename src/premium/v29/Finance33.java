package com.vinayak.badminton.nativepreview;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.math.BigInteger;
import java.util.*;

final class Finance33 {
 static final class Cash {
  final long income,spent;
  Cash(long income,long spent){this.income=income;this.spent=spent;}
  long net(){return Math.subtractExact(income,spent);}
 }
 static final class Comparison {
  final YearMonth first,prior,last;
  final int months,pairs;
  final Cash current,previous;
  Comparison(Map<YearMonth,Cash> rows,YearMonth end,int span,int anchor){
   if((span!=3&&span!=12)||anchor<1||anchor>12)throw new IllegalArgumentException();
   last=end;first=end.minusMonths(Math.floorMod(end.getMonthValue()-anchor,span));prior=first.minusMonths(span);
   months=1+(int)ChronoUnit.MONTHS.between(first,last);
   long a=0,b=0,c=0,d=0;int count=0;
   for(int i=0;i<months;i++){
    Cash now=rows.get(first.plusMonths(i)),old=rows.get(prior.plusMonths(i));
    if(now==null||old==null)continue;
    count++;a=Math.addExact(a,now.income);b=Math.addExact(b,now.spent);
    c=Math.addExact(c,old.income);d=Math.addExact(d,old.spent);
   }
   pairs=count;current=new Cash(a,b);previous=new Cash(c,d);
  }
  String summary(){
   String scope=first+" – "+last+" vs "+prior+" – "+prior.plusMonths(months-1);
   if(pairs==0)return scope+"\nNo matching earlier months in this ledger.";
   return scope+"\n"+(pairs<months?"Partial · ":"")+pairs+"/"+months+" month pairs · fee-month totals"+
    "\nNow     "+balance(current.net())+"\nPrior    "+balance(previous.net())+
    "\nNet change    "+Fees32.change(previous.net(),current.net());
  }
 }
 static String balance(long net){
  return net==0?"Break-even":(net>0?"Surplus ₹":"Deficit ₹")+Club28.indian(net<0?Math.negateExact(net):net);
 }
 static String order(LocalDate today,YearMonth end,Long stock,long threshold,Map<String,Long> usage){
  if(!YearMonth.from(today).equals(end))return "Select the current month for an estimate.";
  if(stock==null)return "Confirm a physical stock count first.";
  if(stock<=0||stock<=threshold)return "Review purchase now · recorded stock at or below the reorder point.";
  long used=0;int days=0;
  for(int i=1;i<=3;i++){
   YearMonth m=end.minusMonths(i);Long u=usage.get(m.toString());
   if(u==null||u<0)return "No estimate · check usage logs for "+end.minusMonths(3)+" to "+end.minusMonths(1)+".";
   used=Math.addExact(used,u);days+=m.lengthOfMonth();
  }
  if(used==0)return "No consumption logged in the last three completed months.";
  long reserve=threshold>=0?threshold:1+(used-1)/3;
  String basis="\n"+stock+" on hand · "+used+" used over "+days+" days\n"+reserve+" shuttles reserved"+
   (threshold>=0?" (configured)":" (one average month)")+". Assumes the same daily use and no deliveries.";
  if(stock<=reserve)return "Review purchase now"+basis;
  BigInteger wait=BigInteger.valueOf(stock-reserve).multiply(BigInteger.valueOf(days)).divide(BigInteger.valueOf(used));
  return (wait.compareTo(BigInteger.valueOf(365))>0?"More than a year of cover above reserve":
   "Plan to reorder by "+today.plusDays(wait.longValue()))+basis;
 }
}
