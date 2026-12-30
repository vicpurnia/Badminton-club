package com.vinayak.badminton.nativepreview;

import android.content.Context;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** Read-only verification. The selected file is never staged for import. */
final class Backup41 {
 interface Source { InputStream open() throws IOException; }
 static String read(Source source)throws IOException{
  try(InputStream in=source.open();ByteArrayOutputStream out=new ByteArrayOutputStream()){
   if(in==null)throw new IOException("File unavailable");
   byte[] buf=new byte[16384];
   for(int n;(n=in.read(buf))!=-1;){
    if(n==0||n>BackupGuardian.MAX_BACKUP_BYTES-out.size())throw new IOException("Invalid backup length");
    out.write(buf,0,n);
   }
   if(out.size()==0)throw new IOException("Empty backup");
   return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(out.toByteArray())).toString();
  }
 }
 static final class Result {
  final boolean exact;
  final String detail;
  Result(boolean ok,String message){exact=ok;detail=message;}
 }
 static Result verify(Context context,LedgerDatabase live,Source source)throws Exception{
  String json=read(source);
  MigrationCodec.Preview saved=MigrationCodec.inspect(json);
  String rehearsal=Insights37.rehearsal(context,json);
  if(!json.equals(read(source)))throw new IOException("File changed while reading");
  MigrationCodec.Preview installed=MigrationCodec.inspect(MigrationCodec.exportVerified(live));
  boolean same=PremiumV26BackupCompare.compare(installed.ledger,saved.ledger).exact;
  return new Result(same,Recovery27.compare(installed,saved)+"\n\nIn-memory recovery\n"+rehearsal);
 }
 static int level(String local,String external,String comparison){
  if(!local.contains("exact private match")||comparison.startsWith("Different ledgers")||
    comparison.startsWith("Could not verify")||external.startsWith("Backup error"))return 2;
  return local.startsWith("Recent")&&external.startsWith("Recent external save")&&
   comparison.startsWith("Exact ledger match")?0:1;
 }
 static String advice(int level){
  if(level==0)return "Both copies match · recheck after each change.";
  if(level==2)return "Check backups before upgrading. Keep all earlier copies.";
  return "Review backup age and location. Refresh private copies daily and external copies weekly.";
 }
}
