"""Apply the RC46 visual layer to the already integrated test build only."""
from pathlib import Path
import hashlib, shutil
app=Path('app/src/main/java/com/vinayak/badminton/nativepreview')
src=Path('src/premium/v29')
def protected():
 return {p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in app.glob("*.java")
  if p.name not in ("MainActivity.java","ClubPdf289.java","PremiumV283Ui.java","Court46.java","Preview2815.java")}
before=protected()
assert {"ClassicLedgerV231.java","PdfReports.java","MigrationCodec.java","LedgerDatabase.java","ReportMath.java"} <= before.keys()
def change(a,b,n=1):
 global s
 assert s.count(a)==n,(a,s.count(a))
 s=s.replace(a,b)
def region(a,b,body):
 global s
 assert s.count(a)==1,a
 i=s.index(a)
 s=s[:i]+body+s[s.index(b,i):]
def add(name):
 global s
 s=s[:s.rindex('}')]+(src/name).read_text()+'}\n'
def colors(replacements):
 global s
 for a,b in replacements.items():
  assert a in s,a
  s=s.replace(a,b)

shutil.copyfile(src/'Court46.java',app/'Court46.java')
p=app/'PremiumV283Ui.java';s=p.read_text()
palette={'14243B':'0C213A','315DCC':'006B54','F5F3EE':'F2F6F9','59687C':'51657C',
 'DCE2EA':'DDE7EC','E8EDF8':'E0F7EF','D9BC7D':'CEFB66','247052':'00634D','E7F3ED':'E2F7EF',
 '9A620D':'855004','FFF3D8':'FFF2D7','A53C42':'A02E3E','FBEDEF':'FEEAF0'}
colors(palette)
p.write_text(s)
p=Path('app/src/main/res/values/premium_v283_styles.xml');s=p.read_text()
colors({k:palette[k] for k in ('14243B','315DCC','F5F3EE','59687C')})
p.write_text(s)

p=app/'MainActivity.java';s=p.read_text()
colors({'0xfff1f6ff':'0xfff1f7ff','0xff99bfff':'0xff6defc4','0xff0c1523':'0xff0b1422',
 '0xff223957':'0xff153e39','0xff19293b':'0xff152438'})
change('color==PremiumV283Ui.ACCENT||color==ClubPdf289.BLUE)return GREEN;',
 '''color==PremiumV283Ui.ACCENT)return GREEN;
  if(color==ClubPdf289.BLUE)return 0xff9ac4ff;''')
change('Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL)',
 'Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL)')
change('view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));',
 'view.setTypeface(Typeface.DEFAULT_BOLD);view.setSingleLine(false);')
change('view.setBackground(bg(PremiumV283Ui.ACCENT,12))','view.setBackground(bg(PremiumV283Ui.ACCENT,16))')
change('view.setBackground(border(Color.WHITE,LINE,12))','view.setBackground(border(Color.WHITE,LINE,16))')
change('view.setTextColor(PremiumV283Ui.DANGER);','view.setTextColor(ink2820(PremiumV283Ui.DANGER));')
change('wrap.setBackground(border(Color.WHITE,LINE,18));pad(wrap,17,16);','wrap.setBackground(border(Color.WHITE,LINE,20));pad(wrap,16,15);')
change('header=col();header.setBackgroundColor(LIGHT);pad(header,18,10);',
 'header=col();header.setBackgroundColor(Court46.NIGHT);pad(header,14,9);')
change('ImageView brandIcon=PremiumV283Ui.icon(this,"court",DARK,32);\n brandIcon.setBackground(bg(GOLD,11));pad(brandIcon,6,6);',
 '''ImageView brandIcon=new ImageView(this);brandIcon.setImageDrawable(new Court46(Court46.MARK));
 brandIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);''')
change('int brandSize=compactHeader?32:40;','int brandSize=compactHeader?22:34;')
change('LinearLayout brand=col();pad(brand,11,0);','LinearLayout brand=col();pad(brand,7,0);')
change('compactHeader?16:17,DARK,true);','''compactHeader?15:19,Color.WHITE,true);
 if(!compactHeader){
  android.text.SpannableString word=new android.text.SpannableString(brandTitle.getText());
  word.setSpan(new android.text.style.ForegroundColorSpan(Court46.LIME),10,word.length(),33);
  brandTitle.setText(word);brandTitle.setTypeface(Typeface.create("sans-serif-black",Typeface.ITALIC));
 }''')
