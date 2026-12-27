package com.vinayak.badminton.nativepreview;
import java.util.*;
public final class Period289Test {
 public static void main(String[] args){
  Period289.History h=new Period289.History("a","2027-02");
  h.add("a","2026-08","cash",5000); h.add("a","2026-09","cash",100);
  h.add("a","2026-12","cash",900);h.add("a","2026-12","cash",600);
  h.add("a","2027-02","cash",700);h.add("a","2027-02","cash",0);
  h.add("a","2027-03","cash",5000);h.add("b","2026-09","cash",4000);
  h.add("a","2026-09","packs",20);
  assert h.total()==2300&&h.records[3]==2&&h.records[5]==1&&h.cash[4]==0;
  assert h.at(0).toString().equals("2026-09");
  for(int m=1;m<=12;m++){
   String ym=String.format(Locale.ROOT,"2026-%02d",m);
   for(int span:new int[]{1,3,12}){
    Period289 p=new Period289(ym,span);
    assert p.includes(ym)&&!p.includes(p.first.minusMonths(1).toString())&&!p.includes(p.last.plusMonths(1).toString());
    assert p.first.getMonthValue()==1+span*((m-1)/span);
   }
  }
  Map<String,Long> use=new HashMap<>();
  use.put("2026-12",12L);use.put("2027-01",18L);
  assert Period289.forecast("2027-02",30L,use).startsWith("Log");
  use.put("2027-02",15L);
  assert Period289.forecast("2027-02",30L,use).contains("2.0 months");
  assert Period289.forecast("2027-02",null,use).contains("Confirm");
  assert Period289.forecast("2027-02",-1L,use).contains("Reconcile");
  System.out.println("PASS member isolation, split payments, voids, noncash, calendar boundaries and forecasting");
 }
}
