package com.vinayak.badminton.nativepreview;

import java.time.*;
import java.util.*;

final class Trend44 {
 final List<ReportMath.Result> previous=new ArrayList<>();
 final Map<String,Long> shuttle=new HashMap<>();
 int pairs;
 long nowSpent,priorSpent,packs,scale=1;
 boolean complete=true;
 final int shift;
 Trend44(Year35 y,int kind,List<ReportMath.Result> timeline,List<Expense> expenses){
  shift=kind==0?1:kind==1?3:12;
  Map<String,ReportMath.Result> index=new HashMap<>();
  for(ReportMath.Result r:timeline)index.put(r.month,r);
  for(Year35.Line line:y.lines){
   ReportMath.Result cur=line.cash,old=index.get(YearMonth.parse(cur.month).minusMonths(shift).toString());
   previous.add(old);scale=Math.max(scale,cur.expenses);
   if(old!=null){
    pairs++;scale=Math.max(scale,old.expenses);
    nowSpent=Math.addExact(nowSpent,cur.expenses);priorSpent=Math.addExact(priorSpent,old.expenses);
   }
  }
  for(Expense e:expenses)if(e.month.compareTo(y.first.toString())>=0&&e.month.compareTo(y.last.toString())<=0&&
    e.category!=null&&e.category.toLowerCase(Locale.ROOT).contains("shuttle")){
   shuttle.merge(e.month,(long)e.amount,Math::addExact);
   if(e.quantity<=0)complete=false;else packs=Math.addExact(packs,e.quantity);
  }
 }
 String cost(long amount){
  return !complete||packs==0?"No reliable pack price":packs+" packs   /   ₹ "+Year31.mean(amount,packs)+" per pack";
 }
 String comparison(){return pairs==0?"No comparable months":Fees32.change(priorSpent,nowSpent);}
}
