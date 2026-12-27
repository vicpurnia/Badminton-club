from pathlib import Path
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
def replace(old,new,count=1):
    global s
    assert s.count(old)==count,(old,s.count(old))
    s=s.replace(old,new)
main=app/"MainActivity.java"
s=main.read_text()
marker=' private void rehearse2820(){'
replace(marker,''' private void safety23(){
  LinearLayout panel=col();pad(panel,18,14);
  panel.setTag("safety:list");
  boolean pilot=getPackageName().endsWith(".pilot");
  panel.addView(text(pilot?"Pilot only · Use sample data. This check covers the pilot ledger only.":"TEST build · Production is on hold. Keep the installed app and all backups.",15,DARK,true));
  gap(panel,12);
  String[] steps={"1   Make a new backup","2   Rehearse private recovery","3   Save a verified JSON copy","4   Compare the saved file","5   Test recovery from that file","6   Back up member photos"};
  String[] tips={"Finish recording payments first. Check the status after saving.",
   "Check that the newest private backup restores exactly and matches the current ledger.",
   "Choose a private folder outside the app. Keep a second copy on another device. JSON contains personal data.",
   "Select that same JSON. Continue only if every ledger field matches.",
   "Select the same file again. The test uses temporary memory and leaves installed records unchanged.",
   "Photos are stored separately. Keep the encrypted photo file and its password in separate safe places."};
  Runnable[] actions={this::backupNow,this::rehearse2820,this::startVerifiedExport,this::chooseBackupToVerify,this::testRestoreWithoutChanges,()->photoVault(null)};
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Before an upgrade").setView(scroll).setNegativeButton("Close",null).create();
  for(int i=0;i<steps.length;i++){
   final int k=i;
   Button b=secondaryButton(steps[i],()->{dialog.dismiss();actions[k].run();});
   b.setTag("safety:"+(i+1));b.setSingleLine(false);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
   panel.addView(b,fill());gap(panel,6);panel.addView(text(tips[i],14,GRAY,false));gap(panel,16);
  }
  panel.addView(text("Stop if a check fails. Keep the stable app installed and never clear its storage. Repeat after any ledger changes.",15,DARK,true));
  dialog.show();
 }
 private String recovery23(String json)throws Exception{
  String report=BackupRecoveryV259.dryRun(this,json);
  if(database.dao().meta()==null)return "No installed ledger to compare.\\n\\n"+report;
  MigrationCodec.Preview copy=MigrationCodec.inspect(json);
  MigrationCodec.Preview current=MigrationCodec.inspect(MigrationCodec.exportVerified(database));
  PremiumV26BackupCompare.Comparison comparison=PremiumV26BackupCompare.compare(current.ledger,copy.ledger);
  String state=comparison.exact?"Matches current ledger at time of check.":"Different from current ledger. Stop and review before upgrading.";
  return state+"\\n\\n"+comparison.summary()+"\\n\\n"+report;
 }
'''+marker)
replace("BackupRecoveryV259.dryRun(this,new String(bytes,StandardCharsets.UTF_8))","recovery23(new String(bytes,StandardCharsets.UTF_8))")
replace("BackupRecoveryV259.dryRun(this,bytes.toString(StandardCharsets.UTF_8.name()))","recovery23(bytes.toString(StandardCharsets.UTF_8.name()))")
marker='    content.addView(secondaryButton("Rehearse private backup recovery",this::rehearse2820),fill());'
replace(marker,'''    Button safety=secondaryButton("Pre-upgrade backup checklist",this::safety23);safety.setTag("home:safety");
    content.addView(safety,fill());gap(content,10);
'''+marker)
marker='  reportTile("▤","Premium monthly PDF"'
replace(marker,'''  reportTile("✓","Pre-upgrade backup checklist","Save a separate copy and compare every ledger field before any update",this::safety23);
'''+marker)
# Preserve horizontal groups at regular sizes and allow large-font controls to wrap.
a=s.index('    LinearLayout totals=row();LinearLayout col1=col();')
b=s.index('    LinearLayout stats=row();',a)
part=s[a:b]
replace(part,part.replace('LinearLayout totals=row();','boolean narrow23=PremiumV283Ui.compact(this);LinearLayout totals=narrow23?col():row();').replace('LinearLayout actions=row();','LinearLayout actions=narrow23?col():row();actions.setTag("home:quick");').replace('new LinearLayout.LayoutParams(0,-2,1)','narrow23?fill():new LinearLayout.LayoutParams(0,-2,1)'))
a=s.index('    LinearLayout safetyActions=row();')
b=s.index('    content.addView(safetyActions)',a)
part=s[a:b]
replace(part,part.replace('safetyActions=row()','safetyActions=narrow23?col():row()').replace('new LinearLayout.LayoutParams(0,-2,1)','narrow23?fill():new LinearLayout.LayoutParams(0,-2,1)'))
replace('sizes.setOrientation(LinearLayout.HORIZONTAL);','boolean vertical23=PremiumV283Ui.compact(this);sizes.setOrientation(vertical23?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);sizes.setTag("receipt:months");')
replace('sizes.addView(b,new RadioGroup.LayoutParams(0,-2,1));','b.setMinHeight(dp(48));sizes.addView(b,vertical23?new RadioGroup.LayoutParams(-1,-2):new RadioGroup.LayoutParams(0,-2,1));')
replace('LinearLayout presets=row();for(int a:new int[]{500,1000,2000,4000})','boolean stacked23=PremiumV283Ui.compact(this);LinearLayout presets=stacked23?col():row();for(int a:new int[]{500,1000,2000,4000})')
replace('LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),0,dp(3),0);presets.addView(c,cp);','LinearLayout.LayoutParams cp=stacked23?fill():new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),dp(2),dp(3),dp(2));c.setMinHeight(dp(48));presets.addView(c,cp);')
replace('amount.setHint("Actual payment amount (₹)")','amount.setHint(PremiumV283Ui.compact(this)?"₹":"Actual payment amount (₹)")')
replace('amount.setTextSize(23);amount.setTypeface','amount.setTextSize(PremiumV283Ui.compact(this)?18:23);amount.setTypeface')
replace('save.setTag("rc:save");','save.setTag("rc:save");save.setSingleLine(false);')
# Keep the platform button bar out of the compact layout. It can clip the
# second action when the system stacks the translated controls at 200%.
replace('''  new AlertDialog.Builder(this).setTitle(legacy?"Share statement":"Share receipt")
   .setView(scroll).setNegativeButton("Cancel",null)
   .setPositiveButton("Preview & share",(d,w)->{''','''  Runnable requestPreview=()->{''')
