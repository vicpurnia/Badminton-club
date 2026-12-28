package com.vinayak.badminton.nativepreview;
import android.content.Context;
import java.io.*;
import java.util.*;
import java.time.*;
import java.security.MessageDigest;

/** Only aggregate reports explicitly saved by the user. Per application, independent of ledger backups. */
final class Reports39 {
 static File dir(Context ctx){return new File(ctx.getNoBackupFilesDir(),"clubReports39");}
 static String digest(File f)throws Exception{
  if(!f.isFile()||f.length()<100||f.length()>16L*1024*1024)throw new IOException("Check report size");
  MessageDigest d=MessageDigest.getInstance("SHA-256");
  try(FileInputStream in=new FileInputStream(f)){
   byte[] buffer=new byte[16384];int n;while((n=in.read(buffer))!=-1)d.update(buffer,0,n);
  }
  StringBuilder out=new StringBuilder();for(byte b:d.digest())out.append(String.format(Locale.ROOT,"%02x",b&255));
  return out.toString();
 }
 static void copy(File source,File dest)throws IOException{
  try(InputStream in=new FileInputStream(source);FileOutputStream out=new FileOutputStream(dest)){
   byte[] buffer=new byte[16384];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);out.getFD().sync();
  }
 }
 static final class Entry {
  final File file;final String label,key,hash;
  Entry(File f){
   file=f;String[] parts=f.getName().split("_");YearMonth end=YearMonth.parse(parts[0]);int type=Integer.parseInt(parts[1]);
   long time=Long.parseLong(parts[2]);hash=parts[3].substring(0,64);
   String stamp=java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss",Locale.ENGLISH)
    .format(Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()));
   label=Period39.NAMES[type]+" · through "+end.format(Period289.LABEL)+"\nSaved "+stamp;
   key=(end+" "+Period39.NAMES[type]+" "+end.format(Period289.LABEL)+" "+hash.substring(0,8)).toLowerCase(Locale.ROOT);
  }
  boolean matches(String q){
   for(String term:q.trim().toLowerCase(Locale.ROOT).split("\\s+"))if(!key.contains(term))return false;
   return true;
  }
  File preview(Context ctx)throws Exception{
   File temp=File.createTempFile("Archive_",".pdf",ctx.getCacheDir());
   try{
    if(!hash.equals(digest(file)))throw new IOException("Report changed. Generate a fresh copy from the ledger.");
    copy(file,temp);
    if(!hash.equals(digest(temp)))throw new IOException("Report changed during reading.");
    return temp;
   }catch(Exception e){temp.delete();throw e;}
  }
 }
 static List<Entry> list(File dir)throws IOException{
  List<Entry> rows=new ArrayList<>();
  if(!dir.exists())return rows;
  File[] files=dir.listFiles();if(files==null)throw new IOException("Cannot read saved reports");
  Arrays.sort(files,Comparator.comparing(File::getName).reversed());
  for(File f:files)if(f.isFile()&&f.getName().matches("[0-9]{4}-[0-9]{2}_[0-3]_[0-9]{13}_[0-9a-f]{64}\\.pdf"))
   rows.add(new Entry(f));
  return rows;
 }
 static synchronized Entry store(File dir,Period39 report,File pdf)throws Exception{
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Report folder unavailable");
  String hash=digest(pdf);
  for(Entry e:list(dir))if(e.hash.equals(hash)&&hash.equals(digest(e.file)))return e;
  File tmp=File.createTempFile("writing",".part",dir);
  try{
   copy(pdf,tmp);if(!digest(tmp).equals(hash))throw new IOException("Report write incomplete");
   File target=new File(dir,report.y.last+"_"+report.kind+"_"+System.currentTimeMillis()+"_"+hash+".pdf");
   if(target.exists()||!tmp.renameTo(target))throw new IOException("Report not saved");
   return new Entry(target);
  }finally{tmp.delete();}
 }
}
