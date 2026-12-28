package com.vinayak.badminton.nativepreview;
import java.io.*;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import android.content.Context;

final class Archive33 {
 static String read(File file)throws Exception{
  long length=file.length();
  if(!file.isFile()||length<=0||length>BackupGuardian.MAX_BACKUP_BYTES)throw new IOException("Check file size");
  byte[] bytes=new byte[(int)length];
  try(DataInputStream in=new DataInputStream(new FileInputStream(file))){
   in.readFully(bytes);
   if(in.read()!=-1)throw new IOException("File changed");
  }
  StringBuilder suffix=new StringBuilder("_");
  byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);
  for(int i=0;i<4;i++)suffix.append(String.format(Locale.ROOT,"%02x",digest[i]&255));
  if(!file.getName().endsWith(suffix+".json"))throw new IOException("Name mismatch");
  String json=new String(bytes,StandardCharsets.UTF_8);
  MigrationCodec.inspect(json);
  return json;
 }
 static String review(Context ctx,File dir,LedgerDatabase db)throws Exception{
  File[] files=dir.listFiles((folder,n)->n.startsWith("Badminton_Verified_")&&n.endsWith(".json"));
  if(files==null||files.length==0)return "No private copies found. Make and verify an external backup.";
  Arrays.sort(files,Comparator.comparing(File::getName).reversed());
  int valid=0;String recovery=null;StringBuilder report=new StringBuilder();
  for(File f:files){
   String json;String name=f.getName();
   try{json=read(f);}
   catch(Exception e){report.append("\nCheck failed · ").append(name);continue;}
   valid++;report.append("\nReadable · ").append(name);
   if(recovery!=null)continue;
   try{
    String run=BackupRecoveryV259.dryRun(ctx,json);
    if(!json.equals(read(f)))throw new IOException("Copy changed");
    boolean same=PremiumV26BackupCompare.compare(MigrationCodec.inspect(MigrationCodec.exportVerified(db)).ledger,MigrationCodec.inspect(json).ledger).exact;
    recovery=(f.equals(files[0])?"Newest copy":"Older fallback · check newer payments")+"\n"+name+"\n"+
     (same?"Matches the ledger at review.":"Differs from the ledger. Review before restoring.")+"\n"+run;
   }catch(Exception e){report.append(" · rehearsal incomplete");}
  }
  return valid+"/"+files.length+" passed filename checksum and import checks.\n"+
   (recovery==null?"No successful rehearsal. Keep every existing copy.":recovery)+
   "\n\nNo records were restored. Uninstalling removes private copies. Keep a verified external backup.\n"+report;
 }
}
