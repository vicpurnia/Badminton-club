 // A single PdfDocument keeps the original text selectable on every page.
 File compose24(Context ctx,LedgerDao dao,Member person,String anchor,Contribution requested,LegacyEntry archived,
                boolean copy,int size,boolean balance,String note)throws Exception{
  LedgerMeta meta=dao.meta();
  if(meta==null||person==null||(requested==null)==(archived==null))throw new IOException("Choose one verified payment.");
  PdfDocument doc=new PdfDocument();
  try{
   if(requested!=null){
    Contribution found=null;List<Contribution> entries=dao.contributions();
    for(Contribution r:entries)if(requested.id.equals(r.id)){found=r;break;}
    if(found==null||!person.id.equals(found.memberId)||!"cash".equals(found.kind)||found.amount<=0||
       !anchor.equals(found.feeMonth)||!person.id.equals(requested.memberId))throw new IOException("Reopen the correct receipt.");
    CashCorrectionsV256.State state=CashCorrectionsV256.stateFor(meta.inventoryStockJson,entries,found);
    if(state.corrected())adjusted24(doc,meta,person,found,state);
    else drawCash24(doc,person,found,meta,copy);
   }else{
    if(!person.id.equals(archived.memberId)||!"cash".equals(archived.kind)||archived.amount<=0)
     throw new IOException("Select the original historical cash record.");
    boolean exists=false;
    for(LegacyEntry e:dao.legacy())if(person.id.equals(e.memberId)&&"cash".equals(e.kind)&&
     Objects.equals(e.period,archived.period)&&e.amount==archived.amount){exists=true;break;}
    if(!exists)throw new IOException("Historical record unavailable.");
    historical24(doc,meta,person,archived);
   }
   return finish24(ctx,doc,dao,person,anchor,size,balance,note);
  }finally{doc.close();}
 }
 void adjusted24(PdfDocument doc,LedgerMeta meta,Member player,Contribution row,CashCorrectionsV256.State state){
  PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
  try{
   portrait(page);box(0,0,595,149,NAVY,0);
   left(meta.club,31,45,535,15,WHITE,true);
   left(state.effective==0?"Cancelled payment record":"Corrected receipt copy",31,102,535,31,WHITE,true);
   left(player.name,30,212,530,23,NAVY,true);
   String[] labels={"ORIGINAL AMOUNT","CURRENT RECOGNISED CASH","FEE MONTH","PAYMENT DATE","ENTRY REFERENCE","LATEST ACTION"};
   String[] data={"₹ "+num(state.original),"₹ "+num(state.effective),row.feeMonth,
    row.approximate||row.receivedDate==null||row.receivedDate.isEmpty()?"Exact date unavailable":row.receivedDate,row.id,state.action};
   for(int i=0;i<labels.length;i++){
    int y=260+i*76;left(labels[i],30,y,530,12,BLUE,true);
    right(data[i],563,y+33,532,i==4?15:21,i==1?TEAL:NAVY);box(30,y+46,535,1,LIGHT,0);
   }
   left("The adjusted amount replaces the original amount for this payment.",30,753,535,14,INK,false);
   left("No new cash was collected by issuing this copy.",30,783,535,14,TEAL,true);
  }finally{doc.finishPage(page);}
 }
 void historical24(PdfDocument doc,LedgerMeta meta,Member player,LegacyEntry entry){
  PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
  try{
   portrait(page);box(0,0,595,149,NAVY,0);left(meta.club,32,45,530,15,WHITE,true);
   left("Historical contribution statement",32,101,531,26,WHITE,true);
   left(player.name,32,211,531,23,NAVY,true);
   box(32,251,531,120,LIGHT,8);left("ARCHIVED CASH TOTAL",51,294,490,13,BLUE,true);
   right("₹ "+num(entry.amount),545,340,490,32,TEAL);
   left("ORIGINAL LEDGER PERIOD",32,443,531,12,BLUE,true);
   left(entry.period==null?"Not recorded":entry.period,32,478,531,20,INK,true);
   left("Exact payment dates and methods are unavailable in this archive.",32,572,528,14,INK,false);
   left("The original grouped amount has not been split across months.",32,605,528,14,INK,false);
   left("This statement does not record a new payment.",32,768,531,15,TEAL,true);
  }finally{doc.finishPage(page);}
 }
