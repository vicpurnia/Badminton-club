 private void map37(String month){
  LinearLayout body=col();pad(body,16,10);
  body.addView(text("Private · includes every player’s name, cash and dues. Choose the year containing "+month+". Check the recipient before sharing.",15,DARK,true));
  ScrollView scroll=new ScrollView(this);scroll.addView(body);
  AlertDialog choice=new AlertDialog.Builder(this).setView(scroll).setTitle("Annual payment map").setNegativeButton("Cancel",null).create();
  for(boolean fiscal:new boolean[]{false,true}){
   gap(body,10);Button open=secondaryButton(fiscal?"April to March":"January to December",()->{
    choice.dismiss();
    previewPdf(()->database.runInTransaction((Callable<File>)()->new ClubPdf289().heat37(this,
     new Insights37.Grid(database.dao(),java.time.YearMonth.parse(month),fiscal,java.time.YearMonth.now()))),"Private · payment map","");
   });
   open.setSingleLine(false);open.setTag("map37:"+fiscal);body.addView(open,fill());
  }
  choice.show();
 }
