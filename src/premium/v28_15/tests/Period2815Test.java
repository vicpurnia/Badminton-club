package com.vinayak.badminton.nativepreview;
import java.time.YearMonth;
final class Period2815Test {
 public static void main(String[] args){
  int cases=0;
  for(int year=1999;year<=2050;year++)for(int month=1;month<=12;month++){
   YearMonth at=YearMonth.of(year,month);
   for(boolean fiscal:new boolean[]{true,false}){
    Period289 p=new Period289(at.toString(),12,fiscal);
    assert p.first.getMonthValue()==(fiscal?4:1);
    assert p.first.getYear()==year-(fiscal&&month<=3?1:0);
    assert p.includes(at.toString())&&!p.includes(at.plusMonths(1).toString());
    assert !p.includes(p.first.minusMonths(1).toString());
    assert !Period289.completed(p.first,p.first.plusMonths(11));
    assert Period289.completed(p.first,p.first.plusMonths(12));
    cases++;
   }
   assert new Period289.History("A",at.toString()).cash.length==6;
   for(int n:new int[]{3,6,12}){
    Period289.History h=new Period289.History("A",at.toString(),n);
    for(int i=-14;i<=1;i++){
     String key=at.plusMonths(i).toString();
     h.add("B",key,"cash",999);h.add("A",key,"packs",77);h.add("A",key,"cash",0);
     h.add("A",key,"cash",20);h.add("A",key,"cash",1);
    }
    assert h.total()==21*n&&h.at(0).equals(at.minusMonths(n-1))&&h.at(n-1).equals(at);
    for(int i=0;i<n;i++)assert h.records[i]==2&&h.cash[i]==21;
    cases++;
   }
  }
  try{new Period289.History("A","2027-01",4);throw new AssertionError();}catch(IllegalArgumentException expected){}
  assert Period289.matches("Pending","Partial")&&Period289.matches("Pending","Unpaid");
  for(String s:new String[]{"Paid","Settled","Not due","Unconfigured"})assert !Period289.matches("Pending",s);
  long now=1000000000L;
  assert Period289.remind(now,0,7)&&Period289.remind(now,now+1,7);
  assert !Period289.remind(now,now-604799999L,7)&&Period289.remind(now,now-604800000L,7);
  System.out.println("PASS: "+cases+" period/history cases, consent windows, pending filters and backup thresholds");
 }
}
