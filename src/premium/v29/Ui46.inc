 // Presentation only. Reuse the same immutable month snapshot as the fee filters.
 private TextView safety46;
 private android.graphics.drawable.Drawable mark46(int kind,int color,int size){
  Court46 image=new Court46(kind,color);image.setBounds(0,0,dp(size),dp(size));return image;
 }
 private LinearLayout overview46(){
  content.removeAllViews();if(pageScroll!=null)pageScroll.scrollTo(0,0);
  boolean small=PremiumV283Ui.compact(this);
  LinearLayout bar=row();
  bar.addView(text("Overview",small?18:24,DARK,true),new LinearLayout.LayoutParams(0,-2,1));
  String action=night2820?"Use light mode":"Use dark mode";
  TextView mode=inlineButton(small?(night2820?"light":"dark"):action,GREEN,this::toggle2820);
  mode.setTag("home:theme");mode.setContentDescription(action);
  mode.setCompoundDrawables(mark46(night2820?Court46.SUN:Court46.MOON,GREEN,17),null,null,null);
  mode.setCompoundDrawablePadding(dp(7));mode.setBackground(bg(PALE,24));pad(mode,12,5);
  bar.addView(mode);content.addView(bar,fill());gap(content,10);
  // Month navigation must exist even while Room is loading or a month has no rows.
  LinearLayout block=col();block.setTag("home:balance46");
  block.setBackground(bg(Court46.NIGHT,22));block.setClipToOutline(true);
  block.addView(picker46(true),fill());
  content.addView(block,fill());gap(content,10);return block;
 }

 private void balance46(LinearLayout block,ReportMath.Result r,boolean compact){
  String cash=rupee(r.closing);
  boolean art=!compact&&cash.length()<=10&&getResources().getConfiguration().fontScale<=1.16f;
  LinearLayout hero=col();hero.setBackground(new Court46(art?Court46.FLIGHT:Court46.PANEL));
  hero.setPadding(dp(19),dp(14),dp(art?10:19),dp(21));
  hero.addView(text("Closing balance",15,0xffdcebf6,true));gap(hero,3);
  TextView value=text(cash,compact?29:cash.length()>10?30:cash.length()>8?34:42,Color.WHITE,true);
  value.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));
  value.setTag("balance46:amount");value.setLetterSpacing(-.025f);
  hero.addView(value);gap(hero,7);
  long net=Math.subtractExact(r.collections,r.expenses);
  TextView change=text((net>0?"+":"")+rupee(net)+" this month",14,net<0?0xffffc6a8:Court46.LIME,true);
  change.setTag("balance46:net");hero.addView(change);
  if(r.closing<0){gap(hero,5);hero.addView(text("Balance in deficit",13,0xffffc6a8,true));}
  if(art){
   // The art occupies the right third. Keep large text and unusually wide totals clear of it.
   float usable=(getResources().getConfiguration().screenWidthDp-32)*.64f-22;
   float px=usable*getResources().getDisplayMetrics().density;
   if(value.getPaint().measureText(cash)>px||change.getPaint().measureText(change.getText().toString())>px)
    hero.setBackground(new Court46(Court46.PANEL));
  }
  block.addView(hero,fill());
  boolean stack=compact||rupee(r.collections).length()>10||rupee(r.expenses).length()>10;
  LinearLayout totals=stack?col():row();totals.setBackground(bg(Color.WHITE,20));
  totals.setElevation(dp(2));pad(totals,4,5);
  LinearLayout a=flow46(true,r.collections),b=flow46(false,r.expenses);
  totals.addView(a,stack?fill():new LinearLayout.LayoutParams(0,-2,1));
  View rule=new View(this);rule.setBackgroundColor(LINE);
  totals.addView(rule,new LinearLayout.LayoutParams(stack?-1:dp(1),stack?dp(1):dp(47)));
  totals.addView(b,stack?fill():new LinearLayout.LayoutParams(0,-2,1));
  content.addView(totals,fill());gap(content,12);
 }
 private LinearLayout flow46(boolean incoming,long amount){
  int color=incoming?GREEN:night2820?0xffffab87:0xffa03b20;
  LinearLayout cell=col();pad(cell,11,10);
  TextView title=text(incoming?"Collections":"Expenses",14,color,true);
  title.setCompoundDrawables(mark46(incoming?Court46.IN:Court46.OUT,color,18),null,null,null);
  title.setCompoundDrawablePadding(dp(5));cell.addView(title);gap(cell,5);
  String financial=rupee(amount);
  TextView number=text(financial,financial.length()>8?18:22,DARK,true);
  number.setTag(incoming?"home:in46":"home:out46");cell.addView(number);
  cell.setContentDescription(title.getText()+" "+financial+". Open "+(incoming?"Collect":"Shuttle desk"));
  pressable(cell,()->selectTab(incoming?"Collect":"Shuttles"));return cell;
 }

 private static int paid46(Fees2820 fees,List<Member> members,String month){
  if(month.compareTo(fees.opening.toString())<0)return 0;
  int count=0;
  for(Member m:members){
   if(!PremiumV26State.billableMonth(fees.raw,m.id,month))continue;
   long rate=PremiumV26State.rateFor(fees.policies,m.id,month);
   if(rate<=0)continue;
   long credit=fees.credits.getOrDefault(m.id,Collections.emptyMap()).getOrDefault(month,0L);
   long required=Rules2820.due(rate,credit,0);
   if(required>0&&fees.paid(m.id,month)>=required)count++;
  }
  return count;
 }
 private void dues46(Fees2820.Month month,String period,int paid){
  boolean compact=PremiumV283Ui.compact(this);
  boolean ahead=period.compareTo(java.time.YearMonth.now().toString())>0;
  LinearLayout card=col();card.setTag("home:dues");
  String figure=month.unknown>0&&month.unpaid+month.partial==0?"No confirmed dues":
    rupee(month.total)+(ahead?" remaining":" due");
  int warn=ink2820(0xff985000);
  LinearLayout line=compact||figure.length()>14?col():row();
  TextView title=text("Member fees",17,DARK,true);line.addView(title,line.getOrientation()==LinearLayout.VERTICAL?fill():new LinearLayout.LayoutParams(0,-2,1));
  TextView owed=pill(figure,month.total>0?warn:GREEN,month.total>0?PremiumV283Ui.WARNING_SOFT:PALE);
  owed.setTag("fees46:due");line.addView(owed);card.addView(line,fill());gap(card,8);
  int[] counts={paid,month.partial,month.unpaid};
  int[] colors={GREEN,warn,night2820?0xffffab87:0xffa03b20};
  int[] soft={PALE,surface2820(PremiumV283Ui.WARNING_SOFT),night2820?0xff492b25:0xfffff0e8};
  String[] labels={"Paid","Partial","Unpaid"};
  if(paid+month.partial+month.unpaid>0){
   LinearLayout bar=row();bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   for(int i=0;i<3;i++)if(counts[i]>0){
    View part=new View(this);part.setBackground(bg(i==1?(night2820?0xffffcb78:0xffe8a537):colors[i],5));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(8),counts[i]);
    lp.setMargins(dp(1),0,dp(1),0);bar.addView(part,lp);
   }
   card.addView(bar,fill());gap(card,8);
  }
  LinearLayout links=compact?col():row();
  for(int i=0;i<3;i++){
   String filter=labels[i];String copy=counts[i]+" "+(i==0?"paid":i==1?"part paid":ahead?"open":"unpaid");
   TextView link=inlineButton(copy,colors[i],()->openFilter2820(ahead?"All":filter));pad(link,3,7);
   link.setTag("home:"+filter);link.setContentDescription(copy+" · "+dateLabel(period)+(ahead?". Open members":""));
   link.setBackground(bg(soft[i],12));
   LinearLayout.LayoutParams lp=compact?fill():new LinearLayout.LayoutParams(0,-2,i==1?1.25f:1f);
   lp.setMargins(dp(2),dp(2),dp(2),dp(2));links.addView(link,lp);
  }
  card.addView(links,fill());
  if(month.unknown>0){gap(card,5);card.addView(text(month.unknown+" without a fee rate excluded",13,GRAY,false));}
  if(ahead){gap(card,5);card.addView(text("Future fee month. Open amounts are not overdue.",13,GRAY,false));}
  panel(content,card);
 }
 private void shortcut46(LinearLayout holder,String key,String title,String detail,String tag,Runnable action){
  boolean check=key.equals("backup");
  LinearLayout item=row();pad(item,1,7);
  if(!PremiumV283Ui.compact(this)){
   ImageView icon=PremiumV283Ui.icon(this,key,check?ink2820(0xff985000):GREEN,22);
   icon.setBackground(bg(check?PremiumV283Ui.WARNING_SOFT:PALE,14));pad(icon,9,9);
   item.addView(icon,new LinearLayout.LayoutParams(dp(41),dp(41)));
  }
  LinearLayout body=col();pad(body,10,0);body.addView(text(title,16,DARK,true));gap(body,3);
  TextView detailView=text(detail,13,GRAY,false);body.addView(detailView);
  if(check)safety46=detailView;
  item.addView(body,new LinearLayout.LayoutParams(0,-2,1));
  item.addView(PremiumV283Ui.icon(this,"chevron-right",GREEN,22),new LinearLayout.LayoutParams(dp(22),dp(22)));
  item.setTag(tag);pressable(item,action);holder.addView(item,fill());
 }
 private void links46(List<Contribution> payments,List<Member> members,Map<String,CashCorrectionsV256.State> changes,Map<String,PremiumV26State.Profile> profiles){
  LinearLayout holder=col();
  // Use the newest exact receipt date. Never promote an imported approximate date or a void.
  Contribution candidate=null;
  for(Contribution p:payments){
   if(!"cash".equals(p.kind)||p.approximate||p.receivedDate==null||p.receivedDate.isEmpty())continue;
   try{java.time.LocalDate.parse(p.receivedDate);}catch(java.time.DateTimeException invalid){continue;}
   if((changes.containsKey(p.id)?changes.get(p.id).effective:p.amount)<=0)continue;
   if(candidate==null||candidate.receivedDate.compareTo(p.receivedDate)<=0)candidate=p;
  }
  final Contribution latest=candidate;
  Member owner=null;
  if(latest!=null)for(Member m:members)if(m.id.equals(latest.memberId)){owner=m;break;}
  final Member who=owner;
  if(who!=null)shortcut46(holder,"reports","Latest dated receipt",effectiveName(who,profiles)+" · "+latest.receivedDate,
     "home:latest46",()->shareRecordedReceipt(who,latest));
  else shortcut46(holder,"reports","Receipt library","Find a recorded payment","home:library46",this::showReceiptLibrary);
  View rule=new View(this);rule.setBackgroundColor(LINE);holder.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
  shortcut46(holder,"backup","Backup health",health2820.split("\\n",2)[0],"home:backup46",this::readiness25);
  holder.setBackground(bg(Color.WHITE,20));pad(holder,14,6);holder.setElevation(dp(1));content.addView(holder,fill());gap(content,12);
 }
