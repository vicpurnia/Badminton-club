 private boolean night2820;
 private String health2820="Checking the latest private copy…";
 private TextView healthLabel2820;
 private int surface2820(int color){
  if(!night2820)return color;
  if(color==Color.WHITE)return 0xff19293b;
  if(color==PremiumV283Ui.SUCCESS_SOFT)return 0xff134438;
  if(color==PremiumV283Ui.WARNING_SOFT)return 0xff4a321b;
  if(color==PremiumV283Ui.DANGER_SOFT)return 0xff522730;
  if(color==0xfff2f5fa)return PALE;
  return color;
 }
 private int ink2820(int color){
  if(!night2820)return color;
  if(color==PremiumV283Ui.INK)return DARK;
  if(color==PremiumV283Ui.MUTED||color==ClubPdf289.MUTED)return GRAY;
  if(color==PremiumV283Ui.ACCENT||color==ClubPdf289.BLUE)return GREEN;
  if(color==PremiumV283Ui.SUCCESS||color==ClubPdf289.TEAL)return 0xff7fe2b8;
  if(color==PremiumV283Ui.WARNING||color==0xff985000)return 0xffffca8a;
  if(color==PremiumV283Ui.DANGER||color==ClubPdf289.ALERT||color==0xff983c20)return 0xffffaaa9;
  return color;
 }
 boolean dark2820(){return night2820;}
 private void applyTheme2820(){
  night2820=getSharedPreferences("club_ui",MODE_PRIVATE).getBoolean("dark",false);
  if(night2820){
   setTheme(android.R.style.Theme_Material_NoActionBar);
   DARK=0xfff1f6ff;GRAY=0xffb8c7db;GREEN=0xff99bfff;LIGHT=0xff0c1523;LINE=0xff3b506b;PALE=0xff223957;
  }
 }
 private void toggle2820(){
  getSharedPreferences("club_ui",MODE_PRIVATE).edit().putBoolean("dark",!night2820).apply();recreate();
 }
 private void privateHealth2820(){
  if(database.dao().meta()==null)return;
  String result;
  try{
   BackupGuardian.verifyLatestPrivate(this);
   result="Latest private backup passed checksum and ledger validation. Checked "+new java.text.SimpleDateFormat("dd MMM, HH:mm",Locale.ENGLISH).format(new Date())+".";
  }catch(Exception e){result="Private backup needs attention. Verify the latest copy or create a new one.";}
  final String message=result;
  postRecoveryUi(()->{health2820=message;if(healthLabel2820!=null)healthLabel2820.setText(message);});
 }
 private void rehearse2820(){
  background(()->{
   String check=BackupGuardian.verifyLatestPrivate(this);
   File[] files=new File(getFilesDir(),"verified_backups").listFiles((dir,n)->n.startsWith("Badminton_Verified_")&&n.endsWith(".json"));
   if(files==null||files.length==0)throw new IOException("No private backup is available");
   Arrays.sort(files,Comparator.comparing(File::getName));File file=files[files.length-1];
   if(file.length()>BackupGuardian.MAX_BACKUP_BYTES||!check.contains(file.getName()))throw new IOException("The backup changed. Try again.");
   byte[] bytes=java.nio.file.Files.readAllBytes(file.toPath());
   PremiumV27BackupStaging.verify(file,bytes);
   String report=BackupRecoveryV259.dryRun(this,new String(bytes,StandardCharsets.UTF_8));
   PremiumV27BackupStaging.verify(file,bytes);
   if(!check.equals(BackupGuardian.verifyLatestPrivate(this)))throw new IOException("The backup changed during review.");
   postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Private recovery rehearsal").setMessage(report+"\n\n"+check).setPositiveButton("Done",null).show());
  });
 }
 private void openFilter2820(String filter){
  searchText="";memberFilter=filter;selectTab("Members");
 }
 private void dues2820(Fees2820.Month month,String period){
  LinearLayout box=col();
  box.addView(text("OUTSTANDING  /  "+dateLabel(period),12,GRAY,true));
  gap(box,6);box.addView(text(month.unknown>0&&month.partial+month.unpaid==0?"No confirmed dues":rupee(month.total),25,DARK,true));
  if(month.unknown>0)box.addView(text(month.unknown+" members without a fee rate are excluded.",13,GRAY,false));
  gap(box,8);
  LinearLayout actions=PremiumV283Ui.compact(this)?col():row();
  String[] options={"Unpaid","Partial"};int[] counts={month.unpaid,month.partial};
  for(int i=0;i<2;i++){
   String option=options[i];
   TextView v=inlineButton(option+"  ·  "+counts[i],GREEN,()->openFilter2820(option));v.setTag("home:"+option);
   LinearLayout.LayoutParams p=PremiumV283Ui.compact(this)?fill():new LinearLayout.LayoutParams(0,-2,1);
   p.setMargins(dp(2),dp(2),dp(2),dp(2));actions.addView(v,p);
  }
  box.addView(actions);box.setTag("home:dues");panel(content,box);
 }
 private void smart2820(LinearLayout form,Dialog dialog,EditText who,EditText month,EditText amount,
                        List<Member> members,Map<String,PremiumV26State.Profile> profiles){
  TextView tip=text("Choose a player to look up dues. Record only money received.",13,GRAY,false);
  tip.setTag("payment:hint");
  Button due=secondaryButton("Use oldest pending month",()->{
   String typed=who.getText().toString().trim();Member selected=null;
   for(Member m:members)if(effectiveName(m,profiles).equalsIgnoreCase(typed)){selected=m;break;}
   if(selected==null){who.setError("Choose a player first");return;}
   String id=selected.id;String original=month.getText().toString();String money=amount.getText().toString();
   background(()->{
    Fees2820 index=database.runInTransaction((Callable<Fees2820>)()->new Fees2820(database.dao().meta(),database.dao().contributions()));
    String key=index.oldest(id,java.time.YearMonth.now());
    long pending=key==null?0:index.due(id,key);
    postRecoveryUi(()->{
     if(!dialog.isShowing()||!who.getText().toString().trim().equals(typed)||!original.equals(month.getText().toString())||!money.equals(amount.getText().toString()))return;
     if(key==null){tip.setText("No open, assessed dues through this month. Check fee settings for missing rates.");return;}
     month.setText(key);tip.setText("Outstanding for "+dateLabel(key)+"  ·  "+rupee(pending)+". Enter the amount actually received.");
    });
   });
  });
  due.setTag("payment:oldest");form.addView(due,fill());
  Button advance=secondaryButton("Record an advance",()->{
   java.time.YearMonth now=java.time.YearMonth.now();String[] dates=new String[12];
   for(int i=0;i<12;i++)dates[i]=Rules2820.advance(now,i+1).format(Period289.LABEL);
   new AlertDialog.Builder(this).setTitle("Choose one future fee month").setItems(dates,(d,i)->{
    month.setText(Rules2820.advance(now,i+1).toString());tip.setText("Advance for "+dates[i]+". The actual payment date remains today.");
   }).setNegativeButton("Cancel",null).show();
  });
  advance.setTag("payment:advance");form.addView(advance,fill());
  who.addTextChangedListener(new android.text.TextWatcher(){
   public void onTextChanged(CharSequence x,int a,int b,int c){tip.setText("Check the fee month for this player.");}
   public void beforeTextChanged(CharSequence x,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable x){}
  });
  month.addTextChangedListener(new android.text.TextWatcher(){
   public void onTextChanged(CharSequence x,int a,int b,int c){tip.setText("Confirm the amount received and selected fee month.");}
   public void beforeTextChanged(CharSequence x,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable x){}
  });
  form.addView(tip);gap(form,12);
 }
 private void audit2820(Contribution payment){
  background(()->{
   String trail=database.runInTransaction((Callable<String>)()->Fees2820.audit(database.dao(),payment));
   postRecoveryUi(()->new AlertDialog.Builder(this).setTitle("Receipt history").setMessage(trail).setPositiveButton("Done",null).show());
  });
 }
 private void note2820(String name,String message){
  EditText edit=PremiumV283Ui.field(this);edit.setText(message);edit.setMinLines(4);edit.setMaxLines(10);edit.setSaveEnabled(false);
  new AlertDialog.Builder(this).setTitle("Review reminder · "+name).setView(edit)
   .setNegativeButton("Cancel",null).setNeutralButton("Choose app",(d,w)->sendNote2820(edit,false))
   .setPositiveButton("WhatsApp",(d,w)->sendNote2820(edit,true)).show();
 }
 private void sendNote2820(EditText edit,boolean direct){
  String body=edit.getText().toString().trim();if(body.isEmpty())return;
  Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,body);
  try{
   if(direct)for(String pkg:new String[]{"com.whatsapp","com.whatsapp.w4b"})
    try{startActivity(new Intent(send).setPackage(pkg));return;}catch(ActivityNotFoundException absent){}
   startActivity(Intent.createChooser(send,"Choose recipient"));
  }catch(Exception e){error(e);}
 }
 private void annual2820(boolean fiscal){
  Period289 p=new Period289(reportMonth,12,fiscal);
  RunnablePdf render=()->database.runInTransaction((Callable<File>)()->new ClubPdf289().annual(this,database.dao(),p));
  new AlertDialog.Builder(this).setTitle("Club comparison and matrix").setMessage(p.first+" – "+p.last+"\nContains the entire member roster.")
    .setNegativeButton("Cancel",null).setNeutralButton("Save PDF",(d,w)->savePdf("Club_Comparison_"+p.first+"_"+p.last+".pdf",render))
    .setPositiveButton("Preview & share",(d,w)->previewPdf(render)).show();
 }