change('11,GRAY,false));\n }\n top.addView(brand','11,0xffbfd5e7,false));\n }\n top.addView(brand')
change('11,GRAY,false),\n   new LinearLayout.LayoutParams(0,-2,1));\n  meta.addView','11,0xffbfd5e7,false),\n   new LinearLayout.LayoutParams(0,-2,1));\n  meta.addView')
change('pill("Offline",PremiumV283Ui.SUCCESS,PremiumV283Ui.SUCCESS_SOFT)','pill("Offline",0xff91f5c7,0xff153e39)',2)
change('pad(content,16,16);scroll.addView(content);','pad(content,16,10);scroll.addView(content);')
change('content.addView(text(heading,23,DARK,true));gap(content,6);\n content.addView(text(sub,13,GRAY,false));gap(content,18);',
 '''LinearLayout banner=col();banner.setBackground(new Court46(Court46.PANEL));pad(banner,17,14);
 banner.addView(text(heading,23,Color.WHITE,true));gap(banner,5);
 banner.addView(text(sub,13,0xffd6f3ed,false));content.addView(banner,fill());gap(content,13);''')
change('private void monthPicker(){','''private void monthPicker(){content.addView(picker46(false),fill());gap(content,14);}
 private LinearLayout picker46(boolean onCourt){''')
change('holder.setBackground(border(Color.WHITE,LINE,14));pad(holder,6,4);','''if(!onCourt)holder.setBackground(border(Color.WHITE,LINE,16));pad(holder,6,4);''')
for side in ('left','right'):
 change('"chevron-'+side+'",GREEN,24);pad('+('previous' if side=='left' else 'next'),
        '"chevron-'+side+'",onCourt?Color.WHITE:GREEN,24);pad('+('previous' if side=='left' else 'next'))
change('previous.setBackground(bg(PALE,12))','previous.setBackground(bg(onCourt?0xff1c3552:PALE,14))')
change('next.setBackground(bg(PALE,12))','next.setBackground(bg(onCourt?0xff1c3552:PALE,14))')
change('dateLabel(reportMonth)+"  ▾",16,DARK,true','dateLabel(reportMonth)+"  ▾",16,onCourt?0xff9cf9db:DARK,true')
change(' content.addView(holder,fill());gap(content,16);\n}', ' return holder;\n}')
region('  title("Overview","Your club at a glance");','  background(()->{','  overview46();\n')
change('    LinearLayout welcome=col();welcome.setBackground(gradient(GREEN,DARK,22));',
       '    monthPicker();LinearLayout welcome=col();welcome.setBackground(new Court46(Court46.PANEL));')
change('if(currentScreen(screen,"Home",period))notice("No closing data","This month is before the opening-balance period.");',
       'if(currentScreen(screen,"Home",period)){monthPicker();notice("No closing data","This month is before the opening-balance period.");}')
change('   final int paymentCount=count;', '''   final int paidThisMonth46=paid46(index28,members,display);
   final int paymentCount=count;''')
region('    LinearLayout card=col();card.setBackground(gradient(0xFF233C62', '    LinearLayout summary=col();summary.setTag("home:summary24");',
 '''    boolean narrow23=PremiumV283Ui.compact(this);
    balance46(latest,narrow23);
    dues46(dashboardMonth,display,paidThisMonth46);
    links46(payments,members,effective,displayProfiles);
    summary42(summaries,display,position24,progress);
    progress28(progress,display,Fees32.compare(summaries));
''')
region(' private void dues2820(', ' private void smart2820(', '')
change('if(healthLabel2820!=null)healthLabel2820.setText(dashboard30);',
 '''if(healthLabel2820!=null)healthLabel2820.setText(dashboard30);
   if(safety46!=null)safety46.setText(Year35.health(private35,external35));''')
# Reuse the two chart bars as detail without repeating the headline and closing balance.
change('  gap(body,6);body.addView(text("Closing "+rupee(r.closing),21,r.closing<0?ink2820(0xff983c20):GREEN,true));\n','')
change('TextView hold=text("Production on hold",19,DARK,true);',
 '''TextView hold=text("Production on hold",19,Court46.LIME,true);
    hold.setBackground(new Court46(Court46.PANEL));pad(hold,14,12);gap(body,4);''')
