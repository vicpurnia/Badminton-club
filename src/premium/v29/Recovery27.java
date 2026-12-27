package com.vinayak.badminton.nativepreview;
import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

final class Recovery27 {
 interface Writer { void write(FileOutputStream out,byte[] data)throws IOException; }
 // Stage beside the destination. A failure can discard only this new stage.
 static synchronized void publish(File dest,byte[] data,long usable,Writer writer)throws Exception{
  if(data.length==0||data.length>BackupGuardian.MAX_BACKUP_BYTES)throw new IOException("Invalid backup length.");
  if(usable<data.length+65536L)throw new IOException("Low storage. Free space and back up again. Earlier copies were kept.");
  if(dest.exists())throw new IOException("Snapshot already exists. Retry with a new filename.");
  // This single-process app serializes all stage writers. Only our own partial
  // files can be left here after process death. Never sweep verified snapshots.
  File[] abandoned=dest.getParentFile().listFiles((dir,name)->name.startsWith(".stage27-")&&name.endsWith(".part"));
  if(abandoned!=null)for(File f:abandoned)if(f.isFile())f.delete();
  File tmp=File.createTempFile(".stage27-", ".part",dest.getParentFile());
  try{
   try(FileOutputStream stream=new FileOutputStream(tmp)){
    writer.write(stream,data);stream.flush();stream.getFD().sync();
   }
   verify(tmp,data);
   if(dest.exists()||!tmp.renameTo(dest))throw new IOException("Cannot finish backup. Retry after checking storage.");
   verify(dest,data);
  }finally{if(tmp.exists())tmp.delete();}
 }
 private static void verify(File file,byte[] data)throws Exception{
  if(file.length()!=data.length)throw new IOException("Backup length changed.");
  byte[] saved=Files.readAllBytes(file.toPath());
  if(!Arrays.equals(saved,data))throw new IOException("Stored bytes differ. Check device storage.");
  MigrationCodec.inspect(new String(saved,StandardCharsets.UTF_8));
 }
 static String preview(MigrationCodec.Preview p){
  return "Backup through "+p.lastMonth+"\n"+p.players+" members  ·  "+p.payments+" payments  ·  "+p.expenses+
    " expenses  ·  "+p.stockUsage+" usage entries\nOpening ₹ "+ClubPdf289.num(p.openingBalance)+
    "   /   Closing ₹ "+ClubPdf289.num(p.closingBalance)+"\nHistorical differences  "+p.differences.size()+
    "\nMember photos require the separate photo backup.";
 }
 static String compare(MigrationCodec.Preview live,MigrationCodec.Preview other)throws Exception{
  boolean exact=PremiumV26BackupCompare.compare(live.ledger,other.ledger).exact;
  return (exact?"Exact ledger match":"Different ledgers • review before upgrading")+
   "\nInstalled  "+live.players+" members  ·  "+live.payments+" payments  ·  closing ₹ "+ClubPdf289.num(live.closingBalance)+
   " through "+live.lastMonth+"\n"+preview(other)+"\nExisting data cannot be replaced.";
 }
 static String external(Context ctx,MigrationCodec.Preview live){
  if(!BackupGuardian.folderSelected(ctx))return "No folder selected. Compare a separate saved JSON before upgrading.";
  try{return BackupGuardian.external27(ctx,live);}
  catch(Exception e){return "Could not verify the external file. Check access and make another copy.";}
 }
 // Repeated amounts are a review signal, never an instruction to delete a receipt.
 static final class Duplicates {
  final Set<String> ids=new HashSet<>();
  final Map<List<String>,String> known=new HashMap<>();
  int references;
  Duplicates(LedgerMeta meta,List<Contribution> rows){
   Set<String> seen=new HashSet<>();
   Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,rows);
   for(Contribution c:rows)if("cash".equals(c.kind)){
    if(!seen.add(c.id)){references++;ids.add(c.id);}
    if(c.approximate||c.receivedDate==null||c.receivedDate.isEmpty())continue;
    long n=changes.containsKey(c.id)?changes.get(c.id).effective:c.amount;
    if(n<=0)continue;
    List<String> key=key(c.memberId,c.feeMonth,n,c.receivedDate);
    String first=known.putIfAbsent(key,c.id);
    if(first!=null){ids.add(first);ids.add(c.id);}
   }
  }
  List<String> key(String id,String month,long amount,String date){return Arrays.asList(id,month,Long.toString(amount),date);}
  String warning(String id,String month,long amount,String date){
   String ref=known.get(key(id,month,amount,date));
   return ref==null?"":"\n\nPossible duplicate. Same member, date, fee month and net amount. Check receipt #"+ref+" before continuing.";
  }
  String summary(){return "Repeated receipt IDs  "+references+"\nReceipts to review  "+ids.size()+
    "\nMatches use member, date, fee month and net amount. Unknown dates are excluded. No entries are merged.";}
 }
}
