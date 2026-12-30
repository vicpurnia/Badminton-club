 private static final int CHECK_JSON41=25441;
 private void pick41(){
  Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
  picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  try{startActivityForResult(picker,CHECK_JSON41);}
  catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"File picker unavailable",Toast.LENGTH_LONG).show();}
 }
 private void check41(android.net.Uri uri){
  if(uri==null||!"content".equals(uri.getScheme()))return;
  background(()->{
   requireImportedLedger();
   try{
    Backup41.Result result=Backup41.verify(this,database,()->getContentResolver().openInputStream(uri));
    postRecoveryUi(()->display41(result.exact?"Verified · exact ledger match":"Different ledgers · review",result.detail,result.exact));
   }catch(Exception failure){
    postRecoveryUi(()->display41("Could not verify this file","Keep your current copies. Check file access, then select an intact verified ledger JSON.",false));
   }
  });
 }
 private void display41(String title,String detail,boolean ok){
  LinearLayout body=col();pad(body,18,15);
  TextView status=text(title,18,ok?GREEN:ink2820(0xff983c20),true);status.setTag("backup41:result");body.addView(status);
  gap(body,9);body.addView(text("Read only · installed ledger unchanged",14,DARK,true));gap(body,12);
  body.addView(text(detail,15,DARK,false));ScrollView pane=new ScrollView(this);pane.addView(body);
  new AlertDialog.Builder(this).setView(pane).setPositiveButton("Close",null).show();
 }
 private void health41(LinearLayout body,String local,String external,String file){
  int level=Backup41.level(local,external,file);
  TextView summary=text(Backup41.advice(level),16,level==0?GREEN:ink2820(level==1?0xff985000:0xff983c20),true);
  summary.setTag("backup41:status");body.addView(summary);gap(body,9);
  body.addView(text("Check a separate ledger JSON without importing it. Member photos need their own backup.",14,DARK,false));
  Button check=secondaryButton("Verify external JSON · read only",this::pick41);
  check.setSingleLine(false);check.setTag("backup41:select");body.addView(check,fill());gap(body,10);
 }