change('  summary.setTag("backup41:status");','''  summary.setBackground(bg(level==0?PALE:PremiumV283Ui.WARNING_SOFT,14));
  pad(summary,12,12);summary.setTag("backup41:status");''')
change('Button check=secondaryButton("Verify external JSON · read only",','Button check=button("Verify external JSON · read only",')
change('view.setBackground(bg(PALE,15));','view.setBackground(bg(PALE,22));')
change('item.active?"":" · Archived"),15,DARK,true','item.active?"":" · Archived"),PremiumV283Ui.compact(this)?15:17,DARK,true')
change('label.addView(text(displayName,19,DARK,true))','label.addView(text(displayName,21,DARK,true))')
change('head.addView(label);body.addView(head);','head.addView(label,new LinearLayout.LayoutParams(0,-2,1));body.addView(head);')
change('LinearLayout hero=col();hero.setBackground(gradient(GREEN,DARK,18));',
 'LinearLayout hero=col();hero.setBackground(new Court46(Court46.PANEL));')
change('hero.addView(text(rupee(lifetime),30,Color.WHITE,true))','hero.addView(text(rupee(lifetime),31,Court46.LIME,true))')
change('headline.setBackground(border(Color.WHITE,LINE,18));pad(headline,18,18);','headline.setBackground(new Court46(Court46.PANEL));pad(headline,18,18);')
change('text("Record a contribution",20,DARK,true)','text("Record a contribution",21,Color.WHITE,true)')
change('confirm the cash received and share a receipt.",13,GRAY,false)','confirm the cash received and share a receipt.",13,0xffd6f3ed,false)')
change('headline.addView(text("New contribution",22,DARK,true))','cap.setBackground(new Court46(Court46.PANEL));pad(cap,14,14);headline.addView(text("New contribution",22,Color.WHITE,true))')
change('text("Securely record and share",12,GRAY,false)','text("Securely record and share",12,0xffd6f3ed,false)')
change('amount.setBackground(border(LIGHT,LINE,12));pad(amount,14,11);',
 'amount.setBackground(border(PALE,GREEN,14));amount.setTextColor(GREEN);pad(amount,14,11);')
change('body.addView(text(member.name,17,DARK,true));gap(body,9);',
 '''LinearLayout identity46=col();identity46.setBackground(new Court46(Court46.PANEL));pad(identity46,14,13);
  identity46.addView(text(legacy?"PRIVATE STATEMENT":"PRIVATE RECEIPT",12,Court46.LIME,true));gap(identity46,4);
  identity46.addView(text(member.name,19,Color.WHITE,true));body.addView(identity46,fill());gap(body,9);''')
change('include.setTextColor(DARK);include.setMinHeight(dp(48));',
 'include.setTextColor(GREEN);include.setTypeface(Typeface.DEFAULT_BOLD);include.setMinHeight(dp(48));')
add('Ui46.inc')
p.write_text(s)

p=app/'Preview2815.java';s=p.read_text()
colors({'0xff0c1523':'0xff0b1422','0xffeff2f7':'0xfff2f6f9','0xff14243b':'0xff0c213a',
 '0xff006b60':'0xff006b54','0xffc6dcff':'0xff6defc4','0xff214aa1':'0xff006b54'})
change('whats.setBackgroundColor(0xff006b54);','whats.setBackground(PremiumV283Ui.surface(owner,Court46.GREEN,Color.TRANSPARENT,14));')
change('b.setTextSize(14);b.setMinHeight','''b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setBackground(PremiumV283Ui.surface(owner,dark?0xff152438:Color.WHITE,dark?0xff3b506b:0xffdde7ec,14));
  b.setTextSize(14);b.setMinHeight''')
p.write_text(s)

# Premium documents only. Keep the original A4 transform, Classic renderer and totals.
p=app/'ClubPdf289.java';s=p.read_text()
colors({'0xff14243b':'0xff0a1935','0xff315dcc':'0xff2254a5','0xff203751':'0xff0c213a',
        '0xff506581':'0xff51657c','0xff006b60':'0xff006b54','0xffeef3fb':'0xfff0f5f9','0xff963719':'0xffa03b20'})