replace('''   }).show();
 }
 private void premiumReport(int span){''','''   };
  String heading=legacy?"Share statement":"Share receipt";
  if(!vertical23){
   new AlertDialog.Builder(this).setTitle(heading).setView(scroll).setNegativeButton("Cancel",null)
    .setPositiveButton("Preview & share",(d,w)->requestPreview.run()).show();
   return;
  }
  Dialog sheet=new Dialog(this);sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout frame=col();frame.setBackground(bg(Color.WHITE,18));pad(frame,8,10);
  TextView title=text(heading,18,DARK,true);pad(title,14,7);frame.addView(title,fill());
  frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  Button preview=button("Preview",()->{sheet.dismiss();requestPreview.run();});
  Button cancel=secondaryButton("Cancel",sheet::dismiss);
  preview.setTag("receipt:preview");cancel.setTag("receipt:cancel");
  preview.setSingleLine(false);cancel.setSingleLine(false);
  gap(frame,6);frame.addView(preview,fill());gap(frame,6);frame.addView(cancel,fill());
  sheet.setContentView(frame);sheet.show();
  Window win=sheet.getWindow();
  if(win!=null){
   win.setBackgroundDrawableResource(android.R.color.transparent);
   win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
   win.setLayout(Math.min(dp(480),getResources().getDisplayMetrics().widthPixels-dp(20)),
    Math.min(dp(800),(int)(getResources().getDisplayMetrics().heightPixels*.9f)));
  }
 }
 private void premiumReport(int span){''')
main.write_text(s)
preview=app/"Preview2815.java"
s=preview.read_text()
replace(' final TextView position;',' final TextView position;\n final boolean dark;')
replace('  dialog=new Dialog(owner,android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);','''  dark=owner instanceof MainActivity&&((MainActivity)owner).dark2820();
  dialog=new Dialog(owner,dark?android.R.style.Theme_Material_NoActionBar_Fullscreen:android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);''')
replace('root.setBackgroundColor(0xffeff2f7)','root.setBackgroundColor(dark?0xff0c1523:0xffeff2f7)')
replace('t.setTextColor(0xff14243b)','t.setTextColor(dark?0xfff1f6ff:0xff14243b)')
replace('b.setTextColor(0xff214aa1);','b.setTextColor(dark?0xffc6dcff:0xff214aa1);b.setSingleLine(false);')
replace('text.setTextSize(16);','''text.setTextSize(PremiumV283Ui.compact(owner)?13:16);text.setMaxLines(2);text.setEllipsize(android.text.TextUtils.TruncateAt.END);text.setContentDescription(caption);''')
replace('  share.addView(send,new LinearLayout.LayoutParams(0,-2,1));share.addView(whats,new LinearLayout.LayoutParams(0,-2,1));','''  if(PremiumV283Ui.compact(owner)){
   share.setOrientation(LinearLayout.VERTICAL);
   share.addView(send,new LinearLayout.LayoutParams(-1,-2));share.addView(whats,new LinearLayout.LayoutParams(-1,-2));
  }else{
   share.addView(send,new LinearLayout.LayoutParams(0,-2,1));share.addView(whats,new LinearLayout.LayoutParams(0,-2,1));
  }''')
preview.write_text(s)
