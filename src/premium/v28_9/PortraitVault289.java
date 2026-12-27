package com.vinayak.badminton.nativepreview;

import android.content.Context;
import android.graphics.*;
import java.io.*;
import java.nio.file.Files;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** Separate authenticated photo archive. No Room imports, account writes or file names from documents. */
final class PortraitVault289 {
 private static final int LIMIT=12_000_000, MAGIC=0x42504831;
 private static final SecureRandom random=new SecureRandom();
 static byte[] read(InputStream input,int max)throws IOException{
  if(input==null)throw new IOException("Document unavailable");
  try(InputStream in=input;ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] chunk=new byte[16384];
   for(int n;(n=in.read(chunk))!=-1;){
    if(n==0||n>max-out.size())throw new IOException("Invalid or oversized file");
    out.write(chunk,0,n);
   }
   return out.toByteArray();
  }
 }
 private static void validate(byte[] data)throws IOException{
  BitmapFactory.Options b=new BitmapFactory.Options();b.inJustDecodeBounds=true;
  BitmapFactory.decodeByteArray(data,0,data.length,b);
  if(b.outWidth!=384||b.outHeight!=384||!"image/jpeg".equals(b.outMimeType)||
     data[data.length-2]!=(byte)0xff||data[data.length-1]!=(byte)0xd9)
   throw new IOException("Invalid member portrait");
  Bitmap image=BitmapFactory.decodeByteArray(data,0,data.length);
  if(image==null)throw new IOException("Unreadable portrait");image.recycle();
 }
 static byte[] portrait(File file)throws IOException{
  byte[] bytes=read(new FileInputStream(file),1_499_999);validate(bytes);return bytes;
 }
 static String inspect(Context ctx,List<Member> members)throws Exception{
  int good=0;
  for(Member m:members){
   File f=PremiumV28MemberPhotos.file(ctx,m.id);
   if(f.exists()){portrait(f);good++;}
  }
  if(good!=PremiumV28MemberPhotos.count(ctx))throw new IOException("Unmatched photo files. Check original member IDs.");
  return good+" readable portraits matched to the roster. Verify the separate photo backup before moving phones.";
 }
 private static Cipher cipher(int mode,char[] pass,byte[] salt,byte[] iv)throws Exception{
  if(pass.length<12||pass.length>256)throw new IOException("Use a password of 12–256 characters");
  PBEKeySpec spec=new PBEKeySpec(pass,salt,240000,256);
  byte[] raw=null;
  try{
   raw=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
   Cipher gcm=Cipher.getInstance("AES/GCM/NoPadding");
   gcm.init(mode,new SecretKeySpec(raw,"AES"),new GCMParameterSpec(128,iv));
   gcm.updateAAD("Badminton/Portraits/v1".getBytes(java.nio.charset.StandardCharsets.UTF_8));
   return gcm;
  }finally{spec.clearPassword();if(raw!=null)Arrays.fill(raw,(byte)0);}
 }
 static byte[] pack(Context ctx,LedgerDao dao,char[] pass)throws Exception{
  List<Member> members=dao.members();int count=0;
  ByteArrayOutputStream clear=new ByteArrayOutputStream();
  try(DataOutputStream out=new DataOutputStream(clear)){
   out.writeUTF(dao.meta().club);
   for(Member m:members){
    File f=PremiumV28MemberPhotos.file(ctx,m.id);if(!f.exists())continue;
    byte[] data=portrait(f);
    out.writeUTF(m.id);out.writeUTF(m.name);out.writeInt(data.length);out.write(data);
    if(clear.size()>LIMIT)throw new IOException("Photo archive exceeds 12 MB. No partial export was made.");
    count++;
   }
  }
  if(count==0||count!=PremiumV28MemberPhotos.count(ctx))throw new IOException("No photos or unmatched member photos. Check Members first.");
  byte[] salt=new byte[16],iv=new byte[12];random.nextBytes(salt);random.nextBytes(iv);
  ByteArrayOutputStream sealed=new ByteArrayOutputStream();
  try(DataOutputStream out=new DataOutputStream(sealed)){
   out.writeInt(MAGIC);out.write(salt);out.write(iv);
   out.write(cipher(Cipher.ENCRYPT_MODE,pass,salt,iv).doFinal(clear.toByteArray()));
  }
  return sealed.toByteArray();
 }
 static final class Review {
  final Map<String,byte[]> missing=new LinkedHashMap<>();
  int same,different;
  String summary(){
   return "Verified photo archive\n\nMatches on phone  "+same+"\nMissing here  "+missing.size()+
    "\nDifferent existing photos  "+different+"\n\nOnly missing photos can be restored. Existing images and the ledger are kept.";
  }
  int restore(Context ctx)throws Exception{
   int added=0;
   for(Map.Entry<String,byte[]> item:missing.entrySet()){
    File target=PremiumV28MemberPhotos.file(ctx,item.getKey());
    if(target.exists())continue;
    File stage=File.createTempFile("restore-", ".tmp",target.getParentFile());
    try{
     try(FileOutputStream out=new FileOutputStream(stage)){out.write(item.getValue());out.getFD().sync();}
     if(!MessageDigest.isEqual(portrait(stage),item.getValue()))throw new IOException("Photo verification failed");
     Files.move(stage.toPath(),target.toPath());added++;
    }catch(IOException e){throw new IOException(added+" restored before a file error. Verify and retry missing photos.",e);}
    finally{stage.delete();}
   }
   return added;
  }
 }
 static Review review(Context ctx,LedgerDao dao,InputStream file,char[] pass)throws Exception{
  byte[] bytes=read(file,LIMIT+48);
  if(bytes.length<49)throw new IOException("Incomplete portrait file");
  DataInputStream header=new DataInputStream(new ByteArrayInputStream(bytes));
  if(header.readInt()!=MAGIC)throw new IOException("Choose a .bphotos archive");
  byte[] salt=new byte[16],iv=new byte[12];header.readFully(salt);header.readFully(iv);
  byte[] clear;
  try{clear=cipher(Cipher.DECRYPT_MODE,pass,salt,iv).doFinal(bytes,32,bytes.length-32);}
  catch(BadPaddingException ex){throw new IOException("Wrong password or modified photo archive");}
  Review result=new Review();Map<String,String> roster=new HashMap<>();
  for(Member m:dao.members())roster.put(m.id,m.name);
  Set<String> seen=new HashSet<>();
  try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(clear))){
   if(!in.readUTF().equals(dao.meta().club))throw new IOException("Wrong club. Restore the correct ledger first.");
   while(in.available()>0){
    String id=in.readUTF(),name=in.readUTF();int length=in.readInt();
    if(!name.equals(roster.get(id))||!seen.add(id))throw new IOException("Unmatched or repeated member. Check the financial ledger first.");
    if(length<=100||length>=1_500_000||length>in.available())throw new IOException("Invalid portrait length");
    byte[] img=new byte[length];in.readFully(img);validate(img);
    File dst=PremiumV28MemberPhotos.file(ctx,id);
    if(!dst.exists())result.missing.put(id,img);
    else if(MessageDigest.isEqual(img,portrait(dst)))result.same++;
    else result.different++;
   }
   if(seen.isEmpty())throw new IOException("Empty archive");
   return result;
  }finally{Arrays.fill(clear,(byte)0);}
 }
}