change('box(x,86,190,59,LIGHT,7);left(name,x+12,104,166,9,MUTED,true);',
 '''int surface=color==TEAL?0xffe0f7ef:color==ALERT?0xfffff0e8:color==BLUE?0xffe9f1ff:LIGHT;
  box(x,86,190,59,surface,8);box(x+1,96,4,39,color,2);
  left(name,x+12,105,166,10,MUTED,true);''')
change('x+177,132,164,19,color','x+177,133,164,21,color')
change('portrait(pg);box(0,0,595,117,NAVY,0);','portrait(pg);header46(595,117);seal46(25,14,26);')
change('left(meta.club,28,36,363,14,WHITE,true);','left(meta.club,59,36,332,14,WHITE,true);')
change('right(r.reference,564,84,193,16,WHITE);','right(r.reference,564,84,193,16,Court46.LIME);')
change('box(26,207,543,76,r.original==r.net?0xffdff6ed:0xffffecdf,8);',
 '''box(26,207,543,76,r.original==r.net?0xffe0f7ef:0xfffff0e8,10);
    box(26,219,4,52,accent,2);''')
change('right("₹ "+num(r.net),550,257,266,31,accent);','right("₹ "+num(r.net),550,257,266,33,accent);')
# Ensure the last allocation clears the total banner for every 1..12 row layout.
change('int stride=Math.min(31,168/r.parts.size());','int stride=Math.min(31,156/r.parts.size());')
change('x+5,y+11,w-10,10,INK,true);','x+5,y+9,w-10,9,INK,true);')
change('x+w-5,y+23,w-10,11,INK);','x+w-5,y+20,w-10,10,INK);')
change('x+5,y+34,w-10,9,ink,true);','x+5,y+30,w-10,9,ink,true);')
for count in range(1,13):
 stride=min(31,156//count)
 edge=325+stride*count-1
 top=max(397,min(511,350+stride*count))
 assert top-21-edge>=5
 for limit in (654,731):
  for rows in (1,2,3):
   cell=min(140,(limit-top-37)/rows)-5
   assert cell>=32
change('right("Period total   ₹ "+num(r.total),566,top,318,19,TEAL);',
 '''box(268,top-21,301,29,NAVY,7);
     right("Period total   ₹ "+num(r.total),556,top,276,17,WHITE);''')
change('box(x,y,w,h,warning?0xfffff3e8:grid.cash[i]>0?0xffe7f6f1:LIGHT,5);',
 '''box(x,y,w,h,warning?0xfffff0e8:grid.cash[i]>0?0xffe0f7ef:LIGHT,7);
      if(h>68)box(x+10,y+5,w-20,2,ink,1);''')
change('Math.min(23,h*.29f),INK);','Math.min(23,h*.29f),grid.cash[i]>0?NAVY:MUTED);')
change('portrait(page);box(0,0,595,172,NAVY,0);box(0,168,595,4,BLUE,0);','portrait(page);header46(595,172);seal46(29,19,26);')
change('left(meta.club,32,41,376,13,WHITE,true);','left(meta.club,63,41,345,13,WHITE,true);')
change('left(y.club,25,24,420,12,WHITE,true);\n    left(Period39.NAMES',
 'left(y.club,54,24,391,12,WHITE,true);\n    left(Period39.NAMES')
change('landscape(page);box(0,0,842,70,NAVY,0);\n    left(y.club,54,24,391,12,WHITE,true);',
 '''landscape(page);header46(842,70);seal46(24,8,20);
    left(y.club,54,24,391,12,WHITE,true);''')
change('landscape(page);box(0,0,842,74,NAVY,0);\n   left(y.club,25,26,405,13,WHITE,true);',
 '''landscape(page);header46(842,74);seal46(24,9,20);
   left(y.club,54,26,376,13,WHITE,true);''')
change('landscape(page);box(0,0,842,76,NAVY,0);\n     left(m.club,26,25,508,13,WHITE,true);',
 '''landscape(page);header46(842,76);seal46(24,8,20);
     left(m.club,54,25,480,13,WHITE,true);''')
add("Pdf46.inc")
p.write_text(s)
assert before==protected()
print("RC46 presentation integrated. Classic A4, ledger and migration sources unchanged.")
