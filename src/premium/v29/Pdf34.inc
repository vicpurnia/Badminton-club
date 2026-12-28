 void allocated34(PdfDocument doc,LedgerMeta meta,Member person,Contribution row,List<Contribution> entries,boolean copy){
  List<Contribution> parts=Collection34.group(entries,row);
  Map<String,CashCorrectionsV256.State> changes=CashCorrectionsV256.states(meta.inventoryStockJson,entries);
  long net=0,original=0;
  PdfDocument.Page p=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
  try{
   portrait(p);box(0,0,595,143,NAVY,0);
   left(meta.club,34,39,385,13,WHITE,true);right(copy?"REISSUED":"PRIVATE",559,39,105,11,WHITE);
   left("Payment receipt",34,87,525,29,WHITE,true);
   left(row.receivedDate+"   /   "+row.method+"   /   "+parts.size()+" fee allocations",34,119,526,13,WHITE,false);
   left(person.name,34,180,522,21,INK,true);
   left("FEE MONTH",48,221,145,11,MUTED,true);right("ORIGINAL",360,221,157,11,MUTED);right("NET   /   INR",542,221,171,11,MUTED);
   int y=235;
   for(Contribution item:parts){
    long amount=changes.containsKey(item.id)?changes.get(item.id).effective:item.amount;
    net=Math.addExact(net,amount);original=Math.addExact(original,item.amount);
    box(34,y,526,27,LIGHT,4);
    left(item.feeMonth,48,y+19,146,14,INK,true);
    right(num(item.amount),360,y+19,161,14,MUTED);right(num(amount),542,y+19,171,14,TEAL);y+=31;
   }
   box(34,624,526,69,NAVY,7);
   left(net==0?"VOID · NO NET CASH":net==original?"ONE PAYMENT":"CORRECTED TOTAL",49,666,200,14,WHITE,true);
   right("₹ "+num(net),542,669,284,25,WHITE);
   left("Payment reference",34,725,518,11,MUTED,true);
   left(row.id.substring(0,row.id.lastIndexOf('-')),34,747,518,12,INK,false);
   left("The rows divide one payment across fee months. Do not add the total again.",34,794,524,12,MUTED,false);
  }finally{doc.finishPage(p);}
 }
