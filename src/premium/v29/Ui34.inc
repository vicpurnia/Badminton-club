 private void choose34(){
  background(()->{
   requireImportedLedger();LedgerDao dao=database.dao();
   List<Member> roster=dao.members();Map<String,PremiumV26State.Profile> profiles=PremiumV26State.profiles(dao.meta().inventoryStockJson,knownMembers());
   List<String> labels=new ArrayList<>();List<Member> options=new ArrayList<>();
   for(Member m:roster){
    PremiumV26State.Profile p=profiles.get(m.id);
    if(p==null?!m.active:!p.active)continue;
    labels.add(effectiveName(m,profiles)+"  ·  "+m.id);options.add(m);
   }
   postRecoveryUi(()->{
    if(options.isEmpty()){Toast.makeText(this,"No active players",Toast.LENGTH_SHORT).show();return;}
    new AlertDialog.Builder(this).setTitle("Quick collection").setNegativeButton("Cancel",null)
     .setItems(labels.toArray(new String[0]),(d,i)->collect34(options.get(i))).show();
   });
  });
 }
 private void collect34(Member member){
  background(()->{
   Collection34.Account a=database.runInTransaction((Callable<Collection34.Account>)()->new Collection34.Account(database.dao(),member.id,java.time.YearMonth.now()));
   postRecoveryUi(()->{
    LinearLayout body=col();pad(body,16,14);
    TextView who=text(a.name+"   ·   "+a.id,17,DARK,true);who.setTag("split:who");body.addView(who);gap(body,9);
    body.addView(text("Enter one payment. Open fees are paid oldest first. Up to 12 months per receipt.",14,GRAY,false));
    EditText amount=PremiumV283Ui.field(this);amount.setTag("split:amount");amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
    amount.setHint("Total received (₹)");amount.setSaveEnabled(false);body.addView(amount,fill());
    Spinner method=new Spinner(this);method.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Cash","UPI","Bank transfer","Other"}));
    method.setMinimumHeight(dp(48));body.addView(method,fill());
    CheckBox future=new CheckBox(this);future.setText("Allocate any excess to future fees");future.setTextColor(DARK);
    future.setTag("split:advance");future.setSaveEnabled(false);body.addView(future,fill());
    ScrollView pane=new ScrollView(this);pane.addView(body);
    AlertDialog dialog=new AlertDialog.Builder(this).setView(pane).setNegativeButton("Cancel",null).create();
    String id=Collection34.newId();
    Button review=button("Review monthly allocation",()->{
     long value;try{value=Long.parseLong(amount.getText().toString().trim());}catch(Exception ex){amount.setError("Enter the amount received");return;}
     Collection34.Plan plan;
     try{plan=new Collection34.Plan(a,value,method.getSelectedItem().toString(),java.time.LocalDate.now(),future.isChecked(),id);}
     catch(Exception ex){amount.setError(ex.getMessage());return;}
     TextView message=text(plan.review,15,DARK,false);message.setTag("split:review");pad(message,16,10);
     ScrollView scroll=new ScrollView(this);scroll.addView(message);
     new AlertDialog.Builder(this).setTitle("Check each month").setView(scroll).setNegativeButton("Edit",null)
      .setPositiveButton("Record payment",(d,w)->{
       if(!dialog.isShowing()||isFinishing()||isDestroyed())return;
       dialog.dismiss();save34(member,plan);
      }).show();
    });
    review.setTag("split:next");review.setSingleLine(false);body.addView(review,fill());gap(body,12);
    TextView info=text(a.summary(),15,DARK,false);info.setTag("split:history");body.addView(info);gap(body,8);
    if(!a.owed.isEmpty()){
     Button remind=secondaryButton("Preview reminder",()->remind34(a));remind.setTag("split:remind");body.addView(remind,fill());
    }
    dialog.show();
   });
  });
 }
 private void remind34(Collection34.Account a){
  String months=String.join(", ",a.owed);
  String full="Hello "+a.name+", our "+a.club+" records show ₹"+Club28.indian(a.outstanding)+" due. "+months+". Please let us know if you have paid. Thank you.";
  edit31(a.name,full,"Hello "+a.name+", pending fees: "+months+". Thank you.",a.outstanding,a.now,true,months);
 }
 private void save34(Member member,Collection34.Plan plan){
  background(()->{
   String reference=plan.parts.get(0).id;
   boolean saved=Collection34.commit(database,plan,java.time.LocalDate.now(),()->Safety25.begin(this,reference));
   if(!saved){postRecoveryUi(()->Toast.makeText(this,"Already recorded. Check your receipt.",Toast.LENGTH_LONG).show());return;}
   BackupGuardian.save(this,database,"payment",true);boolean cleared=Safety25.clear(this,reference);warnOnBackupFailure();
   postRecoveryUi(()->{
    if(!cleared){selectTab("Home");return;}
    selectTab("Collect");Contribution last=plan.parts.get(plan.parts.size()-1);
    receiptOptions(member,last.feeMonth,last,null,false);
   });
  });
 }
