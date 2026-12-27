 private boolean resumed25;
 @Override protected void onResume(){
  super.onResume();
  if(resumed25&&"Home".equals(tab))background(this::privateHealth2820);
  resumed25=true;
 }
 private void privateHealth2820(){
  if(database.dao().meta()==null)return;
  long now=System.currentTimeMillis();
  String message=Safety25.privateStatus(this,database,now)+"\n"+Safety25.external(this,now);
  postRecoveryUi(()->{health2820=message;if(healthLabel2820!=null)healthLabel2820.setText(message);});
 }
 private void interrupted25(String reference,String status){
  if(reference.isEmpty()||!reference.equals(Safety25.pending(this)))return;
  LinearLayout card=col();card.setTag("home:interrupted");
  card.addView(text("Check interrupted payment",17,DARK,true));gap(card,8);
  TextView state=text(status,15,DARK,false);state.setTag("payment:result");card.addView(state);gap(card,6);
  TextView id=text(reference,12,GRAY,false);id.setTextIsSelectable(true);card.addView(id);
  gap(card,8);card.addView(secondaryButton("Open receipt library",this::showReceiptLibrary),fill());gap(card,6);
  Button done=button("Finish payment review",()->new AlertDialog.Builder(this).setTitle("Payment reviewed?")
   .setMessage(status+"\n\nThis clears only the reminder. No payment will be added or removed.")
   .setNegativeButton("Go back",null).setPositiveButton("Reviewed",(d,w)->background(()->{
    if(!Safety25.clear(this,reference))throw new IOException("Recovery reference changed. Check Home.");
    postRecoveryUi(()->selectTab("Home"));
   })).show());
  done.setTag("payment:finish-review");card.addView(done,fill());panel(content,card);
 }
 private void reviewRow25(LinearLayout body,String label,String detail){
  LinearLayout info=col();info.addView(text(label,15,GREEN,true));gap(info,5);
  info.addView(text(detail,14,DARK,false));panel(body,info);
 }
 private void readiness25(){
  background(()->{
   requireImportedLedger();
   long now=System.currentTimeMillis();
   String local=Safety25.privateStatus(this,database,now),external=Safety25.external(this,now);
   String id=Safety25.pending(this),pending=Safety25.result(database.dao().contributions(),id);
   MigrationCodec.Preview snapshot=MigrationCodec.inspect(MigrationCodec.exportVerified(database));
   String ledger=snapshot.players+" players · "+snapshot.payments+" payments · "+snapshot.expenses+" expenses\nClosing balance "+rupee(snapshot.closingBalance)+
    "\nHistorical differences · "+snapshot.differences.size()+". Keep original control totals.";
   String build=getPackageManager().getPackageInfo(getPackageName(),0).versionName;
   postRecoveryUi(()->{
    LinearLayout body=col();body.setTag("readiness:screen");pad(body,12,10);
    TextView hold=text("Production on hold",19,DARK,true);hold.setTag("readiness:hold");body.addView(hold);
    body.addView(text((getPackageName().endsWith(".pilot")?"Separate pilot · ":"Upgrade TEST · ")+build,14,GRAY,false));gap(body,12);
    reviewRow25(body,"Current ledger",ledger);
    reviewRow25(body,"Interrupted payments",pending.isEmpty()?"No pending recovery reference.":pending);
    reviewRow25(body,"Latest private backup",local+"\nRefresh after a change or after 24 hours.");
    reviewRow25(body,"External backup",external+"\nCompare an independent copy against this ledger.");
    reviewRow25(body,"Device checks pending","Confirm PDF delivery in WhatsApp, A4 printing and spare-phone recovery. Verify the separate photo archive.");
    ScrollView scroll=new ScrollView(this);scroll.addView(body);
    AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Release readiness").setView(scroll).setNegativeButton("Close",null).create();
    body.addView(secondaryButton("Pre-upgrade checklist",()->{dlg.dismiss();safety23();}),fill());gap(body,6);
    body.addView(secondaryButton("Run full recovery audit",()->{dlg.dismiss();showV28ReleaseReadiness();}),fill());
    dlg.show();
   });
  });
 }
