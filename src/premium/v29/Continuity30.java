package com.vinayak.badminton.nativepreview;
import android.content.Context;
import java.io.File;
import java.time.YearMonth;
import java.util.*;

final class Continuity30 {
 static String copies(Context ctx){
  File home=new File(ctx.getFilesDir(),"verified_backups");
  File[] files=home.listFiles((dir,name)->name.startsWith("Badminton_Verified_")&&name.endsWith(".json"));
  long bytes=0;int n=0;
  if(files!=null)for(File f:files)if(f.isFile()){n++;bytes+=f.length();}
  return "Private snapshots · "+n+"   /   "+Club28.indian((bytes+1023)/1024)+" KB\nFree space · "+Club28.indian(ctx.getFilesDir().getUsableSpace()/1048576)+" MB";
 }
 static String carry(List<ReportMath.Result> rows){
  StringBuilder sb=new StringBuilder();
  for(int i=rows.size()-1;i>=1;i--){
   ReportMath.Result b=rows.get(i),a=rows.get(i-1);
   YearMonth key=YearMonth.parse(b.month);
   if(key.getMonthValue()!=1&&key.getMonthValue()!=4)continue;
   String title=key.getMonthValue()==1?"Calendar":"Financial";
   if(sb.indexOf(title)>=0)continue;
   if(sb.length()>0)sb.append("\n");
   boolean ok=YearMonth.parse(a.month).plusMonths(1).equals(key)&&a.closing==b.opening;
   sb.append(title+" · "+a.month+" → "+b.month+"\nClosing ₹"+Club28.indian(a.closing)+"   /   Opening ₹"+Club28.indian(b.opening)+(ok?" · Match":" · Check difference"));
  }
  return sb.length()==0?"No complete year boundary in this period.":sb.toString();
 }
 static boolean include(String q,boolean adjusted,long net){
  return adjusted&&(q.equals("!changed")||q.equals("!void")&&net==0);
 }
}
