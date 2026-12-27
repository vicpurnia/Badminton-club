package com.vinayak.badminton.nativepreview;
import java.util.Locale;
final class ReceiptSearch26 {
 static boolean match(String q,String names,String period,long value,String id,String date,String method,long original){
  if(q.isEmpty())return true;
  if(q.startsWith("="))return q.substring(1).trim().equals(Long.toString(value));
  if(q.startsWith("#"))return !id.isEmpty()&&q.length()>1&&id.toLowerCase(Locale.ROOT).contains(q.substring(1));
  if(date.length()==10)date+=" "+date.substring(8)+"/"+date.substring(5,7)+"/"+date.substring(0,4);
  String hay=(names+" "+period+" "+value+" "+id+" "+date+" "+method+" "+original).toLowerCase(Locale.ROOT);
  for(String word:q.split("\\s+"))if(!hay.contains(word))return false;
  return true;
 }
}
