 File dated28(Context ctx,Club28.Statement report)throws Exception{
  PdfDocument doc=new PdfDocument();
  try{return save(ctx,doc,"Member_dates_",pages28(doc,0,report,true));}finally{doc.close();}
 }
 int pages28(PdfDocument doc,int count,Club28.Statement a,boolean details){
  List<String[]> lines=new ArrayList<>();
  if(details){
   for(Club28.Entry r:a.items)lines.add(new String[]{r.date.toString(),r.fee,num(r.net)});
  }else for(Map.Entry<YearMonth,Long> r:a.received.entrySet())
   lines.add(new String[]{r.getKey().format(Period289.LABEL),"",num(r.getValue())});
  for(int start=0;start<Math.max(1,lines.size());start+=17){
   PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,++count).create());
   try{
    portrait(p);box(0,0,595,137,NAVY,0);
    left(a.club,31,36,390,13,WHITE,true);right("PRIVATE   /   "+count,560,36,120,11,WHITE);
    left("Payments by receipt date",30,83,532,26,WHITE,true);
    left(a.from+"   to   "+a.to+"    /    inclusive",31,114,528,14,WHITE,false);
    left(a.name,31,177,531,21,NAVY,true);
    box(30,204,534,31,BLUE,5);
    left(details?"RECEIVED":"RECEIVED IN",45,224,154,11,WHITE,true);
    if(details)left("FEE MONTH",239,224,130,11,WHITE,true);
    right("CASH   /   INR",546,224,157,11,WHITE);
    if(lines.isEmpty())left("No payments with an exact date in this period.",42,280,507,15,MUTED,false);
    for(int j=start;j<Math.min(start+17,lines.size());j++){
     int y=238+(j-start)*26;String[] row=lines.get(j);
     if(j%2==0)box(30,y,534,26,LIGHT,3);
     left(row[0],45,y+18,162,14,NAVY,true);left(row[1],240,y+18,124,13,MUTED,false);
     right(row[2],547,y+18,165,14,TEAL);
    }
    box(30,693,534,55,NAVY,7);left("Total for full period",46,727,230,16,WHITE,true);
    right("₹ "+num(a.total),545,727,231,19,WHITE);
    left("Net cash after corrections. Advances follow the day money was received.",31,778,532,12,INK,false);
    left("Approximate dates, grouped archives, voids and donated packs are excluded.",31,801,532,12,MUTED,false);
   }finally{doc.finishPage(p);}
  }
  return count;
 }
