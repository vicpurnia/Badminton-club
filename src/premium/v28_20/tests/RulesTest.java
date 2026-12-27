package com.vinayak.badminton.nativepreview;
import java.time.YearMonth;
import java.util.*;
public final class RulesTest {
 public static void main(String[] args){
  int cases=0;
  for(int year=2025;year<=2044;year++)for(int i=1;i<=12;i++){
   YearMonth at=YearMonth.of(year,i);
   for(int n=1;n<=12;n++){
    YearMonth next=Rules2820.advance(at,n);
    assert next.minusMonths(n).equals(at)&&Rules2820.until(next,at).equals(at);
    cases++;
   }
   Map<String,Long> log=new HashMap<>();
   for(int j=0;j<3;j++)log.put(at.minusMonths(j).toString(),10L);
   assert Rules2820.estimate(at,at,15L,log).contains(at.plusMonths(2).format(Period289.LABEL));
   assert Rules2820.estimate(at,at,10L,log).contains(at.plusMonths(1).format(Period289.LABEL));
   assert Rules2820.estimate(at,at,null,log).isEmpty()&&Rules2820.estimate(at,at,-1L,log).isEmpty();
   assert Rules2820.estimate(at,at.minusMonths(1),40L,log).isEmpty();
   log.remove(at.toString());assert Rules2820.estimate(at,at,10L,log).isEmpty();
  }
  assert Rules2820.due(1500,300,500)==700&&Rules2820.due(1500,300,1300)==0;
  assert Rules2820.match("9876 54","Player","+91-9876543210");
  assert !Rules2820.match("A9876","Player","9876")&&!Rules2820.match("(","Player","9876");
  assert Rules2820.match(" PlaY ","Player",null)&&!Rules2820.match("00","Player",null);
  assert Rules2820.note("  Thank \n  you. ").equals("Thank you.");
  Rules2820.unchanged(2,2);
  try{Rules2820.unchanged(1,2);throw new AssertionError();}catch(IllegalStateException good){}
  try{Rules2820.advance(YearMonth.now(),13);throw new AssertionError();}catch(IllegalArgumentException good){}
  System.out.println("PASS "+cases+" advance selections, 240 stock windows, dues, contact filtering & stale duplicate checks");
 }
}
