package com.vinayak.badminton.nativepreview;
import android.content.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/** A receipt identity survives process death. It contains no player details or amounts.
 * Only inspect it after a committed Room read. Never queue or replay a payment. */
final class Safety25 {
 static final long DAY=86400000L;
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences("payment_review25",Context.MODE_PRIVATE);}
 static String pending(Context c){return prefs(c).getString("submission","");}
 static synchronized void begin(Context c,String id){
  if(id==null||!id.startsWith("pay-")||id.length()>128)throw new IllegalArgumentException("Invalid payment reference");
  if(!pending(c).isEmpty())throw new IllegalStateException("Review the interrupted payment on Home before collecting again.");
  if(!prefs(c).edit().putString("submission",id).commit())throw new IllegalStateException("Could not save a recovery reference. Check free space before recording a payment.");
 }
 static synchronized boolean clear(Context c,String id){
  return id!=null&&!id.isEmpty()&&id.equals(pending(c))&&prefs(c).edit().remove("submission").commit();
 }
 static String result(List<Contribution> rows,String id){
  if(id.isEmpty())return "";
  for(Contribution row:rows)if(id.equals(row.id))
   return "Payment saved · ₹ "+ClubPdf289.num(row.amount)+" for "+row.feeMonth+". Do not enter it again. Check the receipt and make a new backup.";
  return "No saved payment with this reference. Check the ledger and money received before entering anything again.";
 }
 static String freshness(long now,long saved,long limit){
  if(saved<=0)return "No verified copy";
  if(saved>now)return "Check device clock";
  if(now-saved>=limit)return "Refresh needed";
  return "Recent";
 }
 static String external(Context c,long now){
  if(!BackupGuardian.folderSelected(c))return "No external folder selected. Keep a separate verified copy.";
  SharedPreferences p=c.getSharedPreferences("vinayak_badminton_backup_guardian",Context.MODE_PRIVATE);
  long out=p.getLong("last_external_backup_ms",0),local=p.getLong("last_backup_ms",0);
  if(!BackupGuardian.lastError(c).isEmpty())return "Backup error · check the selected folder and make a new copy.";
  String status=freshness(now,out,7*DAY);
  if(!"Recent".equals(status))return status+" · external copy. Refresh at least weekly.";
  if(out<local)return "External copy predates the latest private save. Refresh it.";
  return "Recent external save · compare the actual file before updating.";
 }
 static String privateStatus(Context ctx,LedgerDatabase db,long now){
  try{
   String check=BackupGuardian.verifyLatestPrivate(ctx);
   File[] files=new File(ctx.getFilesDir(),"verified_backups").listFiles((dir,n)->n.startsWith("Badminton_Verified_")&&n.endsWith(".json"));
   if(files==null||files.length==0)throw new IOException("Missing backup");
   Arrays.sort(files,Comparator.comparing(File::getName));File latest=files[files.length-1];
   if(!check.contains(latest.getName())||latest.length()>BackupGuardian.MAX_BACKUP_BYTES)throw new IOException("Recheck latest copy");
   long saved=latest.lastModified();byte[] bytes=Files.readAllBytes(latest.toPath());
   PremiumV27BackupStaging.verify(latest,bytes);
   MigrationCodec.Preview verified=MigrationCodec.inspect(new String(bytes,StandardCharsets.UTF_8));
   MigrationCodec.Preview current=MigrationCodec.inspect(MigrationCodec.exportVerified(db));
   boolean matches=PremiumV26BackupCompare.compare(current.ledger,verified.ledger).exact;
   if(!check.equals(BackupGuardian.verifyLatestPrivate(ctx)))throw new IOException("Changed during review");
   if(!matches)return "Different from current ledger. Back up again before an upgrade.";
   return freshness(now,saved,DAY)+" · exact private match · "+new java.text.SimpleDateFormat("dd MMM yyyy, HH:mm",Locale.ENGLISH).format(new Date(saved));
  }catch(Exception e){return "Private backup missing or unverified. Back up now and recheck.";}
 }
}
