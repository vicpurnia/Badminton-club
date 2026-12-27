 // Sharing is a read-only step after commit. Each dialog starts with a fresh unchecked option.
 private void receiptOptions(Member member,String anchor,String filename,RunnablePdf original,boolean legacy){
  if(isFinishing()||isDestroyed())return;
  java.time.YearMonth end=java.time.YearMonth.parse(anchor);
  CheckBox include=new CheckBox(this);
  include.setText("Include this member’s last 6 fee months");
  include.setChecked(false);include.setSaveEnabled(false);include.setTag("receipt:history");
  include.setTextColor(DARK);include.setMinHeight(dp(48));
  LinearLayout body=col();pad(body,20,12);
  body.addView(text(member.name,17,DARK,true));gap(body,9);
  body.addView(text(legacy?"This is a grouped historical statement. Optional recent history ends at the selected reporting month.":"Share the receipt alone or include a private second page for this member.",14,GRAY,false));
  gap(body,10);body.addView(include);
  body.addView(text(end.minusMonths(5).format(Period289.LABEL)+" – "+end.format(Period289.LABEL)+
   " · Net payments by fee month. Grouped historical amounts are never split.",13,GRAY,false));
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  new AlertDialog.Builder(this).setTitle(legacy?"Share statement":"Share receipt")
   .setView(scroll).setNegativeButton("Cancel",null)
   .setPositiveButton("Share",(d,w)->{
    if(!include.isChecked()){sharePdf(filename,original);return;}
    sharePdf("History_"+filename,()->database.runInTransaction((java.util.concurrent.Callable<File>)()->
     new ClubPdf289().attach(this,database.dao(),member,anchor,original.make())));
   }).show();
 }
 private void premiumReport(int span){
  Period289 period=new Period289(reportMonth,span);
  String fname="Badminton_"+(span==1?"Monthly":span==3?"Quarterly":"Annual")+"_"+period.last+".pdf";
  RunnablePdf render=()->database.runInTransaction((java.util.concurrent.Callable<File>)()->
   new ClubPdf289().report(this,database.dao(),period));
  new AlertDialog.Builder(this).setTitle(period.title+"\n"+period.first.format(Period289.LABEL)+" – "+period.last.format(Period289.LABEL))
   .setItems(new String[]{"Preview PDF","Save PDF to phone","Share club PDF · all members"},(d,i)->{
    if(i==0)previewPdf(render);else if(i==1)savePdf(fname,render);else sharePdf(fname,render);
   }).setNegativeButton("Cancel",null).show();
 }
 private void trend289(List<ReportMath.Result> rows,String month){
  sectionHeading("Financial trend","Fee-month cash and spending · up to 6 months");
  LinearLayout card=col();int start=Math.max(0,rows.size()-6);long max=1;
  for(int i=start;i<rows.size();i++){
   ReportMath.Result r=rows.get(i);max=Math.max(max,Math.max(r.collections,r.expenses));
  }
  for(int i=start;i<rows.size();i++){
   ReportMath.Result r=rows.get(i);
   card.addView(text(dateLabel(r.month)+"  ·  Net "+rupee(Math.subtractExact(r.collections,r.expenses)),14,DARK,true));
   long[] amounts={r.collections,r.expenses};
   for(int j=0;j<2;j++){
    int tint=j==0?GREEN:0xff9a491e;
    card.addView(text((j==0?"In  ":"Out  ")+rupee(amounts[j]),12,tint,false));
    LinearLayout track=row();track.setWeightSum(1f);track.setBackgroundColor(LIGHT);
    View bar=new View(this);bar.setBackgroundColor(tint);
    track.addView(bar,new LinearLayout.LayoutParams(0,dp(5),Math.max(0,(float)amounts[j]/max)));
    card.addView(track,fill());gap(card,6);
   }
   gap(card,5);
  }
  card.addView(secondaryButton("Monthly PDF · "+dateLabel(month),()->premiumReport(1)));
  panel(content,card);gap(content,12);
 }
 private void reminder289(MemberCardData item,String month){
  if(month.compareTo(java.time.YearMonth.now().toString())>0){error(new IllegalArgumentException("Choose a current or past fee month"));return;}
  background(()->{
   LedgerDao dao=database.dao();LedgerMeta meta=dao.meta();String raw=meta.inventoryStockJson;
   String id=item.member.id;PremiumV26State.Profile profile=PremiumV26State.profiles(raw,knownMembers()).get(id);
   PremiumV26State.FeeSummary fees=PremiumV26State.feeSummary(raw,id,month,month,dao.contributions());
   if((profile!=null&&!profile.active)||!PremiumV26State.billableMonth(raw,id,month)||
       fees.configuredMonths!=1||fees.arrears<=0)throw new IllegalArgumentException("No assessed balance to remind for this month.");
   String message="Hello "+effectiveName(item.member,PremiumV26State.profiles(raw,knownMembers()))+
    ", our "+meta.club+" records show "+rupee(fees.arrears)+" pending for "+dateLabel(month)+
    ". If you’ve already paid, please share the payment details so we can check. Thank you.";
   runOnUiThread(()->{
    if(isFinishing()||isDestroyed()||!month.equals(reportMonth))return;
    new AlertDialog.Builder(this).setTitle("Review fee reminder").setMessage(message)
     .setNegativeButton("Cancel",null).setPositiveButton("Choose app",(d,w)->{
      try{startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,message),"Share reminder · choose recipient"));}
      catch(Exception ex){error(ex);}
     }).show();
   });
  });
 }
 private static final int WRITE_PHOTOS=2891,READ_PHOTOS=2892;
 private boolean vaultPicker;
 private byte[] vaultOutput;
 private void openPhotoArchive(){
  if(vaultPicker||memberPhotoBusy())return;
  Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
  try{vaultPicker=true;startActivityForResult(pick,READ_PHOTOS);}
  catch(Exception e){vaultPicker=false;error(e);}
 }
 private EditText photoPassword(String hint){
  EditText field=PremiumV283Ui.field(this);field.setHint(hint);field.setSingleLine();
  field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
  field.setSaveEnabled(false);field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);return field;
 }
 private void photoVault(Uri input){
  if(vaultPicker||memberPhotoBusy())return;
  boolean export=input==null;
  LinearLayout form=col();pad(form,20,14);
  form.addView(text(export?"Separate encrypted photo file. Keep the password safe. Financial data needs its own verified backup.":"Check the encrypted file against the restored ledger before adding any photos.",14,GRAY,false));
  EditText pass=photoPassword("Password · 12–256 characters"),again=photoPassword("Repeat password");
  gap(form,12);form.addView(pass);if(export)form.addView(again);
  ScrollView scroll=new ScrollView(this);scroll.addView(form);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(export?"Back up photos":"Verify photo backup").setView(scroll)
   .setNegativeButton("Cancel",null).setPositiveButton(export?"Prepare":"Verify",null).create();
  dialog.setOnDismissListener(d->{pass.setText("");again.setText("");});
  dialog.show();
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   if(pass.length()<12||pass.length()>256){pass.setError("Use 12–256 characters");return;}
   if(export&&!android.text.TextUtils.equals(pass.getText(),again.getText())){again.setError("Passwords differ");return;}
   if(vaultPicker||!memberPhotoWork.compareAndSet(false,true))return;
   char[] key=new char[pass.length()];pass.getText().getChars(0,key.length,key,0);
   dialog.dismiss();
   background(()->{
    try{
     requireImportedLedger();
     if(export){
      byte[] sealed=PortraitVault289.pack(this,database.dao(),key);
      PortraitVault289.Review check=PortraitVault289.review(this,database.dao(),new ByteArrayInputStream(sealed),key);
      if(check.different>0||!check.missing.isEmpty())throw new IOException("Backup differs from photos");
      runOnUiThread(()->{
       if(isFinishing()||isDestroyed())return;
       vaultOutput=sealed;vaultPicker=true;
       try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
        .setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE,"Club_"+java.time.LocalDate.now()+".bphotos"),WRITE_PHOTOS);}
       catch(Exception ex){vaultOutput=null;vaultPicker=false;error(ex);}
      });
     }else{
      PortraitVault289.Review result=PortraitVault289.review(this,database.dao(),getContentResolver().openInputStream(input),key);
      runOnUiThread(()->{
       if(isFinishing()||isDestroyed())return;
       AlertDialog.Builder review=new AlertDialog.Builder(this).setTitle("Photo recovery").setMessage(result.summary()).setNegativeButton("Close",null);
       if(!result.missing.isEmpty())review.setPositiveButton("Restore missing",(d,w)->restorePhotos289(result));
       review.show();
      });
     }
    }finally{Arrays.fill(key,'\0');memberPhotoWork.set(false);}
   });
  });
 }
 private void restorePhotos289(PortraitVault289.Review result){
  if(!memberPhotoWork.compareAndSet(false,true))return;
  background(()->{
   try{
    int n=result.restore(this);
    runOnUiThread(()->Toast.makeText(getApplicationContext(),n+" missing photos restored",Toast.LENGTH_LONG).show());
   }finally{memberPhotoWork.set(false);}
  });
 }
 private void vaultResult(int req,int code,Intent data){
  final byte[] sealed=vaultOutput;vaultOutput=null;vaultPicker=false;
  if(code!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  if(req==READ_PHOTOS){photoVault(uri);return;}
  if(sealed==null){error(new IOException("The export session ended. Prepare the photo backup again."));return;}
  background(()->{
   try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
    if(out==null)throw new IOException("Cannot open destination");out.write(sealed);out.flush();
   }
   if(!java.security.MessageDigest.isEqual(sealed,PortraitVault289.read(getContentResolver().openInputStream(uri),sealed.length)))
    throw new IOException("Saved file differs from the encrypted backup. Retry with another folder.");
   runOnUiThread(()->Toast.makeText(getApplicationContext(),"Encrypted photo file saved and verified",Toast.LENGTH_LONG).show());
  });
 }
